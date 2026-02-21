<script setup lang="ts">
import { NLayout, NLayoutContent } from 'naive-ui'
</script>

<template>
  <NLayout class="min-h-screen relative overflow-hidden bg-gradient-to-br from-[#F8FAFC] to-[#EEF2F6]">
    <div class="absolute top-[-15%] left-[-10%] w-[40rem] h-[40rem] bg-indigo-500/10 rounded-full blur-3xl pointer-events-none" />
    <div class="absolute bottom-[-15%] right-[-5%] w-[45rem] h-[45rem] bg-emerald-500/10 rounded-full blur-3xl pointer-events-none" />

    <NLayoutContent class="bg-transparent flex items-center justify-center min-h-screen p-4 z-10 relative">
      <RouterView v-slot="{ Component: viewComponent }">
        <transition name="zoom-fade" mode="out-in">
          <component :is="viewComponent" />
        </transition>
      </RouterView>
    </NLayoutContent>
  </NLayout>
</template>

<style scoped>
.zoom-fade-enter-active,
.zoom-fade-leave-active {
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}
.zoom-fade-enter-from {
  opacity: 0;
  transform: scale(0.96) translateY(10px);
}
.zoom-fade-leave-to {
  opacity: 0;
  transform: scale(1.02) translateY(-10px);
}
</style>
