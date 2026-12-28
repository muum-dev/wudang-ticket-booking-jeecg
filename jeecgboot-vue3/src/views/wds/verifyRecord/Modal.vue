<template>
  <a-modal v-model:open="visible" title="核销记录详情" width="680px" :footer="null" destroy-on-close>
    <template v-if="record">
      <div class="wds-verify-banner">
        <CheckCircleFilled class="wds-verify-icon" />
        <div>
          <div class="wds-verify-title">核销成功</div>
          <div class="wds-verify-sub">{{ record.verifyTime }}</div>
        </div>
        <a-tag :color="CHANNEL_MAP[record.verifyChannel || '']?.color || 'default'" class="wds-verify-channel">
          {{ CHANNEL_MAP[record.verifyChannel || '']?.text || record.verifyChannel || '-' }}
        </a-tag>
      </div>

      <a-descriptions bordered size="small" :column="2">
        <a-descriptions-item label="核销码" :span="2">
          <span class="wds-mono">{{ record.verifyCode || '-' }}</span>
        </a-descriptions-item>
        <a-descriptions-item label="游客">{{ record.visitorName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="证件号">{{ maskIdCard(record.visitorIdCard) }}</a-descriptions-item>
        <a-descriptions-item label="票种">{{ record.typeName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="景点">{{ record.scenicName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="游玩日期">{{ record.bizDate || '-' }}</a-descriptions-item>
        <a-descriptions-item label="入园时段">
          {{ formatSlotTime({ startTime: record.startTime, endTime: record.endTime }) }}
        </a-descriptions-item>
        <a-descriptions-item label="所属订单">{{ record.orderNo || '-' }}</a-descriptions-item>
        <a-descriptions-item label="核销操作人">{{ record.verifyBy || '-' }}</a-descriptions-item>
        <a-descriptions-item label="核销时间">{{ record.verifyTime || '-' }}</a-descriptions-item>
        <a-descriptions-item label="记录生成时间">{{ record.createTime || '-' }}</a-descriptions-item>
      </a-descriptions>
    </template>
    <a-empty v-else description="暂无核销记录" />
  </a-modal>
</template>

<script setup lang="ts">
  import { computed } from 'vue';
  import { CheckCircleFilled } from '@ant-design/icons-vue';
  import type { VerifyRecord } from './api';
  import { CHANNEL_MAP, formatSlotTime, maskIdCard } from '../shared/format';

  defineOptions({ name: 'WdsVerifyRecordModal' });

  const props = defineProps<{
    open: boolean;
    record?: VerifyRecord | null;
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
  .wds-verify-banner {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px 18px;
    margin-bottom: 14px;
    color: #fff;
    background: linear-gradient(135deg, #237804 0%, #52c41a 100%);
    border-radius: 12px;
  }

  .wds-verify-icon {
    font-size: 34px;
  }

  .wds-verify-title {
    font-size: 18px;
    font-weight: 700;
  }

  .wds-verify-sub {
    margin-top: 2px;
    font-size: 12px;
    opacity: 0.85;
  }

  .wds-verify-channel {
    margin-left: auto;
    margin-right: 0;
    color: #237804;
    background: #fff;
    border: none;
  }

  .wds-mono {
    font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
    font-weight: 600;
    letter-spacing: 1px;
  }
</style>
