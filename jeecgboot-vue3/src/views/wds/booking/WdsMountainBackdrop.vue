<template>
  <!-- 动态云雾缭绕的武当山背景：纯内联 SVG + CSS，不依赖外链图片，不拦截任何点击 -->
  <div class="wds-backdrop" aria-hidden="true">
    <div class="wds-backdrop-sky"></div>
    <div class="wds-backdrop-sun"></div>

    <!-- 多层半透明流云 -->
    <div class="wds-cloud-layer">
      <span class="wds-cloud wds-cloud-1"></span>
      <span class="wds-cloud wds-cloud-2"></span>
      <span class="wds-cloud wds-cloud-3"></span>
      <span class="wds-cloud wds-cloud-4"></span>
    </div>

    <!-- 飞鸟剪影 -->
    <svg class="wds-backdrop-birds" viewBox="0 0 120 50" aria-hidden="true">
      <path d="M6 18 q6 -7 12 0 q6 -7 12 0" />
      <path d="M48 10 q5 -6 10 0 q5 -6 10 0" />
      <path d="M84 26 q4 -5 8 0 q4 -5 8 0" />
    </svg>

    <!-- 远 / 中 / 近三层青绿黛蓝远山剪影 -->
    <svg
      class="wds-backdrop-mountains"
      viewBox="0 0 1440 460"
      preserveAspectRatio="xMidYMax slice"
      aria-hidden="true"
    >
      <defs>
        <linearGradient id="wdsMtnFar" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="#9ec4bd" />
          <stop offset="1" stop-color="#c9ded6" />
        </linearGradient>
        <linearGradient id="wdsMtnMid" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="#5f8f8b" />
          <stop offset="1" stop-color="#9cbcb4" />
        </linearGradient>
        <linearGradient id="wdsMtnNear" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="#2f5d60" />
          <stop offset="1" stop-color="#527f7b" />
        </linearGradient>
      </defs>
      <!-- 远山 -->
      <path
        fill="url(#wdsMtnFar)"
        d="M0,318 C90,270 150,286 230,236 C300,192 352,228 420,190 C500,146 560,200 640,176 C730,148 790,214 880,188 C970,162 1030,220 1120,196 C1210,172 1290,224 1370,204 C1400,196 1424,200 1440,196 L1440,460 L0,460 Z"
      />
      <!-- 中景 -->
      <path
        fill="url(#wdsMtnMid)"
        d="M0,360 C80,332 140,348 220,300 C290,258 340,300 410,268 C470,240 520,286 590,254 C650,226 700,264 760,238 C820,212 870,250 930,232 C1000,212 1060,268 1140,300 C1220,332 1320,300 1440,340 L1440,460 L0,460 Z"
      />
      <!-- 近山 -->
      <path
        fill="url(#wdsMtnNear)"
        d="M0,420 C110,392 190,400 300,372 C400,346 470,392 580,368 C690,344 760,392 880,376 C990,360 1080,398 1200,382 C1300,368 1370,388 1440,376 L1440,460 L0,460 Z"
      />
    </svg>

    <!-- 山间流动云雾带 -->
    <div class="wds-mist wds-mist-1"></div>
    <div class="wds-mist wds-mist-2"></div>
    <div class="wds-mist wds-mist-3"></div>

    <!-- 淡金微光粒子 -->
    <div class="wds-backdrop-particles">
      <i v-for="n in 7" :key="n" :style="particleStyle(n)"></i>
    </div>
  </div>
</template>

<script setup lang="ts">
  defineOptions({ name: 'WdsMountainBackdrop' });

  function particleStyle(n: number) {
    return {
      left: `${8 + n * 12.5}%`,
      top: `${16 + (n % 3) * 17}%`,
      animationDelay: `${n * 1.1}s`,
      animationDuration: `${8 + n}s`,
    };
  }
</script>

<style scoped>
  .wds-backdrop {
    position: fixed;
    inset: 0;
    z-index: 0;
    overflow: hidden;
    pointer-events: none;
    background: #e9f1ec;
  }

  .wds-backdrop-sky {
    position: absolute;
    inset: 0;
    background: linear-gradient(180deg, #cde4e4 0%, #e3efe9 36%, #f4efe2 68%, #ede4d2 100%);
  }

  .wds-backdrop-sun {
    position: absolute;
    top: 6%;
    right: 10%;
    width: 240px;
    height: 240px;
    background: radial-gradient(
      circle,
      rgba(255, 226, 162, 0.78) 0%,
      rgba(255, 226, 162, 0.28) 38%,
      rgba(255, 226, 162, 0) 70%
    );
    border-radius: 50%;
    filter: blur(2px);
    animation: wds-sun-breathe 12s ease-in-out infinite alternate;
  }

  /* ------- 流云 ------- */
  .wds-cloud-layer {
    position: absolute;
    inset: 0;
  }

  .wds-cloud {
    position: absolute;
    height: 170px;
    border-radius: 50%;
    opacity: 0.8;
    filter: blur(14px);
    background:
      radial-gradient(ellipse at 28% 55%, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.55) 38%, rgba(255, 255, 255, 0) 70%),
      radial-gradient(ellipse at 66% 48%, rgba(255, 255, 255, 0.85) 0%, rgba(255, 255, 255, 0.35) 36%, rgba(255, 255, 255, 0) 68%);
    will-change: transform;
  }

  .wds-cloud-1 {
    top: 8%;
    left: -12%;
    width: 620px;
    animation: wds-cloud-a 46s ease-in-out infinite alternate;
  }

  .wds-cloud-2 {
    top: 26%;
    left: 32%;
    width: 760px;
    opacity: 0.7;
    animation: wds-cloud-b 62s ease-in-out infinite alternate;
  }

  .wds-cloud-3 {
    top: 42%;
    left: -6%;
    width: 560px;
    opacity: 0.64;
    animation: wds-cloud-a 54s 4s ease-in-out infinite alternate;
  }

  .wds-cloud-4 {
    top: 54%;
    left: 46%;
    width: 700px;
    opacity: 0.6;
    animation: wds-cloud-b 70s 2s ease-in-out infinite alternate;
  }

  /* ------- 远山 ------- */
  .wds-backdrop-mountains {
    position: absolute;
    right: 0;
    bottom: 0;
    left: 0;
    width: 100%;
    height: 62vh;
    min-height: 380px;
    max-height: 640px;
    opacity: 0.92;
  }

  /* ------- 雾带 ------- */
  .wds-mist {
    position: absolute;
    right: -10%;
    left: -10%;
    height: 92px;
    background: linear-gradient(
      90deg,
      rgba(255, 255, 255, 0) 0%,
      rgba(255, 255, 255, 0.66) 28%,
      rgba(255, 255, 255, 0.28) 58%,
      rgba(255, 255, 255, 0.6) 100%
    );
    filter: blur(20px);
    will-change: transform;
  }

  .wds-mist-1 {
    bottom: 31%;
    animation: wds-mist-drift 38s ease-in-out infinite alternate;
  }

  .wds-mist-2 {
    bottom: 18%;
    opacity: 0.7;
    animation: wds-mist-drift 52s 3s ease-in-out infinite alternate-reverse;
  }

  .wds-mist-3 {
    bottom: 7%;
    opacity: 0.5;
    animation: wds-mist-drift 44s 6s ease-in-out infinite alternate;
  }

  /* ------- 飞鸟 ------- */
  .wds-backdrop-birds {
    position: absolute;
    top: 15%;
    left: 6%;
    width: 112px;
    opacity: 0.5;
    animation: wds-birds-fly 48s linear infinite alternate;
    will-change: transform;
  }

  .wds-backdrop-birds path {
    fill: none;
    stroke: #3c4c4f;
    stroke-width: 1.6;
    stroke-linecap: round;
  }

  /* ------- 微光粒子 ------- */
  .wds-backdrop-particles {
    position: absolute;
    inset: 0;
  }

  .wds-backdrop-particles i {
    position: absolute;
    width: 7px;
    height: 7px;
    background: radial-gradient(circle, rgba(255, 231, 172, 0.95) 0%, rgba(255, 231, 172, 0) 70%);
    border-radius: 50%;
    opacity: 0;
    animation: wds-particle-float 9s ease-in-out infinite;
  }

  @keyframes wds-cloud-a {
    from {
      transform: translate3d(-3vw, 0, 0) scaleX(1);
    }
    to {
      transform: translate3d(7vw, 0, 0) scaleX(1.1);
    }
  }

  @keyframes wds-cloud-b {
    from {
      transform: translate3d(4vw, 0, 0) scaleX(1.06);
    }
    to {
      transform: translate3d(-6vw, 0, 0) scaleX(1);
    }
  }

  @keyframes wds-mist-drift {
    from {
      transform: translate3d(-5%, 0, 0);
    }
    to {
      transform: translate3d(5%, 0, 0);
    }
  }

  @keyframes wds-birds-fly {
    from {
      transform: translate3d(0, 0, 0);
    }
    to {
      transform: translate3d(52vw, -5vh, 0);
    }
  }

  @keyframes wds-sun-breathe {
    from {
      opacity: 0.82;
      transform: scale(1);
    }
    to {
      opacity: 1;
      transform: scale(1.06);
    }
  }

  @keyframes wds-particle-float {
    0%,
    100% {
      opacity: 0;
      transform: translate3d(0, 8px, 0);
    }
    45% {
      opacity: 0.85;
    }
    65% {
      opacity: 0.55;
      transform: translate3d(10px, -16px, 0);
    }
  }

  /* 移动端降低层数与模糊开销，保证低性能设备流畅 */
  @media (max-width: 768px) {
    .wds-cloud-3,
    .wds-cloud-4,
    .wds-mist-3,
    .wds-backdrop-birds,
    .wds-backdrop-particles {
      display: none;
    }

    .wds-backdrop-sun {
      width: 160px;
      height: 160px;
    }

    .wds-backdrop-mountains {
      height: 52vh;
      min-height: 300px;
    }

    .wds-cloud {
      filter: blur(12px);
      opacity: 0.55;
    }
  }

  /* 尊重「减少动态效果」系统设置 */
  @media (prefers-reduced-motion: reduce) {
    .wds-backdrop * {
      animation: none !important;
    }
  }
</style>
