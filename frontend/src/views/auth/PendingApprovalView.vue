<script setup lang="ts">
import { NButton, NIcon } from 'naive-ui'
import { TimeOutline } from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'
</script>

<template>
  <section class="text-center">
    <NIcon size="42" color="var(--brand-link)"><TimeOutline /></NIcon>
    <h1 class="mt-3">审核中</h1>
    <p class="text-nb-secondary my-6">注册申请已提交，请等待管理员审核。通过后即可登录。</p>
    <RouterLink to="/login">
      <NButton type="primary" block>返回登录</NButton>
    </RouterLink>
  </section>
</template>
