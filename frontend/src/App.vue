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
    primaryColor: '#ff006e',
    primaryColorHover: '#d90062',
    primaryColorPressed: '#b30050',
    primaryColorSuppl: '#ff3d8f',
    borderRadius: '0px',
    fontFamily: "'IBM Plex Mono', 'Courier New', monospace",
    borderColor: '#000000',
  },
  Button: {
    textColorPrimary: '#FFFFFF',
    borderRadiusMedium: '0px',
    borderRadiusLarge: '0px',
    borderRadiusSmall: '0px',
    border: '4px solid #000000',
    borderHover: '4px solid #000000',
    borderFocus: '4px solid #000000',
    borderPressed: '4px solid #000000',
    fontWeight: '900',
  },
  Card: {
    borderRadius: '0px',
    borderColor: '#000000',
  },
  Input: {
    borderRadius: '0px',
    borderColor: '#000000',
    borderHover: '#000000',
    borderFocus: '#000000',
    fontSizeMedium: '14px',
  },
  Tag: {
    borderRadius: '0px',
  },
  DataTable: {
    borderRadius: '0px',
    borderColor: '#000000',
  },
  Dialog: {
    borderRadius: '0px',
  },
  Drawer: {
    borderRadius: '0px',
  },
  Select: {
    peers: {
      InternalSelection: {
        borderRadius: '0px',
      },
    },
  },
  Menu: {
    borderRadius: '0px',
  },
  Pagination: {
    itemBorderRadius: '0px',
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
