<script setup lang="ts">
import { NButton, NIcon } from 'naive-ui'
import { TimeOutline } from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'
</script>

<template>
  <div class="w-full max-w-md">
    <div class="bg-surface border-4 border-nb rounded-none nb-shadow-8 overflow-hidden">
      <div class="h-3 bg-[#ffbe0b] border-b-4 border-nb" />
      <div class="p-8 md:p-10 flex flex-col items-center text-center">
        <div class="inline-flex h-20 w-20 items-center justify-center rounded-none bg-[#ffbe0b] border-4 border-nb nb-shadow-3 mb-6">
          <NIcon size="40" color="#000"><TimeOutline /></NIcon>
        </div>

        <h1 class="text-3xl md:text-4xl font-black text-nb tracking-tight mb-4">
          <span class="bg-[#ffbe0b] px-2 py-1 border-4 border-nb inline-block rotate-[-1deg] nb-shadow-3">
            审核中
          </span>
        </h1>

        <p class="text-sm font-mono text-nb leading-relaxed mb-8 max-w-xs">
          您的注册申请已提交，请等待管理员审核通过后即可登录使用系统。
        </p>

        <RouterLink to="/login" class="w-full">
          <NButton type="primary" block>
            返回登录
          </NButton>
        </RouterLink>
      </div>
    </div>
  </div>
</template>
