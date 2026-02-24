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
    class="z-20 bg-surface border-r-4 border-nb transition-all duration-300 font-mono"
  >
    <div class="h-16 flex items-center justify-center overflow-hidden border-b-4 border-nb bg-[#ffbe0b]">
      <div
        class="font-black text-xl text-black uppercase flex items-center gap-2 transition-all"
        :class="collapsed ? 'opacity-0 scale-95 w-0' : 'opacity-100 scale-100 w-auto'"
      >
        <div class="h-8 w-8 rounded-none bg-[#ff006e] border-2 border-nb nb-shadow-2 shrink-0" />
        <span class="whitespace-nowrap">LabAdmin</span>
      </div>
      <div
        v-if="collapsed"
        class="h-8 w-8 rounded-none bg-[#ff006e] border-2 border-nb nb-shadow-2"
      />
    </div>
    <NMenu
      :collapsed="collapsed"
      :collapsed-width="64"
      :collapsed-icon-size="22"
      :options="menuOptions"
      :indent="24"
      :value="$route.path"
      @update:value="handleMenuUpdate"
    />
  </NLayoutSider>
</template>
