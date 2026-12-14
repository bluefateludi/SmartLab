<script setup lang="ts">
import BrandMark from '@/components/common/BrandMark.vue'
</script>

<template>
  <main class="auth-shell">
    <div class="auth-panel">
      <div class="blueprint">
        <BrandMark class="relative z-10" />
        <div class="intro">
          <h2>实验室设备预约</h2>
          <p>查找仪器、预约时段，跟进审核进度。</p>
        </div>
        <img class="scope" :src="'/microscope.svg'" alt="" />
        <div class="figure"><span>FIG. 01</span> 光学显微镜</div>
      </div>
      <div class="form-pane">
        <RouterView />
      </div>
    </div>
  </main>
</template>

<style scoped>
.auth-shell {
  display: grid;
  place-items: center;
  min-height: 100dvh;
  padding: clamp(16px, 4vw, 60px);
  background: radial-gradient(var(--nb-border) 1px, transparent 1px) 0 0 / 22px 22px var(--nb-background);
}
.auth-panel {
  width: min(100%, 1030px);
  display: grid;
  grid-template-columns: 46% 54%;
  background: var(--nb-surface);
  box-shadow: 0 24px 70px #102e631a, 0 2px 6px #102e630a;
  border-radius: 24px;
  overflow: hidden;
}
.blueprint {
  display: flex;
  flex-direction: column;
  padding: 36px 40px 28px;
  color: white;
  background-color: #103788;
  background-image: linear-gradient(#a6caff13 1px, transparent 1px),
    linear-gradient(90deg, #a6caff13 1px, transparent 1px), linear-gradient(145deg, #102f75, #1653cd);
  background-size: 30px 30px, 30px 30px, cover;
}
.blueprint :deep(strong) { font-size: 20px; }
.blueprint :deep(img:first-child) { outline: 1px solid #ffffff55; border-radius: 10px; }
.intro { margin-top: 46px; }
.intro h2 { font-size: clamp(25px, 2.5vw, 34px); font-weight: 700; letter-spacing: .04em; }
.intro p { margin-top: 8px; color: #d0e3ff; font-size: 15px; }
.scope { margin: auto; width: 100%; max-height: 380px; object-fit: contain; }
.figure { display: flex; align-items: center; gap: 12px; font-size: 12px; color: #d0e3ff; }
.figure::after { content: ''; flex: 1; border-top: 1px solid #ffffff45; }
.figure span { color: #ffda78; font: 600 12px Consolas, monospace; letter-spacing: .1em; }
.form-pane { display: grid; align-items: center; padding: 42px clamp(30px, 4vw, 60px); min-width: 0; }
.form-pane :deep(h1) { font-size: 28px; font-weight: 700; color: var(--nb-text); }
.form-pane :deep(.auth-link) { color: var(--brand-link); font-weight: 600; margin-left: .4em; }
.form-pane :deep(.auth-link:hover) { text-decoration: underline; }
.form-pane :deep(.n-button) { height: 46px; font-weight: 600; font-size: 16px; }
.form-pane :deep(.n-form-item-label) { font-weight: 600; }
@media (max-width: 850px) {
  .auth-panel { max-width: 540px; grid-template-columns: 100%; border-radius: 16px; }
  .blueprint { padding: 24px; }
  .intro, .scope, .figure { display: none; }
  .form-pane { padding: 30px 24px; }
}
</style>
