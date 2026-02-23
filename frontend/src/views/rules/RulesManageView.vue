<script setup lang="ts">
import { ref, computed } from 'vue'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import {
  NIcon,
  NResult,
  NSwitch,
  NModal,
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NSelect,
  NButton,
  useMessage,
  useDialog,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import {
  AddOutline,
  TrashOutline,
  CreateOutline,
  SettingsOutline,
  SearchOutline,
  CheckmarkCircleOutline,
  CloseCircleOutline,
  ShieldCheckmarkOutline,
  PeopleOutline,
  SchoolOutline,
  PersonOutline,
} from '@vicons/ionicons5'
import { refDebounced } from '@vueuse/core'
import { getRuleList, createRule, updateRule, deleteRule, toggleRule } from '@/api/modules/rules'
import type { ReservationRule, RuleCreateParams } from '@/api/types/rules'
import type { RuleTargetRole } from '@/constants/rules'
import {
  createDefaultRuleCreateParams,
  RULE_TARGET_ROLE_LABELS,
  RULE_TARGET_ROLE_OPTIONS,
} from '@/constants/rules'
import { RULES_MANAGE_TEXT } from '@/constants/rules-manage'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

const message = useMessage()
const dialog = useDialog()
const queryClient = useQueryClient()
useScrollAnimation()

// -- Data query --
const { data: rulesData, isLoading: loading, isError } = useQuery({
  queryKey: ['rules', 'list'],
  queryFn: () => getRuleList({ page: 1, size: 100 }).then(r => r.data.data),
})
const allRules = computed(() => rulesData.value?.records ?? [])

// -- Search --
const searchKeyword = ref('')
const debouncedKeyword = refDebounced(searchKeyword, 300)

// -- Filters --
const roleFilter = ref<RuleTargetRole | null>(null)
const statusFilter = ref<boolean | null>(null)

const filteredRules = computed(() => {
  let result = allRules.value
  if (debouncedKeyword.value) {
    const kw = debouncedKeyword.value.toLowerCase()
    result = result.filter(r => r.name.toLowerCase().includes(kw))
  }
  if (roleFilter.value !== null) {
    result = result.filter(r => r.targetRole === roleFilter.value)
  }
  if (statusFilter.value !== null) {
    result = result.filter(r => r.enabled === statusFilter.value)
  }
  return result
})

const hasActiveFilters = computed(() =>
  roleFilter.value !== null || statusFilter.value !== null || debouncedKeyword.value,
)

// -- Stats --
const totalCount = computed(() => allRules.value.length)
const enabledCount = computed(() => allRules.value.filter(r => r.enabled).length)
const disabledCount = computed(() => allRules.value.filter(r => !r.enabled).length)
const avgCreditScore = computed(() => {
  if (!allRules.value.length) return 0
  const sum = allRules.value.reduce((acc, r) => acc + r.minCreditScore, 0)
  return Math.round(sum / allRules.value.length)
})

// -- Role filter config --
const roleFilters: { value: RuleTargetRole | null; label: string; icon: typeof PeopleOutline }[] = [
  { value: null, label: RULES_MANAGE_TEXT.filter.allRoles, icon: PeopleOutline },
  { value: 'all', label: RULE_TARGET_ROLE_LABELS.all, icon: PeopleOutline },
  { value: 'teacher', label: RULE_TARGET_ROLE_LABELS.teacher, icon: SchoolOutline },
  { value: 'student', label: RULE_TARGET_ROLE_LABELS.student, icon: PersonOutline },
]

function getRoleFilterCount(value: RuleTargetRole | null): number {
  if (value === null) return allRules.value.length
  return allRules.value.filter(r => r.targetRole === value).length
}

// -- Role badge config --
const roleBadgeConfig: Record<RuleTargetRole, { bg: string; text: string }> = {
  all: { bg: 'bg-emerald-50', text: 'text-emerald-700' },
  teacher: { bg: 'bg-blue-50', text: 'text-blue-700' },
  student: { bg: 'bg-purple-50', text: 'text-purple-700' },
}

// -- Helpers --
function getCreditColor(score: number): string {
  if (score >= 80) return 'bg-emerald-500'
  if (score >= 60) return 'bg-amber-500'
  return 'bg-rose-500'
}

function getCreditBarBg(score: number): string {
  if (score >= 80) return 'bg-emerald-100'
  if (score >= 60) return 'bg-amber-100'
  return 'bg-rose-100'
}

// -- Modal --
const showModal = ref(false)
const editingRule = ref<ReservationRule | null>(null)
const formRef = ref<FormInst | null>(null)
const saving = ref(false)
const model = ref<RuleCreateParams>(createDefaultRuleCreateParams())

const formRules: FormRules = {
  name: { required: true, message: RULES_MANAGE_TEXT.form.validation.nameRequired, trigger: 'blur' },
}

const roleOptions = RULE_TARGET_ROLE_OPTIONS

function openCreate() {
  editingRule.value = null
  model.value = createDefaultRuleCreateParams()
  showModal.value = true
}

function openEdit(rule: ReservationRule) {
  editingRule.value = rule
  model.value = {
    name: rule.name,
    equipmentId: rule.equipmentId,
    labId: rule.labId,
    targetRole: rule.targetRole,
    maxDuration: rule.maxDuration,
    maxAdvanceDays: rule.maxAdvanceDays,
    minCancelHours: rule.minCancelHours,
    maxActiveReservations: rule.maxActiveReservations,
    priority: rule.priority,
    minCreditScore: rule.minCreditScore,
  }
  showModal.value = true
}

// -- Mutations --
const saveMutation = useMutation({
  mutationFn: (params: { id?: number; data: RuleCreateParams }) =>
    params.id ? updateRule(params.id, params.data) : createRule(params.data),
  onSuccess: () => {
    message.success(editingRule.value ? RULES_MANAGE_TEXT.message.updated : RULES_MANAGE_TEXT.message.created)
    showModal.value = false
    queryClient.invalidateQueries({ queryKey: ['rules'] })
  },
  onError: () => {
    message.error(RULES_MANAGE_TEXT.message.operationFailed)
  },
  onSettled: () => {
    saving.value = false
  },
})

async function handleSave() {
  try { await formRef.value?.validate() } catch { return }
  saving.value = true
  saveMutation.mutate({
    id: editingRule.value?.id,
    data: model.value,
  })
}

const toggleMutation = useMutation({
  mutationFn: ({ id, enabled }: { id: number; enabled: boolean }) => toggleRule(id, enabled),
  onSuccess: () => {
    queryClient.invalidateQueries({ queryKey: ['rules'] })
  },
  onError: () => {
    message.error(RULES_MANAGE_TEXT.message.operationFailed)
  },
})

function handleToggle(id: number, enabled: boolean) {
  toggleMutation.mutate({ id, enabled })
}

const deleteMutation = useMutation({
  mutationFn: deleteRule,
  onSuccess: () => {
    message.success(RULES_MANAGE_TEXT.message.deleted)
    queryClient.invalidateQueries({ queryKey: ['rules'] })
  },
  onError: () => {
    message.error(RULES_MANAGE_TEXT.message.deleteFailed)
  },
})

function handleDelete(id: number) {
  dialog.warning({
    title: RULES_MANAGE_TEXT.deleteConfirm.title,
    content: RULES_MANAGE_TEXT.deleteConfirm.content,
    positiveText: RULES_MANAGE_TEXT.deleteConfirm.positiveText,
    negativeText: RULES_MANAGE_TEXT.deleteConfirm.negativeText,
    onPositiveClick: () => {
      deleteMutation.mutate(id)
    },
  })
}
</script>

<template>
  <div class="space-y-6">
    <!-- Section A: Hero Banner -->
    <div class="bg-gradient-to-r from-green-400 to-emerald-600 rounded-3xl p-8 relative overflow-hidden animate-fade-in-up">
      <div class="absolute -top-10 -right-10 w-40 h-40 bg-white/10 rounded-full" />
      <div class="absolute -bottom-8 -left-8 w-32 h-32 bg-white/10 rounded-full" />
      <div class="absolute top-1/2 right-1/4 w-20 h-20 bg-white/5 rounded-full" />

      <div class="relative z-10">
        <div class="flex items-start justify-between">
          <div>
            <h1 class="text-3xl font-bold tracking-tight text-white">
              {{ RULES_MANAGE_TEXT.title }}
            </h1>
            <p class="mt-2 text-white/70">{{ RULES_MANAGE_TEXT.subtitle }}</p>
          </div>
          <button
            class="hidden sm:flex items-center gap-2 px-5 py-2.5 rounded-2xl text-sm font-medium text-white border border-white/30 bg-white/10 backdrop-blur-sm hover:bg-white/20 transition-all duration-200"
            @click="openCreate"
          >
            <NIcon :size="18"><AddOutline /></NIcon>
            {{ RULES_MANAGE_TEXT.createButton }}
          </button>
        </div>

        <!-- Search bar -->
        <div class="mt-6 max-w-md">
          <div class="bg-white/20 backdrop-blur-xl border border-white/30 rounded-2xl px-4 py-2">
            <NInput
              v-model:value="searchKeyword"
              :placeholder="RULES_MANAGE_TEXT.searchPlaceholder"
              clearable
              class="!bg-transparent"
              :bordered="false"
            >
              <template #prefix>
                <NIcon class="text-white/60"><SearchOutline /></NIcon>
              </template>
            </NInput>
          </div>
        </div>
      </div>
    </div>

    <!-- Section B: Stat Cards -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-5">
      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-1">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm text-gray-500">{{ RULES_MANAGE_TEXT.stats.total }}</p>
            <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ totalCount }}</p>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-emerald-50 flex items-center justify-center">
            <NIcon :component="SettingsOutline" :size="24" class="text-emerald-500" />
          </div>
        </div>
      </div>

      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-2">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm text-gray-500">{{ RULES_MANAGE_TEXT.stats.enabled }}</p>
            <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ enabledCount }}</p>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-blue-50 flex items-center justify-center">
            <NIcon :component="CheckmarkCircleOutline" :size="24" class="text-blue-500" />
          </div>
        </div>
      </div>

      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-3">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm text-gray-500">{{ RULES_MANAGE_TEXT.stats.disabled }}</p>
            <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ disabledCount }}</p>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-amber-50 flex items-center justify-center">
            <NIcon :component="CloseCircleOutline" :size="24" class="text-amber-500" />
          </div>
        </div>
      </div>

      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-4">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm text-gray-500">{{ RULES_MANAGE_TEXT.stats.avgCredit }}</p>
            <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ avgCreditScore }}</p>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-purple-50 flex items-center justify-center">
            <NIcon :component="ShieldCheckmarkOutline" :size="24" class="text-purple-500" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section C: Filter Chips -->
    <div class="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 animate-fade-in-up stagger-5">
      <!-- Role filters -->
      <div class="flex items-center gap-2 flex-wrap">
        <button
          v-for="filter in roleFilters"
          :key="String(filter.value)"
          class="px-4 py-2 rounded-2xl text-sm font-medium transition-all duration-200 flex items-center gap-1.5"
          :class="roleFilter === filter.value
            ? 'bg-emerald-500 text-white shadow-md shadow-emerald-200'
            : 'bg-white/70 text-gray-600 hover:bg-gray-50 border border-gray-100'"
          @click="roleFilter = filter.value"
        >
          <NIcon :size="16"><component :is="filter.icon" /></NIcon>
          {{ filter.label }}
          <span
            class="ml-1 px-1.5 py-0.5 rounded-full text-[11px] font-semibold"
            :class="roleFilter === filter.value ? 'bg-white/20 text-white' : 'bg-gray-100 text-gray-500'"
          >{{ getRoleFilterCount(filter.value) }}</span>
        </button>
      </div>

      <!-- Status filters -->
      <div class="flex items-center gap-2">
        <button
          class="px-4 py-2 rounded-2xl text-sm font-medium transition-all duration-200"
          :class="statusFilter === null
            ? 'bg-emerald-500 text-white shadow-md shadow-emerald-200'
            : 'bg-white/70 text-gray-600 hover:bg-gray-50 border border-gray-100'"
          @click="statusFilter = null"
        >{{ RULES_MANAGE_TEXT.filter.allStatus }}</button>
        <button
          class="px-4 py-2 rounded-2xl text-sm font-medium transition-all duration-200"
          :class="statusFilter === true
            ? 'bg-emerald-500 text-white shadow-md shadow-emerald-200'
            : 'bg-white/70 text-gray-600 hover:bg-gray-50 border border-gray-100'"
          @click="statusFilter = true"
        >{{ RULES_MANAGE_TEXT.filter.enabled }}</button>
        <button
          class="px-4 py-2 rounded-2xl text-sm font-medium transition-all duration-200"
          :class="statusFilter === false
            ? 'bg-emerald-500 text-white shadow-md shadow-emerald-200'
            : 'bg-white/70 text-gray-600 hover:bg-gray-50 border border-gray-100'"
          @click="statusFilter = false"
        >{{ RULES_MANAGE_TEXT.filter.disabled }}</button>
      </div>
    </div>

    <!-- Section D: Results Count -->
    <div class="text-sm text-gray-500 animate-fade-in-up stagger-6">
      {{ RULES_MANAGE_TEXT.summary.totalPrefix }}
      <strong class="text-gray-900">{{ filteredRules.length }}</strong>
      {{ RULES_MANAGE_TEXT.summary.totalSuffix }}
    </div>

    <!-- Section F: Error State -->
    <NResult
      v-if="isError"
      status="error"
      :title="RULES_MANAGE_TEXT.result.loadFailedTitle"
      :description="RULES_MANAGE_TEXT.result.loadFailedDescription"
    />

    <!-- Section F: Loading Skeleton -->
    <div v-else-if="loading && !allRules.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
      <div
        v-for="i in 6"
        :key="i"
        class="bg-white/70 backdrop-blur-xl border border-gray-100 rounded-3xl p-6 animate-pulse"
      >
        <div class="flex items-center justify-between mb-4">
          <div class="h-5 w-16 bg-gray-200 rounded-full" />
          <div class="h-6 w-10 bg-gray-200 rounded-full" />
        </div>
        <div class="h-5 w-32 bg-gray-200 rounded mb-2" />
        <div class="flex items-center gap-2 mb-4">
          <div class="h-3 w-3 bg-gray-200 rounded-full" />
          <div class="h-4 w-20 bg-gray-200 rounded" />
        </div>
        <div class="border-t border-gray-100 my-4" />
        <div class="grid grid-cols-2 gap-3 mb-4">
          <div v-for="j in 4" :key="j">
            <div class="h-3 w-14 bg-gray-200 rounded mb-1" />
            <div class="h-5 w-10 bg-gray-200 rounded" />
          </div>
        </div>
        <div class="h-2 w-full bg-gray-200 rounded-full mb-4" />
        <div class="border-t border-gray-100 my-4" />
        <div class="flex gap-3">
          <div class="h-9 flex-1 bg-gray-200 rounded-xl" />
          <div class="h-9 flex-1 bg-gray-200 rounded-xl" />
        </div>
      </div>
    </div>

    <!-- Section E: Rule Cards Grid -->
    <TransitionGroup
      v-else-if="filteredRules.length"
      name="grid-item"
      tag="div"
      class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5"
    >
      <div
        v-for="(rule, index) in filteredRules"
        :key="rule.id"
        class="bg-white/70 backdrop-blur-xl border border-gray-100 rounded-3xl p-6 card-hover-lift hover-glow-green animate-fade-in-up"
        :style="{ animationDelay: `${(index + 1) * 50}ms` }"
      >
        <!-- Row 1: Role badge + Switch -->
        <div class="flex items-center justify-between mb-3">
          <span
            class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-xs font-medium"
            :class="[roleBadgeConfig[rule.targetRole].bg, roleBadgeConfig[rule.targetRole].text]"
          >
            <NIcon :size="12">
              <component :is="rule.targetRole === 'teacher' ? SchoolOutline : rule.targetRole === 'student' ? PersonOutline : PeopleOutline" />
            </NIcon>
            {{ RULE_TARGET_ROLE_LABELS[rule.targetRole] }}
          </span>
          <NSwitch
            :value="rule.enabled"
            @update:value="(v: boolean) => handleToggle(rule.id, v)"
          />
        </div>

        <!-- Row 2: Rule name -->
        <p class="text-base font-semibold text-gray-900 truncate mb-2">{{ rule.name }}</p>

        <!-- Row 3: Status dot + Priority -->
        <div class="flex items-center gap-2 mb-4">
          <span
            class="w-2.5 h-2.5 rounded-full"
            :class="rule.enabled ? 'bg-emerald-400 animate-status-breathe' : 'bg-gray-300'"
          />
          <span class="text-sm" :class="rule.enabled ? 'text-emerald-600' : 'text-gray-400'">
            {{ rule.enabled ? RULES_MANAGE_TEXT.card.enabled : RULES_MANAGE_TEXT.card.disabled }}
          </span>
          <span class="text-gray-300 mx-1">|</span>
          <span class="text-sm text-gray-400">{{ RULES_MANAGE_TEXT.card.priority }} {{ rule.priority }}</span>
        </div>

        <!-- Divider -->
        <div class="border-t border-gray-100 mb-4" />

        <!-- Row 5: 2x2 Metrics Grid -->
        <div class="grid grid-cols-2 gap-3 mb-4">
          <div>
            <p class="text-[11px] text-gray-400 mb-0.5">{{ RULES_MANAGE_TEXT.card.maxDuration }}</p>
            <p class="text-sm font-semibold text-gray-900">{{ rule.maxDuration }} {{ RULES_MANAGE_TEXT.card.hourUnit }}</p>
          </div>
          <div>
            <p class="text-[11px] text-gray-400 mb-0.5">{{ RULES_MANAGE_TEXT.card.maxAdvanceDays }}</p>
            <p class="text-sm font-semibold text-gray-900">{{ rule.maxAdvanceDays }} {{ RULES_MANAGE_TEXT.card.dayUnit }}</p>
          </div>
          <div>
            <p class="text-[11px] text-gray-400 mb-0.5">{{ RULES_MANAGE_TEXT.card.minCancelHours }}</p>
            <p class="text-sm font-semibold text-gray-900">{{ rule.minCancelHours }} {{ RULES_MANAGE_TEXT.card.hourUnit }}</p>
          </div>
          <div>
            <p class="text-[11px] text-gray-400 mb-0.5">{{ RULES_MANAGE_TEXT.card.maxActiveReservations }}</p>
            <p class="text-sm font-semibold text-gray-900">{{ rule.maxActiveReservations }} {{ RULES_MANAGE_TEXT.card.countUnit }}</p>
          </div>
        </div>

        <!-- Row 6: Credit score progress bar -->
        <div class="mb-4">
          <div class="flex items-center justify-between mb-1.5">
            <p class="text-[11px] text-gray-400">{{ RULES_MANAGE_TEXT.card.minCreditScore }}</p>
            <p class="text-sm font-semibold text-gray-900">{{ rule.minCreditScore }}</p>
          </div>
          <div class="h-2 rounded-full w-full" :class="getCreditBarBg(rule.minCreditScore)">
            <div
              class="h-2 rounded-full transition-all duration-500"
              :class="getCreditColor(rule.minCreditScore)"
              :style="{ width: `${Math.min(rule.minCreditScore, 100)}%` }"
            />
          </div>
        </div>

        <!-- Divider -->
        <div class="border-t border-gray-100 mb-4" />

        <!-- Row 8: Action buttons -->
        <div class="flex gap-3">
          <button
            class="flex-1 flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 bg-emerald-50 text-emerald-700 hover:bg-emerald-100"
            @click="openEdit(rule)"
          >
            <NIcon :size="16"><CreateOutline /></NIcon>
            {{ RULES_MANAGE_TEXT.card.edit }}
          </button>
          <button
            class="flex-1 flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 bg-red-50 text-red-600 hover:bg-red-100"
            @click="handleDelete(rule.id)"
          >
            <NIcon :size="16"><TrashOutline /></NIcon>
            {{ RULES_MANAGE_TEXT.card.delete }}
          </button>
        </div>
      </div>
    </TransitionGroup>

    <!-- Section F: Empty State -->
    <div v-else-if="!loading" class="py-20 flex flex-col items-center animate-fade-in-scale">
      <div class="w-20 h-20 rounded-3xl bg-green-50 flex items-center justify-center mb-4">
        <NIcon :size="36" color="#22C55E"><SettingsOutline /></NIcon>
      </div>
      <p class="text-base font-medium text-gray-900 mb-2">{{ RULES_MANAGE_TEXT.result.emptyRules }}</p>
      <p class="text-sm text-gray-400 mb-4">
        {{ hasActiveFilters ? RULES_MANAGE_TEXT.result.emptyFilteredRules : RULES_MANAGE_TEXT.result.emptyDescription }}
      </p>
      <NButton v-if="!hasActiveFilters" type="primary" size="small" @click="openCreate">
        {{ RULES_MANAGE_TEXT.result.emptyActionButton }}
      </NButton>
    </div>

    <!-- Section G: Form Modal -->
    <NModal
      v-model:show="showModal"
      preset="card"
      :title="editingRule ? RULES_MANAGE_TEXT.form.modalTitleEdit : RULES_MANAGE_TEXT.form.modalTitleCreate"
      :bordered="false"
      :segmented="{ content: true }"
      class="!w-[640px] !max-w-[90vw]"
    >
      <NForm ref="formRef" :model="model" :rules="formRules" label-placement="top">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-4">
          <NFormItem path="name" :label="RULES_MANAGE_TEXT.form.fields.name" class="sm:col-span-2">
            <NInput v-model:value="model.name" :placeholder="RULES_MANAGE_TEXT.form.fields.namePlaceholder" />
          </NFormItem>
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.targetRole" class="sm:col-span-2">
            <NSelect v-model:value="model.targetRole" :options="roleOptions" />
          </NFormItem>
        </div>

        <!-- Section: Time constraints -->
        <p class="text-xs font-semibold text-gray-400 uppercase tracking-wider mt-6 mb-4">{{ RULES_MANAGE_TEXT.form.sectionTime }}</p>
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-4">
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.maxDuration">
            <NInputNumber v-model:value="model.maxDuration" :min="1" class="w-full">
              <template #suffix>{{ RULES_MANAGE_TEXT.card.hourUnit }}</template>
            </NInputNumber>
          </NFormItem>
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.maxAdvanceDays">
            <NInputNumber v-model:value="model.maxAdvanceDays" :min="1" class="w-full">
              <template #suffix>{{ RULES_MANAGE_TEXT.card.dayUnit }}</template>
            </NInputNumber>
          </NFormItem>
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.minCancelHours">
            <NInputNumber v-model:value="model.minCancelHours" :min="0" class="w-full">
              <template #suffix>{{ RULES_MANAGE_TEXT.card.hourUnit }}</template>
            </NInputNumber>
          </NFormItem>
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.maxActiveReservations">
            <NInputNumber v-model:value="model.maxActiveReservations" :min="1" class="w-full" />
          </NFormItem>
        </div>

        <!-- Section: Access control -->
        <p class="text-xs font-semibold text-gray-400 uppercase tracking-wider mt-6 mb-4">{{ RULES_MANAGE_TEXT.form.sectionAccess }}</p>
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-4">
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.priority">
            <NInputNumber v-model:value="model.priority" :min="0" class="w-full" />
          </NFormItem>
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.minCreditScore">
            <NInputNumber v-model:value="model.minCreditScore" :min="0" class="w-full" />
          </NFormItem>
        </div>
      </NForm>

      <template #footer>
        <div class="flex gap-3 justify-end">
          <NButton @click="showModal = false">{{ RULES_MANAGE_TEXT.form.actions.cancel }}</NButton>
          <NButton type="primary" :loading="saving" @click="handleSave">{{ RULES_MANAGE_TEXT.form.actions.save }}</NButton>
        </div>
      </template>
    </NModal>
  </div>
</template>
