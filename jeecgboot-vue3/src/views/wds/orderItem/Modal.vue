<template>
  <a-modal v-model:open="visible" title="票明细详情" width="760px" :footer="null" destroy-on-close>
    <template v-if="record">
      <div class="wds-ticket">
        <div class="wds-ticket-main">
          <div class="wds-ticket-type">{{ record.typeName || '门票' }}</div>
          <div class="wds-ticket-sub">{{ record.scenicName || '-' }} · {{ formatSlotTime(record) }}</div>
          <div class="wds-ticket-visitor">
            <UserOutlined />
            <span>{{ record.visitorName || '游客' }}</span>
            <span class="wds-ticket-id">{{ maskIdCard(record.visitorIdCard) }}</span>
          </div>
        </div>
        <div class="wds-ticket-side">
          <a-tag :color="ITEM_STATUS_MAP[record.itemStatus]?.color || 'default'" class="wds-ticket-status">
            {{ ITEM_STATUS_MAP[record.itemStatus]?.text || '未知' }}
          </a-tag>
          <div class="wds-ticket-price">¥{{ formatMoney(record.price) }}</div>
        </div>
      </div>

      <div class="wds-code-box">
        <div class="wds-code-label">入园核销码</div>
        <div class="wds-code">{{ record.verifyCode }}</div>
        <div class="wds-code-tip">请勿泄露给他人；核销后不可撤销、不可退票</div>
      </div>

      <a-descriptions bordered size="small" :column="2">
        <a-descriptions-item label="所属订单">{{ record.orderNo || '-' }}</a-descriptions-item>
        <a-descriptions-item label="订单状态">
          {{ ORDER_STATUS_MAP[record.orderStatus || '']?.text || '-' }}
        </a-descriptions-item>
        <a-descriptions-item label="联系人">{{ record.contactName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="联系电话">{{ record.contactPhone || '-' }}</a-descriptions-item>
        <a-descriptions-item label="游玩日期">{{ record.bizDate || '-' }}</a-descriptions-item>
        <a-descriptions-item label="入园时段">
          {{ formatSlotTime(record) }}
        </a-descriptions-item>
        <a-descriptions-item label="库存模式">
          {{ record.stockMode === 'GLOBAL' ? 'GLOBAL 全场通用（全天库存池）' : 'SLOT 按场次' }}
        </a-descriptions-item>
        <a-descriptions-item label="票种编码">{{ record.typeCode || '-' }}</a-descriptions-item>
        <a-descriptions-item label="核销时间">{{ record.verifyTime || '-' }}</a-descriptions-item>
        <a-descriptions-item label="出票时间">{{ record.createTime || '-' }}</a-descriptions-item>
      </a-descriptions>
    </template>
    <a-empty v-else description="暂无票明细数据" />
  </a-modal>
</template>

<script setup lang="ts">
  import { computed } from 'vue';
  import { UserOutlined } from '@ant-design/icons-vue';
  import type { OrderItemVO } from './api';
  import { formatMoney, formatSlotTime, ITEM_STATUS_MAP, maskIdCard, ORDER_STATUS_MAP } from '../shared/format';

  defineOptions({ name: 'WdsOrderItemModal' });

  const props = defineProps<{
    open: boolean;
    record?: OrderItemVO | null;
  }>();

  const emit = defineEmits<{
    (e: 'update:open', value: boolean): void;
  }>();

  const visible = computed({
    get: () => props.open,
    set: (value: boolean) => emit('update:open', value),
  });
</script>

<style scoped>
  .wds-ticket {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    padding: 16px 18px;
    margin-bottom: 14px;
    color: #fff;
    background: linear-gradient(135deg, #0958d9 0%, #1677ff 55%, #4096ff 100%);
    border-radius: 12px;
  }

  .wds-ticket-type {
    font-size: 20px;
    font-weight: 700;
    letter-spacing: 0.5px;
  }

  .wds-ticket-sub {
    margin-top: 4px;
    font-size: 13px;
    opacity: 0.85;
  }

  .wds-ticket-visitor {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 12px;
    font-size: 14px;
  }

  .wds-ticket-id {
    font-size: 12px;
    opacity: 0.8;
  }

  .wds-ticket-side {
    text-align: right;
  }

  .wds-ticket-status {
    margin-right: 0;
    border: none;
  }

  .wds-ticket-price {
    margin-top: 10px;
    font-size: 24px;
    font-weight: 700;
  }

  .wds-code-box {
    padding: 14px 16px;
    margin-bottom: 14px;
    text-align: center;
    background: #fafafa;
    border: 1px dashed #d9d9d9;
    border-radius: 10px;
  }

  .wds-code-label {
    font-size: 12px;
    color: rgba(0, 0, 0, 0.45);
  }

  .wds-code {
    margin: 6px 0 4px;
    font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
    font-size: 26px;
    font-weight: 700;
    letter-spacing: 2px;
    color: #0958d9;
  }

  .wds-code-tip {
    font-size: 12px;
    color: rgba(0, 0, 0, 0.45);
  }
</style>
