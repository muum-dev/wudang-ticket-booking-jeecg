<template>
  <div class="wds-stat-grid">
    <div
      v-for="item in items"
      :key="item.key || item.label"
      class="wds-stat-card"
      :class="[`tone-${item.tone || 'green'}`, { 'is-clickable': !!item.onClick, 'is-active': !!item.active }]"
      @click="handleClick(item)"
    >
      <span class="wds-stat-icon">
        <component :is="item.icon" v-if="item.icon" />
      </span>
      <div class="wds-stat-body">
        <div class="wds-stat-label">{{ item.label }}</div>
        <div class="wds-stat-value">
          {{ item.value }}
          <small v-if="item.unit">{{ item.unit }}</small>
        </div>
        <div v-if="item.hint" class="wds-stat-hint">{{ item.hint }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  defineOptions({ name: 'WdsStatCards' });

  interface StatCardItem {
    key?: string;
    label: string;
    value: string | number;
    unit?: string;
    hint?: string;
    tone?: string;
    icon?: any;
    active?: boolean;
    onClick?: () => void;
  }

  defineProps<{ items: StatCardItem[] }>();

  function handleClick(item: StatCardItem) {
    if (item.onClick) item.onClick();
  }
</script>

<style scoped>
  .wds-stat-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(196px, 1fr));
    gap: 14px;
    margin-bottom: 16px;
  }

  .wds-stat-card {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 16px 18px;
    background: #fff;
    border: 1px solid #e4ede7;
    border-radius: 14px;
    box-shadow: 0 8px 22px rgba(15, 61, 44, 0.05);
    transition:
      transform 0.18s ease,
      box-shadow 0.18s ease,
      border-color 0.18s ease;
  }

  .wds-stat-card.is-clickable {
    cursor: pointer;
  }

  .wds-stat-card.is-clickable:hover {
    border-color: #a9d8be;
    box-shadow: 0 12px 26px rgba(15, 81, 50, 0.1);
    transform: translateY(-1px);
  }

  .wds-stat-card.is-active {
    background: linear-gradient(160deg, #f2fbf6 0%, #fff 85%);
    border-color: #18794e;
    box-shadow: 0 12px 26px rgba(15, 81, 50, 0.12);
  }

  .wds-stat-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: none;
    width: 44px;
    height: 44px;
    font-size: 20px;
    color: #fff;
    background: linear-gradient(135deg, #2f9e6e, #0f5132);
    border-radius: 12px;
  }

  .wds-stat-card.tone-blue .wds-stat-icon {
    background: linear-gradient(135deg, #5aa6ff, #1677ff);
  }

  .wds-stat-card.tone-orange .wds-stat-icon {
    background: linear-gradient(135deg, #ffb54d, #fa8c16);
  }

  .wds-stat-card.tone-red .wds-stat-icon {
    background: linear-gradient(135deg, #ff7875, #cf1322);
  }

  .wds-stat-card.tone-gold .wds-stat-icon {
    background: linear-gradient(135deg, #e6bb62, #c8942c);
  }

  .wds-stat-card.tone-purple .wds-stat-icon {
    background: linear-gradient(135deg, #b37feb, #722ed1);
  }

  .wds-stat-card.tone-cyan .wds-stat-icon {
    background: linear-gradient(135deg, #3ec8d4, #08979c);
  }

  .wds-stat-card.tone-gray .wds-stat-icon {
    background: linear-gradient(135deg, #bfbfbf, #8c8c8c);
  }

  .wds-stat-body {
    flex: 1;
    min-width: 0;
  }

  .wds-stat-label {
    margin-bottom: 2px;
    overflow: hidden;
    font-size: 12px;
    color: rgba(23, 37, 31, 0.56);
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .wds-stat-value {
    font-size: 24px;
    font-weight: 700;
    font-variant-numeric: tabular-nums;
    line-height: 1.24;
    color: #17251f;
  }

  .wds-stat-value small {
    margin-left: 2px;
    font-size: 12px;
    font-weight: 400;
    color: rgba(23, 37, 31, 0.5);
  }

  .wds-stat-hint {
    margin-top: 3px;
    overflow: hidden;
    font-size: 11.5px;
    color: rgba(23, 37, 31, 0.46);
    text-overflow: ellipsis;
    white-space: nowrap;
  }
</style>
