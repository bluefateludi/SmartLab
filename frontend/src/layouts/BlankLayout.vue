<script setup lang="ts">
</script>

<template>
  <div class="blank-root">
    <!-- Inline SVG animated background -->
    <svg
      class="blank-bg"
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 1440 900"
      preserveAspectRatio="xMidYMid slice"
      aria-hidden="true"
    >
      <defs>
        <pattern id="nb-grid" width="60" height="60" patternUnits="userSpaceOnUse">
          <path d="M 60 0 L 0 0 0 60" fill="none" stroke="var(--nb-svg-stroke)" stroke-opacity="0.06" stroke-width="2" />
        </pattern>
        <pattern id="nb-dots" width="30" height="30" patternUnits="userSpaceOnUse">
          <circle cx="15" cy="15" r="1.8" fill="var(--nb-svg-fill)" opacity="0.08" />
        </pattern>
      </defs>

      <!-- Base -->
      <rect width="100%" height="100%" fill="var(--nb-background)" />
      <rect width="100%" height="100%" fill="url(#nb-grid)" />
      <rect width="100%" height="100%" fill="url(#nb-dots)" />

      <!-- Shape 1: Yellow — top-left -->
      <g>
        <animateTransform attributeName="transform" type="translate" values="0,0; 18,-25; 0,0" dur="18s" repeatCount="indefinite" />
        <rect x="30" y="30" width="180" height="180" fill="#ffbe0b" stroke="var(--nb-svg-stroke)" stroke-width="4" transform="rotate(-8 120 120)" opacity="0.7">
          <animate attributeName="opacity" values="0.7; 0.5; 0.7" dur="18s" repeatCount="indefinite" />
        </rect>
      </g>

      <!-- Shape 2: Cyan — top-right -->
      <g>
        <animateTransform attributeName="transform" type="translate" values="0,0; -15,22; 0,0" dur="22s" repeatCount="indefinite" />
        <rect x="1250" y="70" width="140" height="140" fill="#00b4d8" stroke="var(--nb-svg-stroke)" stroke-width="4" transform="rotate(5 1320 140)" opacity="0.65">
          <animate attributeName="opacity" values="0.65; 0.45; 0.65" dur="22s" repeatCount="indefinite" />
        </rect>
      </g>

      <!-- Shape 3: Purple — bottom-left -->
      <g>
        <animateTransform attributeName="transform" type="translate" values="0,0; 22,12; 0,0" dur="20s" repeatCount="indefinite" />
        <rect x="70" y="660" width="170" height="100" fill="#8338ec" stroke="var(--nb-svg-stroke)" stroke-width="4" transform="rotate(3 155 710)" opacity="0.6">
          <animate attributeName="opacity" values="0.6; 0.4; 0.6" dur="20s" repeatCount="indefinite" />
        </rect>
      </g>

      <!-- Shape 4: Green — bottom-right -->
      <g>
        <animateTransform attributeName="transform" type="translate" values="0,0; -20,-18; 0,0" dur="25s" repeatCount="indefinite" />
        <rect x="1190" y="640" width="150" height="150" fill="#06d6a0" stroke="var(--nb-svg-stroke)" stroke-width="4" transform="rotate(-4 1265 715)" opacity="0.6">
          <animate attributeName="opacity" values="0.6; 0.4; 0.6" dur="25s" repeatCount="indefinite" />
        </rect>
      </g>

      <!-- Shape 5: Pink — center -->
      <g>
        <animateTransform attributeName="transform" type="translate" values="0,0; 12,-14; -10,16; 0,0" dur="16s" repeatCount="indefinite" />
        <rect x="670" y="370" width="90" height="90" fill="#ff006e" stroke="var(--nb-svg-stroke)" stroke-width="4" transform="rotate(12 715 415)" opacity="0.45">
          <animate attributeName="opacity" values="0.45; 0.25; 0.45" dur="16s" repeatCount="indefinite" />
        </rect>
      </g>

      <!-- Shape 6: Small yellow — mid-left -->
      <g>
        <animateTransform attributeName="transform" type="translate" values="0,0; 8,15; 0,0" dur="14s" repeatCount="indefinite" />
        <rect x="120" y="420" width="55" height="55" fill="#ffbe0b" stroke="var(--nb-svg-stroke)" stroke-width="3" transform="rotate(-15 148 448)" opacity="0.4" />
      </g>

      <!-- Shape 7: Small cyan — top center -->
      <g>
        <animateTransform attributeName="transform" type="translate" values="0,0; -10,-12; 0,0" dur="17s" repeatCount="indefinite" />
        <rect x="800" y="50" width="70" height="45" fill="#00b4d8" stroke="var(--nb-svg-stroke)" stroke-width="3" transform="rotate(8 835 72)" opacity="0.35" />
      </g>

      <!-- Network connection lines -->
      <g stroke="var(--nb-svg-stroke)" stroke-width="3" fill="none">
        <line x1="200" y1="340" x2="400" y2="270" opacity="0.12">
          <animate attributeName="opacity" values="0.12; 0.22; 0.12" dur="6s" repeatCount="indefinite" />
        </line>
        <line x1="400" y1="270" x2="560" y2="390" opacity="0.12">
          <animate attributeName="opacity" values="0.12; 0.22; 0.12" dur="7s" repeatCount="indefinite" />
        </line>
        <line x1="880" y1="500" x2="1100" y2="410" opacity="0.12">
          <animate attributeName="opacity" values="0.12; 0.22; 0.12" dur="8s" repeatCount="indefinite" />
        </line>
        <line x1="1100" y1="410" x2="1260" y2="510" opacity="0.12">
          <animate attributeName="opacity" values="0.12; 0.22; 0.12" dur="6.5s" repeatCount="indefinite" />
        </line>
      </g>

      <!-- Pulse nodes -->
      <g>
        <circle cx="200" cy="340" r="9" fill="#00b4d8" stroke="var(--nb-svg-stroke)" stroke-width="3" opacity="0.5" />
        <circle cx="200" cy="340" r="9" fill="none" stroke="#00b4d8" stroke-width="2.5">
          <animate attributeName="r" values="9; 26" dur="3s" repeatCount="indefinite" />
          <animate attributeName="opacity" values="0.5; 0" dur="3s" repeatCount="indefinite" />
        </circle>

        <circle cx="400" cy="270" r="7" fill="#ffbe0b" stroke="var(--nb-svg-stroke)" stroke-width="3" opacity="0.5">
          <animate attributeName="opacity" values="0.5; 0.7; 0.5" dur="5s" repeatCount="indefinite" />
        </circle>

        <circle cx="560" cy="390" r="8" fill="#ff006e" stroke="var(--nb-svg-stroke)" stroke-width="3" opacity="0.5" />
        <circle cx="560" cy="390" r="8" fill="none" stroke="#ff006e" stroke-width="2.5">
          <animate attributeName="r" values="8; 24" dur="4s" repeatCount="indefinite" />
          <animate attributeName="opacity" values="0.45; 0" dur="4s" repeatCount="indefinite" />
        </circle>

        <circle cx="1100" cy="410" r="8" fill="#06d6a0" stroke="var(--nb-svg-stroke)" stroke-width="3" opacity="0.5" />
        <circle cx="1100" cy="410" r="8" fill="none" stroke="#06d6a0" stroke-width="2.5">
          <animate attributeName="r" values="8; 26" dur="3.5s" repeatCount="indefinite" />
          <animate attributeName="opacity" values="0.5; 0" dur="3.5s" repeatCount="indefinite" />
        </circle>

        <circle cx="1260" cy="510" r="7" fill="#8338ec" stroke="var(--nb-svg-stroke)" stroke-width="3" opacity="0.5">
          <animate attributeName="opacity" values="0.5; 0.7; 0.5" dur="5.5s" repeatCount="indefinite" />
        </circle>

        <circle cx="880" cy="500" r="6" fill="#ffbe0b" stroke="var(--nb-svg-stroke)" stroke-width="2.5" opacity="0.4">
          <animate attributeName="opacity" values="0.4; 0.6; 0.4" dur="6s" repeatCount="indefinite" />
        </circle>
      </g>

      <!-- Beaker icon -->
      <g transform="translate(1050, 150)" opacity="0.2">
        <animateTransform attributeName="transform" type="translate" values="1050,150; 1060,132; 1050,150" dur="10s" repeatCount="indefinite" additive="replace" />
        <polygon points="0,-20 18,18 -18,18" fill="none" stroke="var(--nb-svg-stroke)" stroke-width="3" />
        <line x1="0" y1="-20" x2="0" y2="-32" stroke="var(--nb-svg-stroke)" stroke-width="3" />
        <line x1="-8" y1="-32" x2="8" y2="-32" stroke="var(--nb-svg-stroke)" stroke-width="3" />
      </g>

      <!-- Gear icon -->
      <g transform="translate(350, 640)" opacity="0.18">
        <polygon points="14,0 10,10 0,14 -10,10 -14,0 -10,-10 0,-14 10,-10" fill="none" stroke="var(--nb-svg-stroke)" stroke-width="3">
          <animateTransform attributeName="transform" type="rotate" from="0" to="360" dur="20s" repeatCount="indefinite" />
        </polygon>
        <circle cx="0" cy="0" r="4" fill="none" stroke="var(--nb-svg-stroke)" stroke-width="2" />
      </g>

      <!-- Calendar icon -->
      <g transform="translate(1300, 370)" opacity="0.18">
        <animateTransform attributeName="transform" type="translate" values="1300,370; 1288,388; 1300,370" dur="14s" repeatCount="indefinite" additive="replace" />
        <rect x="-18" y="-15" width="36" height="30" fill="none" stroke="var(--nb-svg-stroke)" stroke-width="3" />
        <line x1="-18" y1="-4" x2="18" y2="-4" stroke="var(--nb-svg-stroke)" stroke-width="2.5" />
        <line x1="-6" y1="-15" x2="-6" y2="-22" stroke="var(--nb-svg-stroke)" stroke-width="3" />
        <line x1="6" y1="-15" x2="6" y2="-22" stroke="var(--nb-svg-stroke)" stroke-width="3" />
        <circle cx="-6" cy="6" r="2" fill="var(--nb-svg-fill)" />
        <circle cx="6" cy="6" r="2" fill="var(--nb-svg-fill)" />
        <circle cx="0" cy="14" r="2" fill="var(--nb-svg-fill)" />
      </g>

      <!-- Pulse / heartbeat lines -->
      <g transform="translate(80, 530)" opacity="0.15">
        <polyline points="0,0 25,0 35,-30 48,20 58,-12 68,0 140,0" fill="none" stroke="#ff006e" stroke-width="3" stroke-linecap="round">
          <animate attributeName="stroke-dasharray" values="0,220; 220,0" dur="4s" repeatCount="indefinite" />
        </polyline>
      </g>
      <g transform="translate(940, 760)" opacity="0.15">
        <polyline points="0,0 30,0 40,-24 52,16 62,-10 72,0 150,0" fill="none" stroke="#00b4d8" stroke-width="3" stroke-linecap="round">
          <animate attributeName="stroke-dasharray" values="0,240; 240,0" dur="5s" repeatCount="indefinite" />
        </polyline>
      </g>

      <!-- Scattered geometric accents -->
      <g opacity="0.1">
        <rect x="620" y="95" width="20" height="20" fill="var(--nb-svg-fill)" transform="rotate(15 630 105)">
          <animateTransform attributeName="transform" type="translate" values="0,0; 6,-10; 0,0" dur="9s" repeatCount="indefinite" />
        </rect>
        <rect x="475" y="740" width="16" height="16" fill="var(--nb-svg-fill)" transform="rotate(-10 483 748)">
          <animateTransform attributeName="transform" type="translate" values="0,0; -8,12; 0,0" dur="11s" repeatCount="indefinite" />
        </rect>
        <rect x="1095" y="195" width="14" height="14" fill="var(--nb-svg-fill)" transform="rotate(25 1102 202)">
          <animateTransform attributeName="transform" type="translate" values="0,0; 10,6; 0,0" dur="8s" repeatCount="indefinite" />
        </rect>
        <rect x="745" y="810" width="18" height="18" fill="var(--nb-svg-fill)" transform="rotate(-20 754 819)">
          <animateTransform attributeName="transform" type="translate" values="0,0; -5,-14; 0,0" dur="13s" repeatCount="indefinite" />
        </rect>
      </g>
    </svg>

    <div class="blank-content">
      <RouterView v-slot="{ Component: viewComponent }">
        <transition name="zoom-fade" mode="out-in">
          <component :is="viewComponent" />
        </transition>
      </RouterView>
    </div>
  </div>
</template>

<style scoped>
.blank-root {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background-color: var(--nb-background);
}

.blank-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.blank-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 1rem;
  background: transparent !important;
  overflow: hidden;
}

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
