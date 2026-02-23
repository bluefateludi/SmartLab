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
    <div
      class="border-4 border-black rounded-none bg-white px-4 py-2 flex items-center gap-2 cursor-pointer font-mono text-sm hover:shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:translate-x-[-2px] hover:translate-y-[-2px] transition-all"
      @click="openModal"
    >
      <NIcon class="text-black"><SearchOutline /></NIcon>
      <span class="text-black/50">搜索设备 (Cmd+K)</span>
    </div>
  </div>

  <NModal v-model:show="showModal" :auto-focus="false" transform-origin="center" class="max-w-lg">
    <div class="bg-white border-4 border-black rounded-none shadow-[8px_8px_0px_0px_rgba(0,0,0,1)] overflow-hidden">
      <div class="p-4 border-b-4 border-black bg-[#ffbe0b]">
        <div class="border-4 border-black rounded-none bg-white">
          <NInput
            ref="inputRef"
            v-model:value="keyword"
            placeholder="搜索设备或实验室..."
            size="large"
            clearable
            class="!rounded-none font-mono"
            :bordered="false"
            @keydown.esc="closeModal"
          >
            <template #prefix>
              <NIcon class="text-black"><SearchOutline /></NIcon>
            </template>
          </NInput>
        </div>
      </div>

      <div class="max-h-96 overflow-y-auto p-3">
        <NSpin v-if="isLoading" class="py-8 w-full flex justify-center" />

        <template v-else-if="searchEnabled">
          <template v-if="hasResults">
            <div v-if="equipmentResults.length" class="mb-3">
              <div class="px-3 py-1.5 text-xs font-black uppercase tracking-widest text-black border-b-2 border-black mb-2">设备</div>
              <button
                v-for="e in equipmentResults"
                :key="'e-' + e.id"
                class="w-full text-left px-3 py-2.5 rounded-none border-2 border-transparent hover:border-black hover:bg-[#06d6a0]/20 flex items-center gap-3 transition-all font-mono"
                @click="goToEquipment(e.id)"
              >
                <NIcon size="18" class="text-[#8338ec] flex-shrink-0"><HardwareChipOutline /></NIcon>
                <div class="min-w-0 flex-1">
                  <div class="font-black text-black text-sm truncate">{{ e.name }}</div>
                  <div class="text-xs text-black/60 truncate font-mono">{{ e.model }} / {{ e.labName }}</div>
                </div>
                <span
                  class="px-2 py-0.5 rounded-none border-2 border-black text-xs font-black uppercase"
                  :class="e.status === 'available' ? 'bg-[#06d6a0]' : 'bg-gray-200'"
                >
                  {{ e.status === 'available' ? '可用' : e.status }}
                </span>
              </button>
            </div>

            <div v-if="labResults.length">
              <div class="px-3 py-1.5 text-xs font-black uppercase tracking-widest text-black border-b-2 border-black mb-2">实验室</div>
              <button
                v-for="lab in labResults"
                :key="'l-' + lab.id"
                class="w-full text-left px-3 py-2.5 rounded-none border-2 border-transparent hover:border-black hover:bg-[#00b4d8]/20 flex items-center gap-3 transition-all font-mono"
                @click="goToLab(lab.id)"
              >
                <NIcon size="18" class="text-[#00b4d8] flex-shrink-0"><FlaskOutline /></NIcon>
                <div class="min-w-0 flex-1">
                  <div class="font-black text-black text-sm truncate">{{ lab.name }}</div>
                  <div class="text-xs text-black/60 truncate font-mono">{{ lab.building }} {{ lab.roomNumber }}</div>
                </div>
              </button>
            </div>
          </template>

          <NEmpty v-else description="无匹配结果" class="py-8" />
        </template>

        <div v-else class="py-8 text-center text-sm text-black/50 font-mono">
          输入关键词开始搜索
        </div>
      </div>

      <div class="px-4 py-2 border-t-4 border-black bg-[#f0f0f0] flex items-center gap-4 text-xs text-black font-mono">
        <span><kbd class="px-1.5 py-0.5 bg-white border-2 border-black rounded-none text-[10px] font-black">ESC</kbd> 关闭</span>
      </div>
    </div>
  </NModal>
</template>
