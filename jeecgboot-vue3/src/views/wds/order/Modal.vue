<template>
  <a-modal
    v-model:open="visible"
    title="订单详情"
    width="1020px"
    :footer="null"
    destroy-on-close
  >
    <template v-if="record">
      <div class="wds-detail-head">
        <div>
          <div class="wds-detail-no">{{ record.orderNo }}</div>
          <div class="wds-detail-sub">下单时间：{{ record.createTime || '-' }}</div>
        </div>
        <a-tag :color="ORDER_STATUS_MAP[record.orderStatus]?.color || 'default'" class="wds-detail-status">
          {{ ORDER_STATUS_MAP[record.orderStatus]?.text || '未知' }}
        </a-tag>
      </div>

      <a-descriptions bordered size="small" :column="3" class="wds-detail-desc">
        <a-descriptions-item label="联系人">{{ record.contactName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="手机号">{{ record.contactPhone || '-' }}</a-descriptions-item>
        <a-descriptions-item label="票数">{{ record.orderItems?.length || 0 }} 张</a-descriptions-item>
        <a-descriptions-item label="订单金额">¥{{ formatMoney(record.totalAmount) }}</a-descriptions-item>
        <a-descriptions-item label="实付金额">¥{{ formatMoney(record.payAmount) }}</a-descriptions-item>
        <a-descriptions-item label="支付时间">{{ record.payTime || '-' }}</a-descriptions-item>
      </a-descriptions>

      <div class="wds-detail-title">
        <span>票明细</span>
        <span class="wds-detail-sub">共 {{ record.orderItems?.length || 0 }} 张，一证一票</span>
      </div>

      <a-table
        :columns="orderItemColumns"
        :data-source="record.orderItems || []"
        :pagination="false"
        row-key="id"
        size="small"
        :scroll="{ x: 980 }"
      >
        <template #bodyCell="{ column, record: item }">
          <template v-if="column.key === 'visitorIdCard'">
            {{ maskIdCard(item.visitorIdCard) }}
          </template>
          <template v-else-if="column.key === 'slotTime'">
            {{ formatSlotTime({ stockMode: item.stockMode, startTime: item.startTime, endTime: item.endTime }) }}
          </template>
          <template v-else-if="column.key === 'itemStatus'">
            <a-tag :color="ITEM_STATUS_MAP[item.itemStatus]?.color || 'default'">
              {{ ITEM_STATUS_MAP[item.itemStatus]?.text || '未知' }}
            </a-tag>
          </template>
        </template>
        <template #emptyText>
          <a-empty description="该订单暂无票明细" />
        </template>
      </a-table>
    </template>
    <a-empty v-else description="暂无订单数据" />
  </a-modal>
</template>

<script setup lang="ts">
  import { computed } from 'vue';
  import type { Order } from './api';
  import { orderItemColumns } from './data';
  import { formatMoney, formatSlotTime, ITEM_STATUS_MAP, maskIdCard, ORDER_STATUS_MAP } from '../shared/format';

  defineOptions({ name: 'WdsOrderModal' });

  const props = defineProps<{
    open: boolean;
    record?: Order | null;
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
  .wds-detail-head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    padding: 14px 16px;
    margin-bottom: 14px;
    background: linear-gradient(135deg, #f0f7ff 0%, #f9fbff 100%);
    border: 1px solid #e6f0ff;
    border-radius: 10px;
  }

  .wds-detail-no {
    font-size: 18px;
    font-weight: 600;
    color: #1f1f1f;
    letter-spacing: 0.3px;
  }

  .wds-detail-sub {
    margin-top: 4px;
    font-size: 12px;
    font-weight: 400;
    color: rgba(0, 0, 0, 0.45);
  }

  .wds-detail-status {
    padding: 4px 12px;
    font-size: 13px;
  }

  .wds-detail-desc {
    margin-bottom: 16px;
  }

  .wds-detail-title {
    display: flex;
    align-items: baseline;
    gap: 10px;
    margin-bottom: 8px;
    font-size: 15px;
    font-weight: 600;
    color: #1f1f1f;
  }
</style>
