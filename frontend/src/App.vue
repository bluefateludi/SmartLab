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

const themeOverrides = computed<GlobalThemeOverrides>(() => ({
  common: {
    primaryColor: appStore.isDark ? '#88b4ff' : '#1749bf',
    primaryColorHover: appStore.isDark ? '#a5c8ff' : '#275bcd',
    primaryColorPressed: appStore.isDark ? '#6fa4ff' : '#103788',
    primaryColorSuppl: '#3676e4',
    borderRadius: '9px',
    fontFamily: 'var(--font-sans)',
    // Naive UI blends these colors in JavaScript before styles reach the DOM.
    bodyColor: appStore.isDark ? '#101929' : '#f3f6fb',
    cardColor: appStore.isDark ? '#19253b' : '#ffffff',
    borderColor: appStore.isDark ? '#334664' : '#d6dfed',
  },
  Button: { fontWeight: '600' },
}))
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
