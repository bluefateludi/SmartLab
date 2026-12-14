<script setup lang="ts">
defineProps<{ compact?: boolean }>()
const title = import.meta.env.VITE_APP_TITLE
</script>

<template>
  <span class="inline-flex items-center gap-2.5 whitespace-nowrap font-sans">
    <img :src="'/smartlab.svg'" width="36" height="36" :alt="compact ? title : ''" />
    <strong v-if="!compact" class="text-base tracking-tight">{{ title }}</strong>
  </span>
</template>
