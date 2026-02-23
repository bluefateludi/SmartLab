<script setup lang="ts">
import { computed } from 'vue'
import { NButton } from 'naive-ui'
import { usePermission } from '@/composables/usePermission'

const props = defineProps<{ permission: string | string[] }>()
const { hasAnyPermission } = usePermission()
const visible = computed(() => {
  const perms = Array.isArray(props.permission) ? props.permission : [props.permission]
  return hasAnyPermission(perms)
})
</script>

<template>
  <NButton
    v-if="visible"
    v-bind="$attrs"
    class="!rounded-none !border-4 !border-black !font-black !uppercase !shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none hover:!translate-x-[3px] hover:!translate-y-[3px] !transition-all"
  >
    <slot />
  </NButton>
</template>
