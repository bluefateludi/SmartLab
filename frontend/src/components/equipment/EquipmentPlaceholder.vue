<script setup lang="ts">
import { computed, type Component } from 'vue'
import { ApertureOutline, PulseOutline, FlaskOutline, CogOutline, HardwareChipOutline, CubeOutline } from '@vicons/ionicons5'

const props = defineProps<{ category: string }>()
const icons: Record<string, Component> = {
  optical: ApertureOutline, 光学仪器: ApertureOutline,
  electronic: PulseOutline, 电子设备: PulseOutline,
  chemical: FlaskOutline, 化学仪器: FlaskOutline,
  mechanical: CogOutline, 机械设备: CogOutline,
  computing: HardwareChipOutline, 计算设备: HardwareChipOutline,
}
const icon = computed(() => icons[props.category] ?? CubeOutline)
</script>

<template>
  <div class="instrument-grid" aria-hidden="true">
    <component :is="icon" class="h-16 w-16" />
  </div>
</template>

<style scoped>
.instrument-grid {
  display: grid;
  place-items: center;
  height: 100%;
  background-color: #143d8b;
  background-image: linear-gradient(#ffffff12 1px, transparent 1px), linear-gradient(90deg, #ffffff12 1px, transparent 1px);
  background-size: 22px 22px;
  color: #dceaff;
}
</style>
