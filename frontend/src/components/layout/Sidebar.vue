<script setup lang="ts">
import { NLayoutSider, NMenu } from 'naive-ui'
import type { MenuOption } from 'naive-ui'
import { useRouter } from 'vue-router'

defineProps<{
  collapsed: boolean
  menuOptions: MenuOption[]
}>()

const emit = defineEmits<{
  'update:collapsed': [value: boolean]
}>()

const router = useRouter()

function handleMenuUpdate(key: string) {
  router.push(key)
}
</script>

<template>
  <NLayoutSider
    bordered
    collapse-mode="width"
    :collapsed-width="64"
    :width="260"
    :collapsed="collapsed"
    show-trigger="bar"
    @collapse="emit('update:collapsed', true)"
    @expand="emit('update:collapsed', false)"
    class="z-20 bg-white transition-all duration-300"
  >
    <div class="h-16 flex items-center justify-center overflow-hidden border-b border-gray-50">
      <div
        class="font-bold text-xl text-[#4F46E5] flex items-center gap-2 transition-all"
        :class="collapsed ? 'opacity-0 scale-95 w-0' : 'opacity-100 scale-100 w-auto'"
      >
        <div class="h-8 w-8 rounded-lg bg-gradient-to-tr from-[#4F46E5] to-[#818CF8] shadow-md shadow-indigo-200 shrink-0" />
        <span class="whitespace-nowrap">LabAdmin</span>
      </div>
      <div
        v-if="collapsed"
        class="h-8 w-8 rounded-lg bg-gradient-to-tr from-[#4F46E5] to-[#818CF8] shadow-md shadow-indigo-200"
      />
    </div>
    <NMenu
      :collapsed="collapsed"
      :collapsed-width="64"
      :collapsed-icon-size="22"
      :options="menuOptions"
      :indent="24"
      :default-value="$route.path"
      @update:value="handleMenuUpdate"
    />
  </NLayoutSider>
</template>
