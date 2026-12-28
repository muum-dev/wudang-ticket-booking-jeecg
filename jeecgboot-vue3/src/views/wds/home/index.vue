<template>
  <div class="wds-home">
    <FrontHeader active="home" />

    <!-- 公告条 -->
    <div class="wds-notice-bar">
      <div class="wds-notice-inner">
        <SoundOutlined class="wds-notice-icon" />
        <span class="wds-notice-text">门票仅限所选游玩日当天检票入园，逾期无法检票；核销后3日内有效</span>
      </div>
    </div>

    <main class="wds-home-main">
      <!-- 国风横幅（纯 CSS 渐变 + 纹样，不依赖外链图片） -->
      <section class="wds-banner">
        <div class="wds-banner-pattern"></div>
        <div class="wds-banner-content">
          <div class="wds-banner-badge"><SafetyCertificateOutlined /> 世界文化遗产 · 国家 5A 级旅游景区</div>
          <h1>武当山</h1>
          <p class="wds-banner-sub">亘古无双胜境 · 天下第一仙山</p>
          <p class="wds-banner-desc">实名制分时预约，含金顶套餐按时段限量入园，一证一票，官方直售。</p>
          <button type="button" class="wds-banner-btn" @click="goTickets()">
            立即预订门票
            <ArrowRightOutlined />
          </button>
        </div>
        <div class="wds-banner-seal">武当</div>
      </section>

      <!-- 入口卡片 -->
      <section class="wds-entry-section">
        <div class="wds-entry-grid">
          <button type="button" class="wds-entry-card is-main" @click="goTickets()">
            <div class="wds-entry-icon"><CreditCardOutlined /></div>
            <div class="wds-entry-body">
              <div class="wds-entry-title">武当山景区门票</div>
              <div class="wds-entry-desc">成人票 / 老人学生 / 优待人群 / 索道票 / 二次进山，分时预约官方购票入口</div>
              <div class="wds-entry-tags">
                <span>含金顶分时预约</span>
                <span>不含金顶当日通用</span>
              </div>
            </div>
            <span class="wds-entry-go"><ArrowRightOutlined /></span>
          </button>

          <button type="button" class="wds-entry-card" @click="handleWulong">
            <div class="wds-entry-icon is-teal"><EnvironmentOutlined /></div>
            <div class="wds-entry-body">
              <div class="wds-entry-title">五龙景区预约</div>
              <div class="wds-entry-desc">五龙景区线上预约通道</div>
            </div>
            <span class="wds-entry-go"><ArrowRightOutlined /></span>
          </button>

          <button type="button" class="wds-entry-card" @click="goCategory('老人学生(不含金顶)')">
            <div class="wds-entry-icon is-gold"><GiftOutlined /></div>
            <div class="wds-entry-body">
              <div class="wds-entry-title">淡季优惠票</div>
              <div class="wds-entry-desc">老人学生 / 优待人群专属优惠</div>
            </div>
            <span class="wds-entry-go"><ArrowRightOutlined /></span>
          </button>

          <button type="button" class="wds-entry-card" @click="goCategory('索道票')">
            <div class="wds-entry-icon is-blue"><ThunderboltOutlined /></div>
            <div class="wds-entry-body">
              <div class="wds-entry-title">周边好景特价门票</div>
              <div class="wds-entry-desc">金顶索道上行 / 下行 / 往返特惠</div>
            </div>
            <span class="wds-entry-go"><ArrowRightOutlined /></span>
          </button>
        </div>
      </section>

      <!-- 快捷入口 -->
      <section class="wds-quick-section">
        <div class="wds-quick-card">
          <div class="wds-quick-title">快捷入口</div>
          <div class="wds-quick-grid">
            <router-link to="/wds/booking" class="wds-quick-item">
              <span class="wds-quick-icon is-red"><TagsOutlined /></span>
              <span>门票预约</span>
            </router-link>
            <router-link to="/wds/verify" class="wds-quick-item">
              <span class="wds-quick-icon is-green"><SafetyCertificateOutlined /></span>
              <span>核销</span>
            </router-link>
            <router-link to="/login" class="wds-quick-item">
              <span class="wds-quick-icon is-blue"><DesktopOutlined /></span>
              <span>后台</span>
            </router-link>
            <router-link to="/wds/order" class="wds-quick-item">
              <span class="wds-quick-icon is-gold"><ProfileOutlined /></span>
              <span>订单</span>
            </router-link>
          </div>
        </div>
      </section>
    </main>

    <footer class="wds-home-footer">
      <p>入园请携带本人有效身份证原件，按所购日期与时段检票入园；未核销的订单可在后台订单管理中整单退票。</p>
    </footer>
  </div>
</template>

<script setup lang="ts">
  import { useRouter } from 'vue-router';
  import { message } from 'ant-design-vue';
  import {
    ArrowRightOutlined,
    CreditCardOutlined,
    DesktopOutlined,
    EnvironmentOutlined,
    GiftOutlined,
    ProfileOutlined,
    SafetyCertificateOutlined,
    SoundOutlined,
    ThunderboltOutlined,
    TagsOutlined,
  } from '@ant-design/icons-vue';
  import FrontHeader from '../shared/FrontHeader.vue';

  defineOptions({ name: 'WdsHome' });

  const router = useRouter();

  function goTickets(category?: string) {
    router.push({ path: '/wds/booking', query: category ? { cat: category } : {} });
  }

  function goCategory(category: string) {
    goTickets(category);
  }

  function handleWulong() {
    message.info('五龙景区线上预约通道即将开放，请先预订武当山景区门票');
  }
</script>

<style scoped>
  .wds-home {
    --wds-ink: #2a1d16;
    --wds-red: #8c1c1c;
    --wds-gold: #c8942c;
    --wds-bg: #f7f2e9;
    display: flex;
    flex-direction: column;
    min-height: 100vh;
    color: var(--wds-ink);
    background:
      radial-gradient(circle at 10% 0%, rgba(200, 148, 44, 0.12), transparent 32%),
      radial-gradient(circle at 92% 8%, rgba(140, 28, 28, 0.08), transparent 30%),
      var(--wds-bg);
  }

  .wds-notice-bar {
    background: #fff7e6;
    border-bottom: 1px solid #f2dfb8;
  }

  .wds-notice-inner {
    display: flex;
    align-items: center;
    gap: 8px;
    max-width: 1180px;
    padding: 9px 20px;
    margin: 0 auto;
    color: #a1480c;
    font-size: 13px;
  }

  .wds-notice-icon {
    flex: none;
    font-size: 15px;
  }

  .wds-notice-text {
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  }

  .wds-home-main {
    display: flex;
    flex-direction: column;
    gap: 22px;
    flex: 1;
    width: 100%;
    max-width: 1180px;
    padding: 22px 20px 34px;
    margin: 0 auto;
    box-sizing: border-box;
  }

  /* 国风横幅 */
  .wds-banner {
    position: relative;
    overflow: hidden;
    min-height: 280px;
    padding: 38px 44px;
    color: #fff6e2;
    background:
      radial-gradient(circle at 82% 18%, rgba(255, 221, 150, 0.28) 0, rgba(255, 221, 150, 0) 42%),
      linear-gradient(120deg, #5c1111 0%, #8c1c1c 48%, #b4401c 100%);
    border-radius: 20px;
    box-shadow: 0 14px 38px rgba(104, 26, 16, 0.26);
  }

  .wds-banner-pattern {
    position: absolute;
    inset: 0;
    pointer-events: none;
    opacity: 0.5;
    background-image:
      radial-gradient(circle at 12% 82%, transparent 34px, rgba(255, 222, 160, 0.4) 35px, rgba(255, 222, 160, 0.4) 37px, transparent 38px),
      radial-gradient(circle at 16% 86%, transparent 52px, rgba(255, 222, 160, 0.24) 53px, rgba(255, 222, 160, 0.24) 55px, transparent 56px),
      radial-gradient(circle at 90% 72%, transparent 62px, rgba(255, 222, 160, 0.28) 63px, rgba(255, 222, 160, 0.28) 66px, transparent 67px),
      repeating-linear-gradient(45deg, rgba(255, 222, 160, 0.06) 0 2px, transparent 2px 22px);
  }

  .wds-banner-content {
    position: relative;
    z-index: 1;
    max-width: 640px;
  }

  .wds-banner-badge {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 4px 12px;
    font-size: 12px;
    letter-spacing: 1px;
    color: #ffe7b0;
    background: rgba(0, 0, 0, 0.18);
    border: 1px solid rgba(255, 226, 168, 0.42);
    border-radius: 999px;
  }

  .wds-banner h1 {
    margin: 16px 0 4px;
    font-size: 46px;
    font-weight: 800;
    line-height: 1.1;
    letter-spacing: 10px;
    color: #ffe9b8;
    text-shadow: 0 3px 0 rgba(78, 12, 12, 0.35);
  }

  .wds-banner-sub {
    margin: 0 0 10px;
    font-size: 16px;
    letter-spacing: 4px;
    color: rgba(255, 235, 200, 0.9);
  }

  .wds-banner-desc {
    margin: 0 0 22px;
    font-size: 13px;
    line-height: 1.7;
    color: rgba(255, 242, 220, 0.82);
  }

  .wds-banner-btn {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 11px 26px;
    font-size: 15px;
    font-weight: 600;
    color: #7a1616;
    cursor: pointer;
    background: linear-gradient(135deg, #ffe7b0, #e4b04a);
    border: none;
    border-radius: 999px;
    box-shadow: 0 8px 18px rgba(60, 8, 8, 0.28);
    transition: transform 0.2s, box-shadow 0.2s;
  }

  .wds-banner-btn:hover {
    transform: translateY(-1px);
    box-shadow: 0 10px 22px rgba(60, 8, 8, 0.34);
  }

  .wds-banner-seal {
    position: absolute;
    top: 34px;
    right: 46px;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 78px;
    height: 78px;
    font-size: 22px;
    font-weight: 700;
    letter-spacing: 2px;
    color: rgba(255, 226, 168, 0.78);
    border: 2px solid rgba(255, 226, 168, 0.55);
    border-radius: 14px;
    transform: rotate(-8deg);
    writing-mode: vertical-rl;
  }

  /* 入口卡片 */
  .wds-entry-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 16px;
  }

  .wds-entry-card {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 20px 22px;
    text-align: left;
    cursor: pointer;
    background: #fff;
    border: 1px solid #f0e3cf;
    border-radius: 16px;
    box-shadow: 0 6px 18px rgba(120, 84, 40, 0.06);
    transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
  }

  .wds-entry-card:hover {
    transform: translateY(-2px);
    border-color: #e7c58a;
    box-shadow: 0 10px 24px rgba(120, 84, 40, 0.12);
  }

  .wds-entry-card.is-main {
    grid-column: 1 / -1;
    padding: 26px 28px;
    color: #fff;
    background:
      radial-gradient(circle at 92% 10%, rgba(255, 220, 150, 0.28), transparent 38%),
      linear-gradient(120deg, #7c1f1a, #b4401c);
    border-color: transparent;
  }

  .wds-entry-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 48px;
    height: 48px;
    font-size: 22px;
    color: #fff;
    background: #8c1c1c;
    border-radius: 14px;
  }

  .wds-entry-card.is-main .wds-entry-icon {
    width: 56px;
    height: 56px;
    font-size: 26px;
    color: #7a1616;
    background: linear-gradient(135deg, #ffe7b0, #e4b04a);
  }

  .wds-entry-icon.is-teal {
    background: #0f6b5c;
  }

  .wds-entry-icon.is-gold {
    background: #b9811f;
  }

  .wds-entry-icon.is-blue {
    background: #1f4f8c;
  }

  .wds-entry-body {
    flex: 1;
    min-width: 0;
  }

  .wds-entry-title {
    font-size: 17px;
    font-weight: 700;
    line-height: 1.3;
  }

  .wds-entry-card.is-main .wds-entry-title {
    font-size: 21px;
  }

  .wds-entry-desc {
    margin-top: 4px;
    font-size: 12.5px;
    line-height: 1.6;
    color: #7b6650;
  }

  .wds-entry-card.is-main .wds-entry-desc {
    color: rgba(255, 240, 215, 0.86);
  }

  .wds-entry-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 10px;
  }

  .wds-entry-tags span {
    padding: 2px 10px;
    font-size: 12px;
    color: #ffe7b0;
    background: rgba(0, 0, 0, 0.18);
    border: 1px solid rgba(255, 226, 168, 0.35);
    border-radius: 999px;
  }

  .wds-entry-go {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 30px;
    height: 30px;
    color: #b9811f;
    background: #fff7e6;
    border-radius: 50%;
  }

  .wds-entry-card.is-main .wds-entry-go {
    color: #7a1616;
    background: rgba(255, 231, 176, 0.92);
  }

  /* 快捷入口 */
  .wds-quick-card {
    padding: 18px 20px;
    background: #fff;
    border: 1px solid #f0e3cf;
    border-radius: 16px;
  }

  .wds-quick-title {
    margin-bottom: 14px;
    font-size: 14px;
    font-weight: 700;
    color: #5b4a3a;
  }

  .wds-quick-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 12px;
  }

  .wds-quick-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 14px 8px;
    font-size: 13px;
    color: #4a3a2c;
    text-decoration: none;
    background: #fdfaf4;
    border: 1px solid #f3e8d6;
    border-radius: 12px;
    transition: background 0.2s, border-color 0.2s;
  }

  .wds-quick-item:hover {
    color: #8c1c1c;
    background: #fff7e6;
    border-color: #e7c58a;
  }

  .wds-quick-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 38px;
    height: 38px;
    font-size: 18px;
    color: #fff;
    border-radius: 10px;
  }

  .wds-quick-icon.is-red {
    background: #8c1c1c;
  }

  .wds-quick-icon.is-green {
    background: #0f6b5c;
  }

  .wds-quick-icon.is-blue {
    background: #1f4f8c;
  }

  .wds-quick-icon.is-gold {
    background: #b9811f;
  }

  .wds-home-footer {
    padding: 18px 20px 26px;
    text-align: center;
    background: #f1e8d8;
  }

  .wds-home-footer p {
    max-width: 820px;
    margin: 0 auto;
    font-size: 12px;
    line-height: 1.7;
    color: #8a775f;
  }

  @media (max-width: 820px) {
    .wds-banner {
      padding: 26px 22px;
      min-height: 0;
    }

    .wds-banner h1 {
      font-size: 34px;
      letter-spacing: 6px;
    }

    .wds-banner-seal {
      display: none;
    }

    .wds-entry-grid {
      grid-template-columns: 1fr;
    }

    .wds-entry-card.is-main {
      padding: 20px;
    }

    .wds-quick-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }
</style>
