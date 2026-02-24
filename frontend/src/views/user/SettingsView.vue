<script setup lang="ts">
import { ref } from 'vue'
import { NSwitch } from 'naive-ui'
import { useAppStore } from '@/stores/app'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

const appStore = useAppStore()

useScrollAnimation()

// Local notification settings (no backend yet)
const emailNotification = ref(true)
const systemNotification = ref(true)
</script>

<template>
  <div class="p-4 md:p-6 space-y-6">
    <h1 class="text-4xl font-black uppercase tracking-tight text-black">偏好设置</h1>

    <!-- Theme Settings -->
    <div class="scroll-reveal bg-white border-4 border-black rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <div class="bg-[#8338ec] border-b-4 border-black px-6 py-3">
        <h3 class="font-black text-white uppercase tracking-wide">主题设置</h3>
      </div>
      <div class="p-6">
        <div class="flex items-center justify-between py-3">
          <div>
            <div class="font-black text-black">深色模式</div>
            <div class="text-sm font-mono text-black/60">切换应用的深色/浅色主题</div>
          </div>
          <NSwitch :value="appStore.isDark" @update:value="appStore.toggleDark()" />
        </div>
      </div>
    </div>

    <!-- Notification Settings -->
    <div class="scroll-reveal bg-white border-4 border-black rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <div class="bg-[#00b4d8] border-b-4 border-black px-6 py-3">
        <h3 class="font-black text-white uppercase tracking-wide">通知设置</h3>
      </div>
      <div class="p-6">
        <div class="flex items-center justify-between py-3 border-b-2 border-black">
          <div>
            <div class="font-black text-black">邮件通知</div>
            <div class="text-sm font-mono text-black/60">接收预约审核结果等邮件通知</div>
          </div>
          <NSwitch v-model:value="emailNotification" />
        </div>
        <div class="flex items-center justify-between py-3">
          <div>
            <div class="font-black text-black">系统通知</div>
            <div class="text-sm font-mono text-black/60">接收站内系统消息通知</div>
          </div>
          <NSwitch v-model:value="systemNotification" />
        </div>
      </div>
    </div>

    <!-- Display Settings -->
    <div class="scroll-reveal bg-white border-4 border-black rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <div class="bg-[#ff006e] border-b-4 border-black px-6 py-3">
        <h3 class="font-black text-white uppercase tracking-wide">显示设置</h3>
      </div>
      <div class="p-6">
        <div class="flex items-center justify-between py-3">
          <div>
            <div class="font-black text-black">侧边栏默认折叠</div>
            <div class="text-sm font-mono text-black/60">启用后侧边栏将默认处于折叠状态</div>
          </div>
          <NSwitch v-model:value="appStore.sidebarCollapsed" />
        </div>
      </div>
    </div>
  </div>
</template>
