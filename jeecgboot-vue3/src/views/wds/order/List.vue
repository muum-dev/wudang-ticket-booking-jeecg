<template>
  <div class="wds-admin-page">
    <a-card :bordered="false" class="wds-card">
      <div class="wds-page-head">
        <div>
          <h2>订单管理</h2>
          <p>主子表订单视图：点击任意订单行即可展开查看票明细（票种、游客、脱敏证件号、核销码、票状态）；点击上方状态卡可快速筛选</p>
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
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="联系人">
                <a-input v-model:value="query.contactName" placeholder="联系人姓名" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="手机号">
                <a-input v-model:value="query.contactPhone" placeholder="11 位手机号" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="3">
              <a-form-item label="订单状态">
                <a-select v-model:value="query.orderStatus" :options="STATUS_OPTIONS" placeholder="全部" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="下单日期">
                <a-range-picker v-model:value="dateRange" value-format="YYYY-MM-DD" style="width: 100%" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4" class="wds-filter-actions-col">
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

      <a-alert
        class="wds-expand-tip"
        type="info"
        show-icon
        message="点击订单行可展开/收起票明细；点击操作列按钮不会误触发展开。退票为整单退票，需全部票明细均未核销。"
      />

      <a-table
        :columns="tableColumns"
        :data-source="rows"
        :loading="loading"
        :pagination="pagination"
        :expanded-row-keys="expandedKeys"
        :expand-row-by-click="true"
        row-key="id"
        :scroll="{ x: 1420 }"
        @expanded-rows-change="handleExpandedRowsChange"
        @change="handleTableChange"
      >
        <template #expandedRowRender="{ record }">
          <div class="wds-expanded">
            <div class="wds-expanded-title">
              <span>票明细</span>
              <span class="wds-expanded-sub">订单 {{ record.orderNo }} · 共 {{ record.orderItems?.length || 0 }} 张</span>
            </div>
            <a-table
              :columns="orderItemColumns"
              :data-source="record.orderItems || []"
              :pagination="false"
              row-key="id"
              size="small"
              :scroll="{ x: 1100 }"
            >
              <template #bodyCell="{ column: itemColumn, record: item }">
                <template v-if="itemColumn.key === 'visitorName'">
                  <span class="wds-visitor-name">{{ item.visitorName || '-' }}</span>
                </template>
                <template v-else-if="itemColumn.key === 'visitorIdCard'">
                  <span class="wds-mono">{{ maskIdCard(item.visitorIdCard) }}</span>
                </template>
                <template v-else-if="itemColumn.key === 'verifyCode'">
                  <span class="wds-mono wds-code-strong">{{ item.verifyCode }}</span>
                </template>
                <template v-else-if="itemColumn.key === 'slotTime'">
                  {{
                    formatSlotTime({
                      stockMode: item.stockMode,
                      startTime: item.startTime,
                      endTime: item.endTime,
                    })
                  }}
                </template>
                <template v-else-if="itemColumn.key === 'itemStatus'">
                  <a-tag :color="ITEM_STATUS_MAP[item.itemStatus]?.color || 'default'">
                    {{ ITEM_STATUS_MAP[item.itemStatus]?.text || '未知' }}
                  </a-tag>
                </template>
                <template v-else-if="itemColumn.key === 'verifyTime'">
                  <span v-if="item.verifyTime" class="wds-verified-at">{{ item.verifyTime }}</span>
                  <span v-else class="wds-muted">-</span>
                </template>
              </template>
              <template #emptyText>
                <a-empty description="该订单暂无票明细" />
              </template>
            </a-table>
          </div>
        </template>

        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'orderNo'">
            <span class="wds-mono wds-code-strong">{{ record.orderNo }}</span>
          </template>
          <template v-else-if="column.key === 'contactName'">
            {{ record.contactName || '-' }}
          </template>
          <template v-else-if="column.key === 'contactPhone'">
            <span class="wds-mono">{{ record.contactPhone || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'itemCount'">
            <span class="wds-count-pill">{{ record.orderItems?.length || 0 }} 张</span>
          </template>
          <template v-else-if="column.key === 'totalAmount'">
            <span class="wds-amount">¥{{ formatMoney(record.totalAmount) }}</span>
          </template>
          <template v-else-if="column.key === 'payAmount'">
            <span class="wds-amount" :class="{ 'is-pay': Number(record.payAmount || 0) > 0 }">¥{{ formatMoney(record.payAmount) }}</span>
          </template>
          <template v-else-if="column.key === 'orderStatus'">
            <a-tag :color="ORDER_STATUS_MAP[record.orderStatus]?.color || 'default'">
              {{ ORDER_STATUS_MAP[record.orderStatus]?.text || '未知' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'createTime'">
            <span class="wds-time">{{ record.createTime || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'payTime'">
            <span v-if="record.payTime" class="wds-time">{{ record.payTime }}</span>
            <span v-else class="wds-muted">-</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <div class="wds-row-actions" @click.stop>
              <a-space :size="2" wrap>
                <a-button type="link" size="small" @click="handleDetail(record)">详情</a-button>

                <a-popconfirm
                  v-if="record.orderStatus === '0'"
                  :title="`确认支付订单 ¥${formatMoney(record.totalAmount)} 吗？支付后锁定库存将转为已售。`"
                  ok-text="确认支付"
                  cancel-text="取消"
                  @confirm="handlePay(record)"
                >
                  <a-button type="link" size="small">支付</a-button>
                </a-popconfirm>

                <a-popconfirm
                  v-if="record.orderStatus === '0'"
                  title="确认取消该订单吗？已锁定的库存会立即释放。"
                  ok-text="确认取消"
                  cancel-text="再想想"
                  :ok-button-props="{ danger: true }"
                  @confirm="handleCancel(record)"
                >
                  <a-button type="link" size="small" danger>取消</a-button>
                </a-popconfirm>

                <a-popconfirm
                  v-if="record.orderStatus === '1' && (record.orderItems?.length || 0) > 0"
                  title="退票将整单退回并回补对应库存，确认退票吗？"
                  ok-text="确认退票"
                  cancel-text="再想想"
                  :ok-button-props="{ danger: true }"
                  @confirm="handleRefund(record)"
                >
                  <a-button type="link" size="small" danger>退票</a-button>
                </a-popconfirm>

                <a-popconfirm
                  v-if="record.orderStatus === '3' || record.orderStatus === '4'"
                  title="确定删除该订单吗？订单及票明细将被逻辑删除（不可恢复）。"
                  ok-text="删除"
                  cancel-text="取消"
                  :ok-button-props="{ danger: true }"
                  @confirm="handleDelete(record)"
                >
                  <a-button type="link" size="small" danger>删除</a-button>
                </a-popconfirm>
              </a-space>
            </div>
          </template>
        </template>

        <template #emptyText>
          <a-empty description="暂无订单数据">
            <a-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</a-button>
          </a-empty>
        </template>
      </a-table>
    </a-card>

    <OrderModal v-model:open="detailOpen" :record="detailRecord" />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue';
  import { message } from 'ant-design-vue';
  import {
    CheckCircleOutlined,
    ClockCircleOutlined,
    DollarOutlined,
    FileTextOutlined,
    ReloadOutlined,
    RollbackOutlined,
    SearchOutlined,
    StopOutlined,
  } from '@ant-design/icons-vue';
  import OrderModal from './Modal.vue';
  import { cancelOrder, deleteOrder, getOrder, listOrders, payOrder, type Order, type OrderQuery } from './api';
  import { columns, orderItemColumns, STATUS_OPTIONS } from './data';
  import { refundOrderByItem } from '../orderItem/api';
  import { formatMoney, formatSlotTime, ITEM_STATUS_MAP, maskIdCard, ORDER_STATUS_MAP } from '../shared/format';
  import { getErrorMessage } from '../shared/request';
  import { countBy } from '../shared/stats';
  import WdsStatCards from '../shared/StatCards.vue';
  import '../shared/admin.css';

  defineOptions({ name: 'WdsOrderList' });

  const rows = ref<Order[]>([]);
  const total = ref(0);
  const loading = ref(false);
  const dateRange = ref<[string, string] | undefined>(undefined);
  const expandedKeys = ref<string[]>([]);
  const detailOpen = ref(false);
  const detailRecord = ref<Order | null>(null);

  const query = reactive<OrderQuery>({
    orderNo: '',
    contactName: '',
    contactPhone: '',
    orderStatus: undefined,
    pageNo: 1,
    pageSize: 10,
  });

  const stats = reactive({ total: 0, pending: 0, paid: 0, verified: 0, refunded: 0, cancelled: 0 });

  const tableColumns = computed(() => [...columns, { title: '操作', key: 'action', width: 250, fixed: 'right' as const }]);

  const hasFilter = computed(
    () => !!(query.orderNo || query.contactName || query.contactPhone || query.orderStatus || dateRange.value?.length)
  );

  const pagination = computed(() => ({
    current: query.pageNo,
    pageSize: query.pageSize,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (t: number) => `共 ${t} 笔订单`,
  }));

  /** 点击状态卡快速筛选：再次点击已选状态则取消筛选 */
  function applyStatus(status?: string) {
    query.orderStatus = query.orderStatus === status ? undefined : status;
    query.pageNo = 1;
    fetchList();
  }

  const statItems = computed(() => [
    {
      key: 'all',
      label: '订单总数',
      value: stats.total,
      unit: '笔',
      tone: 'gold',
      icon: FileTextOutlined,
      hint: `已取消 ${stats.cancelled} 笔`,
      active: !query.orderStatus,
      onClick: () => applyStatus(undefined),
    },
    {
      key: '0',
      label: '待支付',
      value: stats.pending,
      unit: '笔',
      tone: 'orange',
      icon: ClockCircleOutlined,
      hint: '已锁定库存，等待支付',
      active: query.orderStatus === '0',
      onClick: () => applyStatus('0'),
    },
    {
      key: '1',
      label: '已支付',
      value: stats.paid,
      unit: '笔',
      tone: 'blue',
      icon: DollarOutlined,
      hint: '已出票，待入园核销',
      active: query.orderStatus === '1',
      onClick: () => applyStatus('1'),
    },
    {
      key: '2',
      label: '已核销',
      value: stats.verified,
      unit: '笔',
      tone: 'green',
      icon: CheckCircleOutlined,
      hint: '全部票已核销完成',
      active: query.orderStatus === '2',
      onClick: () => applyStatus('2'),
    },
    {
      key: '3',
      label: '已退票',
      value: stats.refunded,
      unit: '笔',
      tone: 'red',
      icon: RollbackOutlined,
      hint: '库存已回补',
      active: query.orderStatus === '3',
      onClick: () => applyStatus('3'),
    },
    {
      key: '4',
      label: '已取消',
      value: stats.cancelled,
      unit: '笔',
      tone: 'gray',
      icon: StopOutlined,
      hint: '锁定库存已释放',
      active: query.orderStatus === '4',
      onClick: () => applyStatus('4'),
    },
  ]);

  async function loadStats() {
    try {
      const [all, pending, paid, verified, refunded, cancelled] = await Promise.all([
        countBy(listOrders, {}),
        countBy(listOrders, { orderStatus: '0' }),
        countBy(listOrders, { orderStatus: '1' }),
        countBy(listOrders, { orderStatus: '2' }),
        countBy(listOrders, { orderStatus: '3' }),
        countBy(listOrders, { orderStatus: '4' }),
      ]);
      Object.assign(stats, { total: all, pending, paid, verified, refunded, cancelled });
    } catch {
      // 统计失败不阻断列表展示
    }
  }

  /**
   * 票明细展开受控于 expandedRowKeys：
   * ant-design-vue 4 的 a-table 不再接收 expandable 对象，必须平铺传 expanded-row-keys / expand-row-by-click。
   * 整行点击由 expandRowByClick 触发 onTriggerExpand，再经 expandedRowsChange 回写；操作列容器已 @click.stop 防止误触。
   */
  function handleExpandedRowsChange(keys: (string | number)[]) {
    expandedKeys.value = keys.map((key) => String(key));
  }

  async function fetchList() {
    loading.value = true;
    try {
      query.beginTime = dateRange.value ? `${dateRange.value[0]} 00:00:00` : undefined;
      query.endTime = dateRange.value ? `${dateRange.value[1]} 23:59:59` : undefined;
      const res = await listOrders(query);
      rows.value = res.records || [];
      total.value = Number(res.total || 0);
      // 分页/筛选后清理已不存在行号的展开态
      const ids = new Set(rows.value.map((item) => item.id));
      expandedKeys.value = expandedKeys.value.filter((key) => ids.has(key));
    } catch (e) {
      message.error(getErrorMessage(e, '订单列表加载失败'));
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
    query.contactName = '';
    query.contactPhone = '';
    query.orderStatus = undefined;
    dateRange.value = undefined;
    query.pageNo = 1;
    fetchList();
  }

  function handleTableChange(pag: any) {
    query.pageNo = pag.current;
    query.pageSize = pag.pageSize;
    fetchList();
  }

  async function handleDetail(record: Order) {
    detailRecord.value = record;
    detailOpen.value = true;
    try {
      detailRecord.value = await getOrder(record.id);
    } catch (e) {
      message.error(getErrorMessage(e, '订单详情加载失败'));
    }
  }

  async function handlePay(record: Order) {
    try {
      const paid = await payOrder(record.id);
      message.success('支付成功，电子票已生成');
      if (detailOpen.value && detailRecord.value?.id === paid.id) {
        detailRecord.value = paid;
      }
      await refreshAll();
    } catch (e) {
      message.error(getErrorMessage(e, '支付失败'));
    }
  }

  async function handleCancel(record: Order) {
    try {
      const cancelled = await cancelOrder(record.id);
      message.success('订单已取消，锁定库存已释放');
      if (detailOpen.value && detailRecord.value?.id === cancelled.id) {
        detailRecord.value = cancelled;
      }
      await refreshAll();
    } catch (e) {
      message.error(getErrorMessage(e, '取消订单失败'));
    }
  }

  async function handleRefund(record: Order) {
    const itemId = record.orderItems?.[0]?.id;
    if (!itemId) {
      message.warning('订单没有票明细，无法退票');
      return;
    }
    try {
      const refunded = await refundOrderByItem(itemId);
      message.success('退票成功，库存已回补');
      if (detailOpen.value && detailRecord.value?.id === refunded.id) {
        detailRecord.value = refunded;
      }
      await refreshAll();
    } catch (e) {
      message.error(getErrorMessage(e, '退票失败'));
    }
  }

  async function handleDelete(record: Order) {
    try {
      await deleteOrder(record.id);
      message.success('订单已删除');
      if (detailRecord.value?.id === record.id) {
        detailOpen.value = false;
        detailRecord.value = null;
      }
      if (rows.value.length === 1 && (query.pageNo || 1) > 1) {
        query.pageNo = (query.pageNo || 1) - 1;
      }
      await refreshAll();
    } catch (e) {
      message.error(getErrorMessage(e, '删除订单失败'));
    }
  }

  onMounted(refreshAll);
</script>

<style scoped>
  .wds-expand-tip {
    margin-bottom: 14px;
    border-radius: 10px;
  }

  .wds-code-strong {
    font-weight: 600;
    color: #173a2b;
  }

  .wds-visitor-name {
    font-weight: 600;
  }

  .wds-time {
    font-size: 12.5px;
    color: rgba(23, 37, 31, 0.72);
  }

  :deep(.ant-table-tbody > tr) {
    cursor: pointer;
  }
</style>
