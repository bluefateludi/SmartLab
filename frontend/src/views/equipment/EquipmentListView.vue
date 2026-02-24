<script setup lang="ts">
import { reactive, computed } from 'vue'
import { NInput, NSelect, NButton, NIcon, NSpin, NPagination, NResult } from 'naive-ui'
import { SearchOutline, AddOutline, HardwareChipOutline } from '@vicons/ionicons5'
import { useQuery } from '@tanstack/vue-query'
import { useRouter, useRoute } from 'vue-router'
import { getEquipmentList } from '@/api/modules/equipment'
import type { EquipmentStatus } from '@/api/types/equipment'
import { useDictStore } from '@/stores/dict'
import { usePermission } from '@/composables/usePermission'
import { ROLE_ADMIN } from '@/constants/roles'
import EquipmentCard from '@/components/equipment/EquipmentCard.vue'
import { refDebounced } from '@vueuse/core'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

useScrollAnimation()

const router = useRouter()
const route = useRoute()
const dictStore = useDictStore()
const { hasRole } = usePermission()
const isAdmin = hasRole(ROLE_ADMIN)

const query = reactive({
  keyword: '',
  category: null as string | null,
  status: null as EquipmentStatus | null,
  page: 1,
  size: 12,
})

const keywordRef = computed(() => query.keyword)
const debouncedKeyword = refDebounced(keywordRef, 300)

const queryParams = computed(() => ({
  keyword: debouncedKeyword.value || undefined,
  category: query.category ?? undefined,
  status: query.status ?? undefined,
  page: query.page,
  size: query.size,
}))
const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: ['equipment', 'list', queryParams],
  queryFn: () => getEquipmentList(queryParams.value).then(r => r.data.data),
  placeholderData: (prev) => prev,
})
const equipment = computed(() => pageData.value?.records ?? [])
const total = computed(() => pageData.value?.total ?? 0)

const categoryOptions = dictStore.getDict('equipmentCategory').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

const statusOptions = dictStore.getDict('equipmentStatus').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

const hasActiveFilters = computed(() => query.category !== null || query.status !== null || debouncedKeyword.value)

function handleSearch() {
  query.page = 1
}

function handleCategoryChip(value: string | null) {
  query.category = value
  query.page = 1
}

function handleBook(id: number) {
  router.push(`/reservation/${id}`)
}

function handleDetail(id: number) {
  const prefix = route.path.startsWith('/admin') ? '/admin' : ''
  router.push(`${prefix}/equipment/${id}`)
}
</script>

<template>
  <div class="space-y-6">
    <!-- A. Hero Banner -->
    <div class="scroll-reveal bg-[#00b4d8] border-2 md:border-4 border-black rounded-none p-8 relative overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <!-- Decorative blocks -->
      <div class="absolute -top-4 -right-4 w-24 h-24 bg-[#ffbe0b] border-2 md:border-4 border-black rounded-none rotate-12" />
      <div class="absolute -bottom-6 -left-6 w-20 h-20 bg-[#ff006e] border-2 md:border-4 border-black rounded-none -rotate-6" />

      <div class="relative z-10">
        <div class="flex items-start justify-between mb-6">
          <div>
            <h1 class="text-3xl font-black uppercase tracking-tight text-black font-mono">
              实验设备
            </h1>
            <p class="mt-2 font-mono font-bold text-black/70">
              共 {{ total }} 台设备
            </p>
          </div>
          <NButton
            v-if="isAdmin"
            class="!bg-[#ffbe0b] !text-black !border-2 md:!border-4 !border-black !rounded-none !font-black !uppercase !font-mono !shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none hover:!translate-x-[2px] hover:!translate-y-[2px] !transition-all"
            @click="router.push('/admin/equipment/create')"
          >
            <template #icon><NIcon><AddOutline /></NIcon></template>
            添加设备
          </NButton>
        </div>

        <div class="bg-white border-2 md:border-4 border-black rounded-none px-4 py-2 max-w-md shadow-[3px_3px_0px_0px_rgba(0,0,0,1)]">
          <NInput
            v-model:value="query.keyword"
            placeholder="搜索设备名称或型号..."
            clearable
            class="!bg-transparent font-mono"
            :bordered="false"
            @keydown.enter="handleSearch"
          >
            <template #prefix>
              <NIcon class="text-black/50"><SearchOutline /></NIcon>
            </template>
          </NInput>
        </div>
      </div>
    </div>

    <!-- B. Filter Chips Row -->
    <div class="scroll-reveal flex items-center gap-3 flex-wrap">
      <button
        class="px-4 py-2 rounded-none text-sm font-black uppercase font-mono transition-all border-2 border-black"
        :class="query.category === null
          ? 'bg-[#8338ec] text-white shadow-[3px_3px_0px_0px_rgba(0,0,0,1)]'
          : 'bg-white text-black hover:bg-[#ffbe0b]'"
        @click="handleCategoryChip(null)"
      >
        全部类型
      </button>
      <button
        v-for="opt in categoryOptions"
        :key="opt.value"
        class="px-4 py-2 rounded-none text-sm font-black uppercase font-mono transition-all border-2 border-black"
        :class="query.category === opt.value
          ? 'bg-[#8338ec] text-white shadow-[3px_3px_0px_0px_rgba(0,0,0,1)]'
          : 'bg-white text-black hover:bg-[#ffbe0b]'"
        @click="handleCategoryChip(opt.value)"
      >
        {{ opt.label }}
      </button>

      <NSelect
        v-model:value="query.status"
        :options="statusOptions"
        placeholder="设备状态"
        clearable
        class="w-36 ml-auto"
        @update:value="handleSearch"
      />
    </div>

    <!-- C. Results Count -->
    <div class="text-sm font-mono font-bold text-black/60">
      找到 <strong class="text-black font-black">{{ total }}</strong> 台设备
    </div>

    <!-- D. Equipment Grid -->
    <NSpin :show="loading">
      <NResult v-if="isError" status="error" title="加载失败" description="无法获取设备列表，请稍后重试" />
      <div v-else-if="equipment.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
        <div
          v-for="(e, index) in equipment"
          :key="e.id"
          class="animate-fade-in-up"
          :style="{ animationDelay: index * 50 + 'ms' }"
        >
          <EquipmentCard
            :equipment="e"
            @book="handleBook"
            @detail="handleDetail"
          />
        </div>
      </div>

      <!-- E. Enhanced Empty State -->
      <div v-else class="py-20 flex flex-col items-center">
        <div class="w-20 h-20 rounded-none border-2 md:border-4 border-black bg-[#ffbe0b] flex items-center justify-center mb-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <NIcon :size="36" color="#000"><HardwareChipOutline /></NIcon>
        </div>
        <p class="text-base font-black font-mono text-black mb-2 uppercase">暂无设备</p>
        <p class="text-sm font-mono text-black/50 mb-4">
          {{ hasActiveFilters ? '没有找到符合条件的设备，试试其他筛选条件' : '还没有添加任何设备' }}
        </p>
        <NButton
          v-if="isAdmin"
          class="!bg-[#ff006e] !text-white !border-2 md:!border-4 !border-black !rounded-none !font-black !uppercase !font-mono !shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none hover:!translate-x-[2px] hover:!translate-y-[2px] !transition-all"
          @click="router.push('/admin/equipment/create')"
        >
          <template #icon><NIcon><AddOutline /></NIcon></template>
          添加设备
        </NButton>
      </div>
    </NSpin>

    <!-- F. Pagination -->
    <div v-if="total > query.size" class="flex justify-center">
      <NPagination
        :page="query.page"
        :page-count="Math.ceil(total / query.size)"
        @update:page="(p) => { query.page = p }"
      />
    </div>
  </div>
</template>
