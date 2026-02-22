<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { NModal, NInput, NIcon, NSpin, NEmpty, NTag } from 'naive-ui'
import { SearchOutline, HardwareChipOutline, FlaskOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { getEquipmentList } from '@/api/modules/equipment'
import { getLabList } from '@/api/modules/lab'

const router = useRouter()
const showModal = ref(false)
const keyword = ref('')
const inputRef = ref<InstanceType<typeof NInput> | null>(null)

const debouncedKeyword = ref('')
let debounceTimer: ReturnType<typeof setTimeout> | null = null

watch(keyword, (val) => {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    debouncedKeyword.value = val.trim()
  }, 300)
})

const searchEnabled = computed(() => debouncedKeyword.value.length > 0)

const { data: equipmentData, isLoading: equipLoading } = useQuery({
  queryKey: ['equipment', 'search', debouncedKeyword],
  queryFn: () => getEquipmentList({ keyword: debouncedKeyword.value, page: 1, size: 5 }).then(r => r.data.data),
  enabled: searchEnabled,
  staleTime: 30_000,
})

const { data: labData, isLoading: labLoading } = useQuery({
  queryKey: ['labs', 'search', debouncedKeyword],
  queryFn: () => getLabList({ keyword: debouncedKeyword.value, page: 1, size: 5 }).then(r => r.data.data),
  enabled: searchEnabled,
  staleTime: 30_000,
})

const isLoading = computed(() => searchEnabled.value && (equipLoading.value || labLoading.value))
const equipmentResults = computed(() => equipmentData.value?.records ?? [])
const labResults = computed(() => labData.value?.records ?? [])
const hasResults = computed(() => equipmentResults.value.length > 0 || labResults.value.length > 0)

function openModal() {
  showModal.value = true
  keyword.value = ''
  debouncedKeyword.value = ''
  nextTick(() => {
    inputRef.value?.focus()
  })
}

function closeModal() {
  showModal.value = false
}

function goToEquipment(id: number) {
  closeModal()
  router.push(`/equipment/${id}`)
}

function goToLab(id: number) {
  closeModal()
  router.push(`/labs/${id}`)
}

function handleKeydown(e: KeyboardEvent) {
  if ((e.metaKey || e.ctrlKey) && e.key === 'k') {
    e.preventDefault()
    openModal()
  }
}

onMounted(() => document.addEventListener('keydown', handleKeydown))
onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
  if (debounceTimer) clearTimeout(debounceTimer)
})
</script>

<template>
  <div class="w-48 lg:w-64 hidden sm:block">
    <NInput round placeholder="搜索设备 (Cmd+K)" readonly @click="openModal">
      <template #prefix>
        <NIcon class="text-gray-400"><SearchOutline /></NIcon>
      </template>
    </NInput>
  </div>

  <NModal v-model:show="showModal" :auto-focus="false" transform-origin="center" class="max-w-lg">
    <div class="bg-white/80 rounded-3xl shadow-2xl shadow-green-100/40 overflow-hidden border border-green-200">
      <div class="p-4 border-b border-green-100">
        <NInput
          ref="inputRef"
          v-model:value="keyword"
          placeholder="搜索设备或实验室..."
          size="large"
          clearable
          @keydown.esc="closeModal"
        >
          <template #prefix>
            <NIcon class="text-gray-400"><SearchOutline /></NIcon>
          </template>
        </NInput>
      </div>

      <div class="max-h-96 overflow-y-auto p-2">
        <NSpin v-if="isLoading" class="py-8 w-full flex justify-center" />

        <template v-else-if="searchEnabled">
          <template v-if="hasResults">
            <div v-if="equipmentResults.length" class="mb-2">
              <div class="px-3 py-1.5 text-xs font-semibold text-gray-400 uppercase">设备</div>
              <button
                v-for="e in equipmentResults"
                :key="'e-' + e.id"
                class="w-full text-left px-3 py-2.5 rounded-xl hover:bg-green-50 flex items-center gap-3 transition-colors"
                @click="goToEquipment(e.id)"
              >
                <NIcon size="18" class="text-green-500 flex-shrink-0"><HardwareChipOutline /></NIcon>
                <div class="min-w-0 flex-1">
                  <div class="font-medium text-gray-900 text-sm truncate">{{ e.name }}</div>
                  <div class="text-xs text-gray-400 truncate">{{ e.model }} · {{ e.labName }}</div>
                </div>
                <NTag :type="e.status === 'available' ? 'success' : 'default'" size="tiny" round :bordered="false">
                  {{ e.status === 'available' ? '可用' : e.status }}
                </NTag>
              </button>
            </div>

            <div v-if="labResults.length">
              <div class="px-3 py-1.5 text-xs font-semibold text-gray-400 uppercase">实验室</div>
              <button
                v-for="lab in labResults"
                :key="'l-' + lab.id"
                class="w-full text-left px-3 py-2.5 rounded-xl hover:bg-green-50 flex items-center gap-3 transition-colors"
                @click="goToLab(lab.id)"
              >
                <NIcon size="18" class="text-emerald-500 flex-shrink-0"><FlaskOutline /></NIcon>
                <div class="min-w-0 flex-1">
                  <div class="font-medium text-gray-900 text-sm truncate">{{ lab.name }}</div>
                  <div class="text-xs text-gray-400 truncate">{{ lab.building }} {{ lab.roomNumber }}</div>
                </div>
              </button>
            </div>
          </template>

          <NEmpty v-else description="无匹配结果" class="py-8" />
        </template>

        <div v-else class="py-8 text-center text-sm text-gray-400">
          输入关键词开始搜索
        </div>
      </div>

      <div class="px-4 py-2 border-t border-green-100 flex items-center gap-4 text-xs text-gray-400">
        <span><kbd class="px-1.5 py-0.5 bg-green-50 rounded text-[10px]">ESC</kbd> 关闭</span>
      </div>
    </div>
  </NModal>
</template>
