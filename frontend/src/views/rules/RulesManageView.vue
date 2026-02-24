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
  all: { bg: 'bg-[#06d6a0]', text: 'text-black' },
  teacher: { bg: 'bg-[#00b4d8]', text: 'text-black' },
  student: { bg: 'bg-[#8338ec]', text: 'text-white' },
}

// -- Helpers --
function getCreditColor(score: number): string {
  if (score >= 80) return 'bg-[#06d6a0]'
  if (score >= 60) return 'bg-[#ffbe0b]'
  return 'bg-[#ff006e]'
}

function getCreditBarBg(score: number): string {
  if (score >= 80) return 'bg-[#06d6a0]/20'
  if (score >= 60) return 'bg-[#ffbe0b]/20'
  return 'bg-[#ff006e]/20'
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
  <div class="space-y-6 font-mono">
    <!-- Section A: Hero Banner -->
    <div class="bg-[#ffbe0b] border-4 border-black rounded-none p-8 relative overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <div class="absolute -top-6 -right-6 w-32 h-32 border-4 border-black bg-[#ff006e] rotate-12" />
      <div class="absolute -bottom-4 -left-4 w-24 h-24 border-4 border-black bg-[#00b4d8] -rotate-6" />

      <div class="relative z-10">
        <div class="flex items-start justify-between">
          <div>
            <h1 class="text-2xl md:text-4xl font-black uppercase tracking-tight text-black">
              {{ RULES_MANAGE_TEXT.title }}
            </h1>
            <p class="mt-2 font-mono text-black/70 font-bold">{{ RULES_MANAGE_TEXT.subtitle }}</p>
          </div>
          <button
            class="hidden sm:flex items-center gap-2 px-5 py-2.5 rounded-none text-sm font-black uppercase text-white bg-[#ff006e] border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            @click="openCreate"
          >
            <NIcon :size="18"><AddOutline /></NIcon>
            {{ RULES_MANAGE_TEXT.createButton }}
          </button>
        </div>

        <!-- Search bar -->
        <div class="mt-6 max-w-md">
          <div class="bg-white border-4 border-black rounded-none px-4 py-2 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
            <NInput
              v-model:value="searchKeyword"
              :placeholder="RULES_MANAGE_TEXT.searchPlaceholder"
              clearable
              class="!bg-transparent font-mono"
              :bordered="false"
            >
              <template #prefix>
                <NIcon class="text-black"><SearchOutline /></NIcon>
              </template>
            </NInput>
          </div>
        </div>
      </div>
    </div>

    <!-- Section B: Stat Cards -->
    <div class="scroll-reveal grid grid-cols-2 lg:grid-cols-4 gap-5">
      <div class="bg-white border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-bold uppercase text-black">{{ RULES_MANAGE_TEXT.stats.total }}</p>
            <p class="text-3xl font-black text-black mt-1">{{ totalCount }}</p>
          </div>
          <div class="w-12 h-12 rounded-none bg-[#06d6a0] border-4 border-black flex items-center justify-center">
            <NIcon :component="SettingsOutline" :size="24" class="text-black" />
          </div>
        </div>
      </div>

      <div class="bg-white border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-bold uppercase text-black">{{ RULES_MANAGE_TEXT.stats.enabled }}</p>
            <p class="text-3xl font-black text-black mt-1">{{ enabledCount }}</p>
          </div>
          <div class="w-12 h-12 rounded-none bg-[#00b4d8] border-4 border-black flex items-center justify-center">
            <NIcon :component="CheckmarkCircleOutline" :size="24" class="text-black" />
          </div>
        </div>
      </div>

      <div class="bg-white border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-bold uppercase text-black">{{ RULES_MANAGE_TEXT.stats.disabled }}</p>
            <p class="text-3xl font-black text-black mt-1">{{ disabledCount }}</p>
          </div>
          <div class="w-12 h-12 rounded-none bg-[#ffbe0b] border-4 border-black flex items-center justify-center">
            <NIcon :component="CloseCircleOutline" :size="24" class="text-black" />
          </div>
        </div>
      </div>

      <div class="bg-white border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-bold uppercase text-black">{{ RULES_MANAGE_TEXT.stats.avgCredit }}</p>
            <p class="text-3xl font-black text-black mt-1">{{ avgCreditScore }}</p>
          </div>
          <div class="w-12 h-12 rounded-none bg-[#8338ec] border-4 border-black flex items-center justify-center">
            <NIcon :component="ShieldCheckmarkOutline" :size="24" class="text-white" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section C: Filter Chips -->
    <div class="scroll-reveal flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
      <!-- Role filters -->
      <div class="flex items-center gap-2 flex-wrap">
        <button
          v-for="filter in roleFilters"
          :key="String(filter.value)"
          class="px-4 py-2 rounded-none text-sm font-black uppercase transition-all flex items-center gap-1.5 border-4 border-black"
          :class="roleFilter === filter.value
            ? 'bg-[#8338ec] text-white shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
            : 'bg-white text-black hover:bg-[#ffbe0b] shadow-[2px_2px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px]'"
          @click="roleFilter = filter.value"
        >
          <NIcon :size="16"><component :is="filter.icon" /></NIcon>
          {{ filter.label }}
          <span
            class="ml-1 px-1.5 py-0.5 rounded-none text-[11px] font-black border-2 border-black"
            :class="roleFilter === filter.value ? 'bg-white/20 text-white border-white/40' : 'bg-[#ffbe0b] text-black'"
          >{{ getRoleFilterCount(filter.value) }}</span>
        </button>
      </div>

      <!-- Status filters -->
      <div class="flex items-center gap-2">
        <button
          class="px-4 py-2 rounded-none text-sm font-black uppercase transition-all border-4 border-black"
          :class="statusFilter === null
            ? 'bg-[#8338ec] text-white shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
            : 'bg-white text-black hover:bg-[#ffbe0b] shadow-[2px_2px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px]'"
          @click="statusFilter = null"
        >{{ RULES_MANAGE_TEXT.filter.allStatus }}</button>
        <button
          class="px-4 py-2 rounded-none text-sm font-black uppercase transition-all border-4 border-black"
          :class="statusFilter === true
            ? 'bg-[#06d6a0] text-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
            : 'bg-white text-black hover:bg-[#06d6a0] shadow-[2px_2px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px]'"
          @click="statusFilter = true"
        >{{ RULES_MANAGE_TEXT.filter.enabled }}</button>
        <button
          class="px-4 py-2 rounded-none text-sm font-black uppercase transition-all border-4 border-black"
          :class="statusFilter === false
            ? 'bg-[#ff006e] text-white shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
            : 'bg-white text-black hover:bg-[#ff006e] hover:text-white shadow-[2px_2px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px]'"
          @click="statusFilter = false"
        >{{ RULES_MANAGE_TEXT.filter.disabled }}</button>
      </div>
    </div>

    <!-- Section D: Results Count -->
    <div class="text-sm font-bold font-mono text-black border-b-4 border-black pb-2 inline-block">
      {{ RULES_MANAGE_TEXT.summary.totalPrefix }}
      <strong class="text-[#ff006e] text-lg font-black">{{ filteredRules.length }}</strong>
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
        class="bg-white border-4 border-black rounded-none p-6 animate-pulse"
      >
        <div class="flex items-center justify-between mb-4">
          <div class="h-5 w-16 bg-black/10 rounded-none" />
          <div class="h-6 w-10 bg-black/10 rounded-none" />
        </div>
        <div class="h-5 w-32 bg-black/10 rounded-none mb-2" />
        <div class="flex items-center gap-2 mb-4">
          <div class="h-3 w-3 bg-black/10 rounded-none" />
          <div class="h-4 w-20 bg-black/10 rounded-none" />
        </div>
        <div class="border-t-4 border-black my-4" />
        <div class="grid grid-cols-2 gap-3 mb-4">
          <div v-for="j in 4" :key="j">
            <div class="h-3 w-14 bg-black/10 rounded-none mb-1" />
            <div class="h-5 w-10 bg-black/10 rounded-none" />
          </div>
        </div>
        <div class="h-3 w-full bg-black/10 rounded-none mb-4" />
        <div class="border-t-4 border-black my-4" />
        <div class="flex gap-3">
          <div class="h-9 flex-1 bg-black/10 rounded-none" />
          <div class="h-9 flex-1 bg-black/10 rounded-none" />
        </div>
      </div>
    </div>

    <!-- Section E: Rule Cards Grid -->
    <TransitionGroup
      v-else-if="filteredRules.length"
      name="grid-item"
      tag="div"
      class="scroll-reveal grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5"
    >
      <div
        v-for="(rule, index) in filteredRules"
        :key="rule.id"
        class="bg-white border-4 border-black rounded-none p-6 shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
        :style="{ animationDelay: `${(index + 1) * 50}ms` }"
      >
        <!-- Row 1: Role badge + Switch -->
        <div class="flex items-center justify-between mb-3">
          <span
            class="inline-flex items-center gap-1 px-2.5 py-1 rounded-none text-xs font-black uppercase border-2 border-black"
            :class="[roleBadgeConfig[rule.targetRole].bg, roleBadgeConfig[rule.targetRole].text]"
          >
            <NIcon :size="12">
              <component :is="rule.targetRole === 'teacher' ? SchoolOutline : rule.targetRole === 'student' ? PersonOutline : PeopleOutline" />
            </NIcon>
            {{ RULE_TARGET_ROLE_LABELS[rule.targetRole] }}
          </span>
          <div class="border-2 border-black rounded-none p-0.5">
            <NSwitch
              :value="rule.enabled"
              @update:value="(v: boolean) => handleToggle(rule.id, v)"
            />
          </div>
        </div>

        <!-- Row 2: Rule name -->
        <p class="text-base font-black text-black truncate mb-2 uppercase">{{ rule.name }}</p>

        <!-- Row 3: Status dot + Priority -->
        <div class="flex items-center gap-2 mb-4">
          <span
            class="w-3 h-3 rounded-none border-2 border-black"
            :class="rule.enabled ? 'bg-[#06d6a0]' : 'bg-[#ff006e]'"
          />
          <span class="text-sm font-bold" :class="rule.enabled ? 'text-black' : 'text-[#ff006e]'">
            {{ rule.enabled ? RULES_MANAGE_TEXT.card.enabled : RULES_MANAGE_TEXT.card.disabled }}
          </span>
          <span class="text-black font-black mx-1">|</span>
          <span class="text-sm font-bold text-black">{{ RULES_MANAGE_TEXT.card.priority }} {{ rule.priority }}</span>
        </div>

        <!-- Divider -->
        <div class="border-t-4 border-black mb-4" />

        <!-- Row 5: 2x2 Metrics Grid -->
        <div class="grid grid-cols-2 gap-3 mb-4">
          <div class="bg-[#00b4d8]/10 border-2 border-black p-2 rounded-none">
            <p class="text-[11px] font-bold uppercase text-black/60 mb-0.5">{{ RULES_MANAGE_TEXT.card.maxDuration }}</p>
            <p class="text-sm font-black text-black">{{ rule.maxDuration }} {{ RULES_MANAGE_TEXT.card.hourUnit }}</p>
          </div>
          <div class="bg-[#8338ec]/10 border-2 border-black p-2 rounded-none">
            <p class="text-[11px] font-bold uppercase text-black/60 mb-0.5">{{ RULES_MANAGE_TEXT.card.maxAdvanceDays }}</p>
            <p class="text-sm font-black text-black">{{ rule.maxAdvanceDays }} {{ RULES_MANAGE_TEXT.card.dayUnit }}</p>
          </div>
          <div class="bg-[#ffbe0b]/10 border-2 border-black p-2 rounded-none">
            <p class="text-[11px] font-bold uppercase text-black/60 mb-0.5">{{ RULES_MANAGE_TEXT.card.minCancelHours }}</p>
            <p class="text-sm font-black text-black">{{ rule.minCancelHours }} {{ RULES_MANAGE_TEXT.card.hourUnit }}</p>
          </div>
          <div class="bg-[#ff006e]/10 border-2 border-black p-2 rounded-none">
            <p class="text-[11px] font-bold uppercase text-black/60 mb-0.5">{{ RULES_MANAGE_TEXT.card.maxActiveReservations }}</p>
            <p class="text-sm font-black text-black">{{ rule.maxActiveReservations }} {{ RULES_MANAGE_TEXT.card.countUnit }}</p>
          </div>
        </div>

        <!-- Row 6: Credit score progress bar -->
        <div class="mb-4">
          <div class="flex items-center justify-between mb-1.5">
            <p class="text-[11px] font-bold uppercase text-black/60">{{ RULES_MANAGE_TEXT.card.minCreditScore }}</p>
            <p class="text-sm font-black text-black">{{ rule.minCreditScore }}</p>
          </div>
          <div class="h-3 rounded-none w-full border-2 border-black" :class="getCreditBarBg(rule.minCreditScore)">
            <div
              class="h-full rounded-none transition-all duration-500"
              :class="getCreditColor(rule.minCreditScore)"
              :style="{ width: `${Math.min(rule.minCreditScore, 100)}%` }"
            />
          </div>
        </div>

        <!-- Divider -->
        <div class="border-t-4 border-black mb-4" />

        <!-- Row 8: Action buttons -->
        <div class="flex gap-3">
          <button
            class="flex-1 flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-none text-sm font-black uppercase transition-all bg-[#00b4d8] text-black border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px]"
            @click="openEdit(rule)"
          >
            <NIcon :size="16"><CreateOutline /></NIcon>
            {{ RULES_MANAGE_TEXT.card.edit }}
          </button>
          <button
            class="flex-1 flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-none text-sm font-black uppercase transition-all bg-[#ff006e] text-white border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px]"
            @click="handleDelete(rule.id)"
          >
            <NIcon :size="16"><TrashOutline /></NIcon>
            {{ RULES_MANAGE_TEXT.card.delete }}
          </button>
        </div>
      </div>
    </TransitionGroup>

    <!-- Section F: Empty State -->
    <div v-else-if="!loading" class="py-20 flex flex-col items-center">
      <div class="w-20 h-20 rounded-none bg-[#ffbe0b] border-4 border-black flex items-center justify-center mb-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
        <NIcon :size="36" color="#000"><SettingsOutline /></NIcon>
      </div>
      <p class="text-base font-black uppercase text-black mb-2">{{ RULES_MANAGE_TEXT.result.emptyRules }}</p>
      <p class="text-sm font-mono font-bold text-black/60 mb-4">
        {{ hasActiveFilters ? RULES_MANAGE_TEXT.result.emptyFilteredRules : RULES_MANAGE_TEXT.result.emptyDescription }}
      </p>
      <button
        v-if="!hasActiveFilters"
        class="px-6 py-2.5 rounded-none font-black uppercase text-white bg-[#ff006e] border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
        @click="openCreate"
      >
        {{ RULES_MANAGE_TEXT.result.emptyActionButton }}
      </button>
    </div>

    <!-- Section G: Form Modal -->
    <NModal
      v-model:show="showModal"
      preset="card"
      :title="editingRule ? RULES_MANAGE_TEXT.form.modalTitleEdit : RULES_MANAGE_TEXT.form.modalTitleCreate"
      :bordered="false"
      :segmented="{ content: true }"
      class="!w-[640px] !max-w-[90vw] !rounded-none !border-4 !border-black !shadow-[8px_8px_0px_0px_rgba(0,0,0,1)]"
    >
      <NForm ref="formRef" :model="model" :rules="formRules" label-placement="top" class="font-mono">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-4">
          <NFormItem path="name" :label="RULES_MANAGE_TEXT.form.fields.name" class="sm:col-span-2">
            <NInput v-model:value="model.name" :placeholder="RULES_MANAGE_TEXT.form.fields.namePlaceholder" class="font-mono" />
          </NFormItem>
          <NFormItem :label="RULES_MANAGE_TEXT.form.fields.targetRole" class="sm:col-span-2">
            <NSelect v-model:value="model.targetRole" :options="roleOptions" />
          </NFormItem>
        </div>

        <!-- Section: Time constraints -->
        <p class="text-xs font-black text-black uppercase tracking-wider mt-6 mb-4 border-b-4 border-black pb-1">{{ RULES_MANAGE_TEXT.form.sectionTime }}</p>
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
        <p class="text-xs font-black text-black uppercase tracking-wider mt-6 mb-4 border-b-4 border-black pb-1">{{ RULES_MANAGE_TEXT.form.sectionAccess }}</p>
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
          <button
            class="px-5 py-2.5 rounded-none font-black uppercase text-black bg-white border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            @click="showModal = false"
          >{{ RULES_MANAGE_TEXT.form.actions.cancel }}</button>
          <button
            class="px-5 py-2.5 rounded-none font-black uppercase text-white bg-[#ff006e] border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            :disabled="saving"
            @click="handleSave"
          >{{ saving ? '...' : RULES_MANAGE_TEXT.form.actions.save }}</button>
        </div>
      </template>
    </NModal>
  </div>
</template>
