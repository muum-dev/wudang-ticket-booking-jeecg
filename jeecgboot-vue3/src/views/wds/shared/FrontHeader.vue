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
        <router-link to="/login">后台</router-link>
      </nav>
    </div>
  </header>
</template>

<script setup lang="ts">
  import { EnvironmentOutlined } from '@ant-design/icons-vue';

  defineOptions({ name: 'WdsFrontHeader' });

  defineProps<{
    active?: 'home' | 'tickets' | 'booking' | 'verify';
  }>();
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
      overflow-x: auto;
      flex-wrap: nowrap;
      padding-bottom: 2px;
    }

    .wds-front-nav a {
      padding: 6px 10px;
    }
  }
</style>
