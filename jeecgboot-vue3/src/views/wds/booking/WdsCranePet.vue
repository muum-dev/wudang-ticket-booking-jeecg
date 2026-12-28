<template>
  <!-- 页面悬浮桌宠：国风 Q 版小仙鹤（纯内联 SVG + CSS，不依赖任何外部资源） -->
  <div class="wds-crane-pet" :style="{ '--pet-bottom': `${bottom}px` }">
    <!-- 气泡提示 -->
    <transition name="wds-pet-bubble">
      <div v-if="bubbleOpen && !collapsed" class="wds-pet-bubble" role="status" aria-live="polite">
        <span class="wds-pet-bubble-text">{{ message }}</span>
      </div>
    </transition>

    <!-- 展开态：仙鹤 + 收起按钮 -->
    <div v-if="!collapsed" class="wds-pet-stage">
      <button
        type="button"
        class="wds-pet-figure-btn"
        aria-label="点击小仙鹤获取预约提示"
        @click="onCraneClick"
        @mouseenter="onHover"
        @focus="onHover"
      >
        <svg class="wds-pet-svg" viewBox="0 0 150 156" role="img" aria-hidden="true">
          <defs>
            <linearGradient id="wdsPetBody" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0" stop-color="#ffffff" />
              <stop offset="1" stop-color="#f4ead6" />
            </linearGradient>
            <linearGradient id="wdsPetCloud" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0" stop-color="#ffffff" />
              <stop offset="1" stop-color="#f3e6cd" />
            </linearGradient>
            <linearGradient id="wdsPetRibbon" x1="0" y1="0" x2="1" y2="0">
              <stop offset="0" stop-color="#d8563f" />
              <stop offset="0.55" stop-color="#e9b45c" />
              <stop offset="1" stop-color="#c9973c" />
            </linearGradient>
          </defs>

          <!-- 祥云飘带 -->
          <path
            class="wds-pet-ribbon"
            d="M10,108 C28,98 44,112 62,105 C82,97 102,110 138,100"
            fill="none"
            stroke="url(#wdsPetRibbon)"
            stroke-width="3"
            stroke-linecap="round"
            opacity="0.85"
          />

          <!-- 祥云底座 -->
          <g class="wds-pet-cloud">
            <path
              d="M16,134 C15,126 24,122 31,125 C35,116 50,115 56,123 C64,116 79,118 83,125 C93,118 108,121 111,128 C122,124 133,128 135,135 L16,135 Z"
              fill="url(#wdsPetCloud)"
              stroke="#e2c485"
              stroke-width="1.4"
              stroke-linejoin="round"
            />
            <path
              d="M30,131 q5,-6 10,-1 q4,-5 9,-1 M88,131 q5,-6 10,-1 q4,-5 9,-1"
              fill="none"
              stroke="#dcb872"
              stroke-width="1.3"
              stroke-linecap="round"
            />
          </g>

          <!-- 仙鹤主体（上下轻浮动） -->
          <g class="wds-pet-figure">
            <!-- 细长腿 -->
            <path d="M68,94 L65,123 M79,94 L82,123" fill="none" stroke="#4a3a2c" stroke-width="2.2" stroke-linecap="round" />
            <path d="M63,118 L68,118 M79,118 L84,118" fill="none" stroke="#4a3a2c" stroke-width="2" stroke-linecap="round" />

            <!-- 尾羽 -->
            <path
              d="M52,82 C42,82 32,87 27,94 C38,94 49,92 58,87 Z"
              fill="url(#wdsPetBody)"
              stroke="#d9b26a"
              stroke-width="1.5"
              stroke-linejoin="round"
            />

            <!-- 身体 -->
            <ellipse
              cx="73"
              cy="80"
              rx="26"
              ry="18"
              transform="rotate(-10 73 80)"
              fill="url(#wdsPetBody)"
              stroke="#d9b26a"
              stroke-width="1.7"
            />

            <!-- 翅膀（轻扇动画） -->
            <g class="wds-pet-wing">
              <path
                d="M58,75 C64,61 85,59 97,69 C92,81 73,86 58,82 Z"
                fill="#fbf6ea"
                stroke="#d9b26a"
                stroke-width="1.5"
                stroke-linejoin="round"
              />
              <path
                d="M82,63 C89,65 95,68 98,70 C93,78 83,82 73,81 C80,77 85,71 82,63 Z"
                fill="#2f3440"
              />
              <path d="M66,74 q8,-5 16,-1 M68,79 q7,-4 13,-2" fill="none" stroke="#e3c98f" stroke-width="1.2" stroke-linecap="round" />
            </g>

            <!-- 颈 + 头（轻微转头/点头） -->
            <g class="wds-pet-head">
              <path d="M82,72 C84,58 87,50 93,44" fill="none" stroke="#fdf8ee" stroke-width="9.5" stroke-linecap="round" />
              <path d="M82,72 C84,58 87,50 93,44" fill="none" stroke="#d9b26a" stroke-width="1.4" stroke-linecap="round" opacity="0.55" />
              <path d="M85,58 C86,52 89,47 93,44" fill="none" stroke="#2f3440" stroke-width="2.4" stroke-linecap="round" />

              <!-- 头部 -->
              <circle cx="95" cy="40" r="8.5" fill="#fffdf8" stroke="#d9b26a" stroke-width="1.7" />
              <!-- 红色鹤顶 -->
              <path d="M88,34 q3,-8 9,-8 q3.5,0 4.5,3.5 q-2,4.5 -7,5.5 q-4,1 -6.5,-1 Z" fill="#d8342c" />
              <path d="M90,31 q3,-4 7,-3.5" fill="none" stroke="#ff8a73" stroke-width="1.4" stroke-linecap="round" opacity="0.8" />
              <!-- 眼睛（眨眼动画） -->
              <circle class="wds-pet-eye" cx="98.5" cy="39.5" r="1.8" fill="#2b2b2b" />
              <!-- 喙 -->
              <path d="M103,40 L116,43.5 L102.5,46.5 Z" fill="#e2a23c" stroke="#c98a2c" stroke-width="0.8" stroke-linejoin="round" />
              <!-- 腮红 -->
              <ellipse cx="93" cy="46" rx="3" ry="1.9" fill="#f6b6a4" opacity="0.7" />
            </g>
          </g>
        </svg>
      </button>

      <button type="button" class="wds-pet-collapse" title="收起小仙鹤" aria-label="收起小仙鹤" @click.stop="collapse">
        <span></span>
      </button>
    </div>

    <!-- 收起态：小药丸按钮 -->
    <button v-else type="button" class="wds-pet-restore" title="展开小仙鹤" aria-label="展开小仙鹤" @click="expand">
      <span class="wds-pet-restore-dot"></span>
      小仙鹤
    </button>
  </div>
</template>

<script setup lang="ts">
  import { onBeforeUnmount, onMounted, ref } from 'vue';

  defineOptions({ name: 'WdsCranePet' });

  withDefaults(
    defineProps<{
      /** 距离视口底部的像素（预约填写页用于避开吸底结算栏） */
      bottom?: number;
    }>(),
    { bottom: 24 }
  );

  const MESSAGES = [
    '欢迎来到武当山，实名预约更便捷~',
    '仙鹤提醒：金顶分上午/下午时段哦',
    '一证一票，入园记得带证件',
    '选好日期时段，记得勾选预约须知',
    '未核销可在订单管理申请退票~',
  ];

  const message = ref(MESSAGES[0]);
  const bubbleOpen = ref(false);
  const collapsed = ref(false);

  let lastIndex = 0;
  let hideTimer: ReturnType<typeof setTimeout> | undefined;
  let welcomeTimer: ReturnType<typeof setTimeout> | undefined;

  function pickMessage() {
    let next = lastIndex;
    if (MESSAGES.length > 1) {
      while (next === lastIndex) {
        next = Math.floor(Math.random() * MESSAGES.length);
      }
    }
    lastIndex = next;
    message.value = MESSAGES[next];
  }

  function scheduleHide(ms = 4600) {
    if (hideTimer) clearTimeout(hideTimer);
    hideTimer = setTimeout(() => {
      bubbleOpen.value = false;
    }, ms);
  }

  function showBubble() {
    if (collapsed.value) return;
    pickMessage();
    bubbleOpen.value = true;
    scheduleHide();
  }

  function onHover() {
    if (!bubbleOpen.value) {
      pickMessage();
      bubbleOpen.value = true;
    }
    scheduleHide();
  }

  function onCraneClick() {
    if (bubbleOpen.value) {
      pickMessage();
      scheduleHide();
      return;
    }
    showBubble();
  }

  function collapse() {
    collapsed.value = true;
    bubbleOpen.value = false;
    if (hideTimer) clearTimeout(hideTimer);
  }

  function expand() {
    collapsed.value = false;
    onMounted_bubbleSoon();
  }

  function onMounted_bubbleSoon() {
    if (welcomeTimer) clearTimeout(welcomeTimer);
    welcomeTimer = setTimeout(() => {
      if (!collapsed.value) showBubble();
    }, 320);
  }

  onMounted(() => {
    welcomeTimer = setTimeout(() => {
      if (!collapsed.value) {
        pickMessage();
        bubbleOpen.value = true;
        scheduleHide(4800);
      }
    }, 1200);
  });

  onBeforeUnmount(() => {
    if (hideTimer) clearTimeout(hideTimer);
    if (welcomeTimer) clearTimeout(welcomeTimer);
  });
</script>

<style scoped>
  .wds-crane-pet {
    position: fixed;
    right: 20px;
    bottom: calc(var(--pet-bottom, 24px) + env(safe-area-inset-bottom, 0px));
    z-index: 900;
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    width: max-content;
    max-width: min(260px, calc(100vw - 24px));
    pointer-events: none;
    user-select: none;
    transition: bottom 0.25s ease;
  }

  .wds-pet-stage {
    position: relative;
    pointer-events: auto;
  }

  .wds-pet-figure-btn {
    display: block;
    padding: 0;
    cursor: pointer;
    background: transparent;
    border: none;
    -webkit-tap-highlight-color: transparent;
  }

  .wds-pet-figure-btn:focus-visible {
    outline: 2px solid #d9b26a;
    outline-offset: 4px;
    border-radius: 18px;
  }

  .wds-pet-svg {
    display: block;
    width: 128px;
    height: auto;
    overflow: visible;
    filter: drop-shadow(0 8px 12px rgba(96, 74, 36, 0.18));
    transition: transform 0.25s ease;
  }

  .wds-pet-figure-btn:hover .wds-pet-svg {
    transform: translateY(-3px) scale(1.03);
  }

  .wds-pet-collapse {
    position: absolute;
    top: 2px;
    right: 2px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 22px;
    height: 22px;
    padding: 0;
    font-size: 16px;
    line-height: 1;
    color: #8a6a3a;
    cursor: pointer;
    background: rgba(255, 252, 244, 0.92);
    border: 1px solid #e6cf9f;
    border-radius: 50%;
    box-shadow: 0 2px 6px rgba(96, 74, 36, 0.16);
    transition: all 0.18s;
  }

  .wds-pet-collapse span {
    display: block;
    width: 9px;
    height: 1.6px;
    background: #8a6a3a;
    border-radius: 2px;
  }

  .wds-pet-collapse:hover {
    color: #b02020;
    border-color: #e2a23c;
    transform: scale(1.08);
  }

  .wds-pet-restore {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 7px 12px;
    font-size: 12.5px;
    font-weight: 600;
    color: #6b3a1e;
    cursor: pointer;
    pointer-events: auto;
    background: rgba(255, 252, 244, 0.94);
    border: 1px solid #e6cf9f;
    border-radius: 999px;
    box-shadow: 0 6px 16px rgba(96, 74, 36, 0.18);
    -webkit-backdrop-filter: blur(8px);
    backdrop-filter: blur(8px);
    transition: transform 0.18s, box-shadow 0.18s;
  }

  .wds-pet-restore:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(96, 74, 36, 0.24);
  }

  .wds-pet-restore-dot {
    width: 9px;
    height: 9px;
    background: radial-gradient(circle at 35% 30%, #ff8a73, #c9221c);
    border: 1px solid #f2d7a0;
    border-radius: 50%;
  }

  /* 气泡提示 */
  .wds-pet-bubble {
    position: relative;
    right: 4px;
    box-sizing: border-box;
    max-width: 212px;
    padding: 9px 12px;
    margin-bottom: 8px;
    font-size: 12px;
    line-height: 1.6;
    color: #4a2c1e;
    text-align: left;
    pointer-events: none;
    background: rgba(255, 253, 246, 0.96);
    border: 1px solid #e9cf9a;
    border-radius: 14px 14px 4px 14px;
    box-shadow: 0 8px 22px rgba(96, 74, 36, 0.2);
    -webkit-backdrop-filter: blur(8px);
    backdrop-filter: blur(8px);
  }

  .wds-pet-bubble::after {
    position: absolute;
    right: 18px;
    bottom: -7px;
    width: 12px;
    height: 12px;
    content: '';
    background: rgba(255, 253, 246, 0.96);
    border-right: 1px solid #e9cf9a;
    border-bottom: 1px solid #e9cf9a;
    transform: rotate(45deg);
  }

  .wds-pet-bubble-text {
    position: relative;
    z-index: 1;
    display: block;
  }

  .wds-pet-bubble-enter-active,
  .wds-pet-bubble-leave-active {
    transition: opacity 0.2s ease, transform 0.2s ease;
  }

  .wds-pet-bubble-enter-from,
  .wds-pet-bubble-leave-to {
    opacity: 0;
    transform: translateY(6px) scale(0.96);
  }

  /* ---------- 仙鹤动画（全部使用 transform，性能友好） ---------- */
  .wds-pet-figure {
    animation: wds-pet-float 3.4s ease-in-out infinite;
    transform-box: fill-box;
    transform-origin: center;
  }

  .wds-pet-wing {
    animation: wds-pet-flap 2.6s ease-in-out infinite;
    transform-box: fill-box;
    transform-origin: 18% 72%;
  }

  .wds-pet-head {
    animation: wds-pet-nod 5.2s ease-in-out infinite;
    transform-box: fill-box;
    transform-origin: 8% 95%;
  }

  .wds-pet-eye {
    animation: wds-pet-blink 4.8s ease-in-out infinite;
    transform-box: fill-box;
    transform-origin: center;
  }

  .wds-pet-cloud {
    animation: wds-pet-cloud-drift 6.4s ease-in-out infinite alternate;
  }

  .wds-pet-ribbon {
    animation: wds-pet-ribbon-sway 5.2s ease-in-out infinite alternate;
    transform-box: fill-box;
    transform-origin: center;
  }

  @keyframes wds-pet-float {
    0%,
    100% {
      transform: translateY(0);
    }
    50% {
      transform: translateY(-6px);
    }
  }

  @keyframes wds-pet-flap {
    0%,
    100% {
      transform: rotate(0deg) translateY(0);
    }
    50% {
      transform: rotate(-13deg) translateY(-2px);
    }
  }

  @keyframes wds-pet-nod {
    0%,
    100% {
      transform: rotate(0deg);
    }
    30% {
      transform: rotate(-5deg);
    }
    62% {
      transform: rotate(3deg);
    }
  }

  @keyframes wds-pet-blink {
    0%,
    42%,
    50%,
    100% {
      transform: scaleY(1);
    }
    46% {
      transform: scaleY(0.12);
    }
  }

  @keyframes wds-pet-cloud-drift {
    from {
      transform: translateX(-3px);
    }
    to {
      transform: translateX(4px);
    }
  }

  @keyframes wds-pet-ribbon-sway {
    from {
      transform: translateY(0) scaleY(1);
      opacity: 0.65;
    }
    to {
      transform: translateY(-2px) scaleY(1.1);
      opacity: 0.95;
    }
  }

  /* 移动端缩小尺寸，避免遮挡操作与标题 */
  @media (max-width: 768px) {
    .wds-crane-pet {
      right: 10px;
    }

    .wds-pet-svg {
      width: 94px;
    }

    .wds-pet-bubble {
      max-width: 196px;
      padding: 8px 10px;
      font-size: 12px;
    }

    .wds-pet-collapse {
      width: 20px;
      height: 20px;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .wds-pet-figure,
    .wds-pet-wing,
    .wds-pet-head,
    .wds-pet-eye,
    .wds-pet-cloud,
    .wds-pet-ribbon {
      animation: none !important;
    }
  }
</style>
