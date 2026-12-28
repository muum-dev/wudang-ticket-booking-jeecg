<template>
  <div class="wds-admin-page">
    <a-card :bordered="false" class="wds-card">
      <div class="wds-page-head">
        <div>
          <h2>票明细</h2>
          <p>票明细关联票种、订单、景点与库存时段；可在此直接核销单张门票，或以任意票明细发起整单退票并回补库存</p>
        </div>
        <div class="wds-page-head-actions">
          <a-button @click="refreshAll">
            <ReloadOutlined />
            刷新
          </a-button>
        </div>
      </div>

      <WdsStatCards :items="statItems" />

      <div class="wds-filter-panel">
        <a-form layout="vertical" :model="query" @submit.prevent="handleSearch">
          <a-row :gutter="16" align="bottom">
            <a-col :xs="24" :sm="12" :lg="8" :xl="5">
              <a-form-item label="订单号">
                <a-input v-model:value="query.orderNo" placeholder="请输入订单号" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="5">
              <a-form-item label="票种">
                <a-select
                  v-model:value="query.ticketTypeId"
                  :options="typeOptions"
                  placeholder="全部票种"
                  allow-clear
                  show-search
                  option-filter-prop="label"
                />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="游客">
                <a-input v-model:value="query.visitorName" placeholder="游客姓名" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="12" :xl="5">
              <a-form-item label="核销码">
                <a-input v-model:value="query.verifyCode" placeholder="请输入核销码" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="6" :xl="5">
              <a-form-item label="票状态">
                <a-select v-model:value="query.itemStatus" :options="STATUS_OPTIONS" placeholder="全部" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="6" :xl="24" class="wds-filter-actions-col">
              <a-button @click="handleReset">
                <ReloadOutlined />
                重置
              </a-button>
              <a-button type="primary" @click="handleSearch">
                <SearchOutlined />
                查询
              </a-button>
            </a-col>
          </a-row>
        </a-form>
      </div>

      <a-table
        :columns="tableColumns"
        :data-source="rows"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        :scroll="{ x: 1520 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'orderNo'">
            <span class="wds-mono wds-code-strong">{{ record.orderNo || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'typeName'">
            <span class="wds-type-name">{{ record.typeName || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'visitorIdCard'">
            <span class="wds-mono">{{ maskIdCard(record.visitorIdCard) }}</span>
          </template>
          <template v-else-if="column.key === 'bizDate'">
            <span class="wds-mono">{{ record.bizDate || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'slotTime'">
            {{
              formatSlotTime({
                stockMode: record.stockMode,
                startTime: record.startTime,
                endTime: record.endTime,
              })
            }}
          </template>
          <template v-else-if="column.key === 'verifyCode'">
            <span class="wds-mono wds-code-strong">{{ record.verifyCode }}</span>
          </template>
          <template v-else-if="column.key === 'itemStatus'">
            <a-tag :color="ITEM_STATUS_MAP[record.itemStatus]?.color || 'default'">
              {{ ITEM_STATUS_MAP[record.itemStatus]?.text || '未知' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'verifyTime'">
            <span v-if="record.verifyTime" class="wds-verified-at">{{ record.verifyTime }}</span>
            <span v-else class="wds-muted">-</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space :size="2">
              <a-button type="link" size="small" @click="handleDetail(record)">详情</a-button>
              <a-popconfirm
                v-if="canOperate(record)"
                :title="`确认核销「${record.visitorName || '游客'}」的「${record.typeName || '门票'}」吗？核销后不可撤销。`"
                ok-text="确认核销"
                cancel-text="取消"
                @confirm="handleVerify(record)"
              >
                <a-button type="link" size="small">核销</a-button>
              </a-popconfirm>
              <a-popconfirm
                v-if="canOperate(record)"
                title="退票将整单退回并回补对应库存（该订单下全部门票需均未核销），确认退票吗？"
                ok-text="确认退票"
                cancel-text="再想想"
                :ok-button-props="{ danger: true }"
                @confirm="handleRefund(record)"
              >
                <a-button type="link" size="small" danger>退票</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
        <template #emptyText>
          <a-empty description="暂无票明细数据">
            <a-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</a-button>
          </a-empty>
        </template>
      </a-table>
    </a-card>

    <OrderItemModal v-model:open="detailOpen" :record="current" />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue';
  import { message } from 'ant-design-vue';
  import {
    CheckCircleOutlined,
    ClockCircleOutlined,
    FileTextOutlined,
    ReloadOutlined,
    RollbackOutlined,
    SearchOutlined,
  } from '@ant-design/icons-vue';
  import OrderItemModal from './Modal.vue';
  import { listOrderItems, refundOrderByItem, verifyTicket, type OrderItemQuery, type OrderItemVO } from './api';
  import { columns, STATUS_OPTIONS } from './data';
  import { listTypeOptions } from '../ticketType/api';
  import { formatSlotTime, ITEM_STATUS_MAP, maskIdCard } from '../shared/format';
  import { getErrorMessage } from '../shared/request';
  import { countBy, formatCount } from '../shared/stats';
  import WdsStatCards from '../shared/StatCards.vue';
  import '../shared/admin.css';

  defineOptions({ name: 'WdsOrderItemList' });

  const rows = ref<OrderItemVO[]>([]);
  const total = ref(0);
  const loading = ref(false);
  const detailOpen = ref(false);
  const current = ref<OrderItemVO | null>(null);
  const typeOptions = ref<{ label: string; value: string }[]>([]);

  const query = reactive<OrderItemQuery>({
    orderNo: '',
    ticketTypeId: undefined,
    visitorName: '',
    verifyCode: '',
    itemStatus: undefined,
    pageNo: 1,
    pageSize: 10,
  });

  const stats = reactive({ total: 0, pending: 0, verified: 0, refunded: 0 });

  const tableColumns = computed(() => [...columns, { title: '操作', key: 'action', width: 180, fixed: 'right' as const }]);

  const hasFilter = computed(
    () => !!(query.orderNo || query.ticketTypeId || query.visitorName || query.verifyCode || query.itemStatus)
  );

  const pagination = computed(() => ({
    current: query.pageNo,
    pageSize: query.pageSize,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (t: number) => `共 ${t} 张票`,
  }));

  const statItems = computed(() => [
    {
      key: 'total',
      label: '票明细总数',
      value: formatCount(stats.total),
      unit: '张',
      tone: 'gold',
      icon: FileTextOutlined,
      hint: '全部订单下的电子票数量',
    },
    {
      key: 'pending',
      label: '未核销',
      value: formatCount(stats.pending),
      unit: '张',
      tone: 'orange',
      icon: ClockCircleOutlined,
      hint: '已支付待入园（含待支付占位票）',
    },
    {
      key: 'verified',
      label: '已核销',
      value: formatCount(stats.verified),
      unit: '张',
      tone: 'green',
      icon: CheckCircleOutlined,
      hint: '已完成入园核销',
    },
    {
      key: 'refunded',
      label: '已退票',
      value: formatCount(stats.refunded),
      unit: '张',
      tone: 'red',
      icon: RollbackOutlined,
      hint: '整单退回并已回补库存',
    },
  ]);

  async function loadTypeOptions() {
    try {
      const list = await listTypeOptions();
      typeOptions.value = (list || []).map((item) => ({ label: item.typeName, value: item.id as string }));
    } catch (e) {
      message.error(getErrorMessage(e, '票种下拉加载失败'));
    }
  }

  async function loadStats() {
    try {
      const [all, pending, verified, refunded] = await Promise.all([
        countBy(listOrderItems, {}),
        countBy(listOrderItems, { itemStatus: '0' }),
        countBy(listOrderItems, { itemStatus: '1' }),
        countBy(listOrderItems, { itemStatus: '2' }),
      ]);
      Object.assign(stats, { total: all, pending, verified, refunded });
    } catch {
      // 统计失败不阻断列表展示
    }
  }

  async function fetchList() {
    loading.value = true;
    try {
      const res = await listOrderItems(query);
      rows.value = res.records || [];
      total.value = Number(res.total || 0);
    } catch (e) {
      message.error(getErrorMessage(e, '票明细加载失败'));
    } finally {
      loading.value = false;
    }
  }

  function refreshAll() {
    fetchList();
    loadStats();
  }

  function handleSearch() {
    query.pageNo = 1;
    fetchList();
  }

  function handleReset() {
    query.orderNo = '';
    query.ticketTypeId = undefined;
    query.visitorName = '';
    query.verifyCode = '';
    query.itemStatus = undefined;
    query.pageNo = 1;
    fetchList();
  }

  function handleTableChange(pag: any) {
    query.pageNo = pag.current;
    query.pageSize = pag.pageSize;
    fetchList();
  }

  function canOperate(record: OrderItemVO) {
    return record.itemStatus === '0' && record.orderStatus === '1';
  }

  function handleDetail(record: OrderItemVO) {
    current.value = { ...record };
    detailOpen.value = true;
  }

  async function handleVerify(record: OrderItemVO) {
    try {
      const result = await verifyTicket({ verifyCode: record.verifyCode, channel: 'BACKEND' });
      message.success(`核销成功：${result.visitorName || record.visitorName || '游客'} · ${result.typeName || record.typeName || ''}`);
      await refreshAll();
    } catch (e) {
      message.error(getErrorMessage(e, '核销失败'));
    }
  }

  async function handleRefund(record: OrderItemVO) {
    try {
      await refundOrderByItem(record.id);
      message.success('退票成功，库存已回补');
      await refreshAll();
    } catch (e) {
      message.error(getErrorMessage(e, '退票失败'));
    }
  }

  onMounted(() => {
    loadTypeOptions();
    refreshAll();
  });
</script>

<style scoped>
  .wds-code-strong {
    font-weight: 600;
    color: #173a2b;
  }

  .wds-type-name {
    font-weight: 600;
  }
</style>
