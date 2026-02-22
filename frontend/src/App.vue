<script setup lang="ts">
import { computed } from 'vue'
import {
  NConfigProvider,
  NMessageProvider,
  NDialogProvider,
  NNotificationProvider,
  NGlobalStyle,
  darkTheme,
  type GlobalThemeOverrides,
} from 'naive-ui'
import { RouterView } from 'vue-router'
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()

const themeOverrides: GlobalThemeOverrides = {
  common: {
    primaryColor: '#22C55E',
    primaryColorHover: '#16A34A',
    primaryColorPressed: '#15803D',
    primaryColorSuppl: '#4ADE80',
    borderRadius: '16px',
    fontFamily: "'Inter', 'Plus Jakarta Sans', system-ui, -apple-system, sans-serif",
  },
  Button: {
    textColorPrimary: '#FFFFFF',
    borderRadiusMedium: '16px',
    borderRadiusLarge: '16px',
    borderRadiusSmall: '12px',
  },
  Card: {
    borderRadius: '24px',
    borderColor: '#BBF7D0',
  },
  Input: {
    borderRadius: '16px',
    borderColor: '#BBF7D0',
    borderHover: '#4ADE80',
    borderFocus: '#22C55E',
  },
  Tag: {
    borderRadius: '16px',
  },
  DataTable: {
    borderRadius: '16px',
  },
  Dialog: {
    borderRadius: '24px',
  },
  Drawer: {
    borderRadius: '24px',
  },
  Select: {
    peers: {
      InternalSelection: {
        borderRadius: '16px',
      },
    },
  },
}

const theme = computed(() => (appStore.isDark ? darkTheme : null))
</script>

<template>
  <NConfigProvider :theme="theme" :theme-overrides="themeOverrides">
    <NGlobalStyle />
    <NMessageProvider>
      <NDialogProvider>
        <NNotificationProvider>
          <RouterView />
        </NNotificationProvider>
      </NDialogProvider>
    </NMessageProvider>
  </NConfigProvider>
</template>
