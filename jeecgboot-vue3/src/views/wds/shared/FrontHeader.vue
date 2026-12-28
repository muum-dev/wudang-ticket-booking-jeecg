<template>
  <header class="wds-front-header">
    <div class="wds-front-header-inner">
      <router-link to="/wds/home" class="wds-front-brand">
        <span class="wds-front-brand-mark"><EnvironmentOutlined /></span>
        <span class="wds-front-brand-text">
          <strong>武当山景区票务</strong>
          <small>实名制分时预约 · 官方购票平台</small>
        </span>
      </router-link>
      <nav class="wds-front-nav">
        <router-link to="/wds/home" :class="{ 'is-active': active === 'home' }">首页</router-link>
        <router-link to="/wds/booking" :class="{ 'is-active': active === 'tickets' || active === 'booking' }">门票预订</router-link>
        <router-link to="/wds/verify" :class="{ 'is-active': active === 'verify' }">核销</router-link>
        <router-link to="/wds/order">订单</router-link>
      </nav>
      <!-- 游客页顶部：进入后台管理（独立前台布局，不显示后台侧边栏；已登录进后台首页，未登录进登录页） -->
      <button type="button" class="wds-front-admin-btn" title="进入后台管理（景点 / 票种 / 库存 / 订单 / 核销记录）" @click="onAdmin">
        <SettingOutlined />
        <span>进入后台管理</span>
      </button>
    </div>
  </header>
</template>

<script setup lang="ts">
  import { EnvironmentOutlined, SettingOutlined } from '@ant-design/icons-vue';
  import { useRouter } from 'vue-router';
  import { goAdmin } from './frontNav';

  defineOptions({ name: 'WdsFrontHeader' });

  defineProps<{
    active?: 'home' | 'tickets' | 'booking' | 'verify';
  }>();

  const router = useRouter();

  function onAdmin() {
    goAdmin(router);
  }
</script>

<style scoped>
  .wds-front-header {
    position: sticky;
    top: 0;
    z-index: 20;
    background: linear-gradient(90deg, #5a1414 0%, #7c1f1a 55%, #5a1414 100%);
    box-shadow: 0 2px 14px rgba(60, 10, 10, 0.25);
  }

  .wds-front-header-inner {
    box-sizing: border-box;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    max-width: 1180px;
    min-height: 62px;
    padding: 10px 20px;
    margin: 0 auto;
  }

  .wds-front-brand {
    display: flex;
    align-items: center;
    gap: 10px;
    color: #fff;
    text-decoration: none;
    flex: none;
  }

  .wds-front-brand:hover {
    color: #fff;
  }

  .wds-front-brand-mark {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 36px;
    height: 36px;
    font-size: 18px;
    color: #6b1818;
    background: linear-gradient(135deg, #ffe7b0, #d9a441);
    border-radius: 10px;
  }

  .wds-front-brand-text {
    display: flex;
    flex-direction: column;
    line-height: 1.25;
  }

  .wds-front-brand-text strong {
    font-size: 16px;
    font-weight: 700;
    letter-spacing: 1px;
  }

  .wds-front-brand-text small {
    margin-top: 2px;
    font-size: 11px;
    color: rgba(255, 255, 255, 0.68);
    white-space: nowrap;
  }

  .wds-front-nav {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: flex-end;
    gap: 6px;
    margin-left: auto;
  }

  .wds-front-nav a {
    padding: 7px 13px;
    font-size: 13px;
    color: rgba(255, 255, 255, 0.82);
    text-decoration: none;
    white-space: nowrap;
    border-radius: 8px;
    transition: all 0.2s;
  }

  .wds-front-nav a:hover {
    color: #fff;
    background: rgba(255, 255, 255, 0.12);
  }

  .wds-front-nav a.is-active {
    font-weight: 600;
    color: #6b1818;
    background: #ffe7b0;
  }

  /* 顶部“进入后台管理”主按钮：与导航文字拉开层级，一眼可见 */
  .wds-front-admin-btn {
    display: inline-flex;
    flex: none;
    align-items: center;
    gap: 5px;
    padding: 8px 15px;
    font-size: 13px;
    font-weight: 600;
    line-height: 1.2;
    color: #6b1818;
    white-space: nowrap;
    cursor: pointer;
    background: linear-gradient(135deg, #ffe7b0, #e5b95a);
    border: 1px solid rgba(255, 231, 176, 0.9);
    border-radius: 9px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.18);
    transition: all 0.2s;
  }

  .wds-front-admin-btn:hover {
    color: #5a1414;
    background: linear-gradient(135deg, #fff2cc, #f0c96a);
    transform: translateY(-1px);
  }

  .wds-front-admin-btn:active {
    transform: translateY(0);
  }

  @media (max-width: 720px) {
    .wds-front-header-inner {
      flex-direction: column;
      align-items: stretch;
      gap: 8px;
      padding: 10px 12px 8px;
    }

    .wds-front-brand-text small {
      display: none;
    }

    .wds-front-nav {
      justify-content: flex-start;
      flex-wrap: wrap;
      margin-left: 0;
      padding-bottom: 2px;
    }

    .wds-front-nav a {
      padding: 6px 10px;
    }

    .wds-front-admin-btn {
      align-self: flex-start;
      padding: 7px 12px;
    }
  }
</style>
