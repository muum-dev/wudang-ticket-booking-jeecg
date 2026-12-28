<template>
  <div class="wds-admin-page">
    <a-card :bordered="false" class="wds-card">
      <div class="wds-page-head">
        <div>
          <h2>分时库存</h2>
          <p>维护各票种按日期/时段的库存批次；已售与锁定数量由下单、支付、核销、退票自动维护，不可手工编辑</p>
        </div>
        <div class="wds-page-head-actions">
          <a-button @click="refreshAll">
            <ReloadOutlined />
            刷新
          </a-button>
          <a-button type="primary" @click="handleAdd">
            <PlusOutlined />
            新增库存批次
          </a-button>
        </div>
      </div>

      <WdsStatCards :items="statItems" />

      <div class="wds-filter-panel">
        <a-form layout="vertical" :model="query" @submit.prevent="handleSearch">
          <a-row :gutter="16" align="bottom">
            <a-col :xs="24" :sm="12" :lg="8" :xl="6">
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
            <a-col :xs="24" :sm="12" :lg="8" :xl="6">
              <a-form-item label="游玩日期">
                <a-range-picker v-model:value="dateRange" value-format="YYYY-MM-DD" style="width: 100%" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="4" :xl="3">
              <a-form-item label="状态">
                <a-select v-model:value="query.status" :options="STATUS_OPTIONS" placeholder="全部" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="4" :xl="3">
              <a-form-item label="余量">
                <a-checkbox v-model:checked="query.onlyAvailable" class="wds-filter-checkbox">仅看有余量</a-checkbox>
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="24" :lg="24" :xl="6" class="wds-filter-actions-col">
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
        :scroll="{ x: 1220 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'bizDate'">
            <span class="wds-mono">{{ record.bizDate }}</span>
          </template>
          <template v-else-if="column.key === 'stockMode'">
            <a-tag :color="STOCK_MODE_MAP[record.stockMode]?.color || 'default'">
              {{ record.stockMode === 'GLOBAL' ? 'GLOBAL' : 'SLOT' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'slotTime'">
            <span :class="record.stockMode === 'GLOBAL' ? 'wds-muted' : 'wds-mono'">
              {{ formatSlotTime(record) }}
            </span>
          </template>
          <template v-else-if="column.key === 'capacity'">
            <span class="wds-num">{{ formatCount(record.capacity) }}</span>
          </template>
          <template v-else-if="column.key === 'sold'">
            <span class="wds-num" :class="{ 'is-ok': Number(record.sold || 0) > 0 }">{{ formatCount(record.sold) }}</span>
          </template>
          <template v-else-if="column.key === 'locked'">
            <span class="wds-num" :class="Number(record.locked || 0) > 0 ? 'is-warn' : 'is-muted'">
              {{ formatCount(record.locked) }}
            </span>
          </template>
          <template v-else-if="column.key === 'remaining'">
            <div class="wds-remain-cell">
              <span class="wds-num" :class="remainClass(record)">{{ formatCount(remainOf(record)) }}</span>
              <span class="wds-bar" :class="barClass(record)">
                <i :style="{ width: `${remainPercent(record)}%` }"></i>
              </span>
            </div>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="slotState(record).color">{{ slotState(record).text }}</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space :size="2">
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-popconfirm
                v-if="Number(record.sold || 0) + Number(record.locked || 0) === 0"
                :title="`确定删除「${record.bizDate} ${record.typeName || ''}」库存批次吗？`"
                ok-text="删除"
                cancel-text="取消"
                :ok-button-props="{ danger: true }"
                @confirm="handleDelete(record)"
              >
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
              <a-tooltip v-else title="已有售出或锁定库存，不可删除，可停售该批次">
                <a-button type="link" size="small" disabled>删除</a-button>
              </a-tooltip>
            </a-space>
          </template>
        </template>
        <template #emptyText>
          <a-empty description="暂无库存批次">
            <a-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</a-button>
          </a-empty>
        </template>
      </a-table>
    </a-card>

    <TicketSlotModal v-model:open="modalOpen" :record="editing" @success="handleSaved" />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue';
  import { message } from 'ant-design-vue';
  import {
    AppstoreOutlined,
    DatabaseOutlined,
    PieChartOutlined,
    PlusOutlined,
    ReloadOutlined,
    SearchOutlined,
    ShoppingCartOutlined,
  } from '@ant-design/icons-vue';
  import TicketSlotModal from './Modal.vue';
  import { deleteTicketSlot, listTicketSlots, type TicketSlot, type TicketSlotQuery } from './api';
  import { columns, STATUS_OPTIONS } from './data';
  import { listTypeOptions } from '../ticketType/api';
  import { STOCK_MODE_MAP } from '../ticketType/data';
  import { formatSlotTime } from '../shared/format';
  import { getErrorMessage } from '../shared/request';
  import { fetchAllRecords, formatCount } from '../shared/stats';
  import WdsStatCards from '../shared/StatCards.vue';
  import '../shared/admin.css';

  defineOptions({ name: 'WdsTicketSlotList' });

  /** 余量紧张阈值：剩余 < 500 或剩余占比 ≤ 10% */
  const TIGHT_THRESHOLD = 500;
  const TIGHT_RATIO = 0.1;

  const rows = ref<TicketSlot[]>([]);
  const total = ref(0);
  const loading = ref(false);
  const modalOpen = ref(false);
  const editing = ref<TicketSlot | null>(null);
  const dateRange = ref<[string, string] | undefined>(undefined);
  const typeOptions = ref<{ label: string; value: string }[]>([]);

  const query = reactive<TicketSlotQuery>({
    ticketTypeId: undefined,
    status: undefined,
    onlyAvailable: false,
    pageNo: 1,
    pageSize: 10,
  });

  const stats = reactive({ batches: 0, active: 0, capacity: 0, sold: 0, locked: 0, remaining: 0, soldOut: 0, tight: 0 });

  const tableColumns = computed(() => [...columns, { title: '操作', key: 'action', width: 130, fixed: 'right' as const }]);

  const hasFilter = computed(() => !!(query.ticketTypeId || query.status || query.onlyAvailable || dateRange.value?.length));

  const pagination = computed(() => ({
    current: query.pageNo,
    pageSize: query.pageSize,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (t: number) => `共 ${t} 个库存批次`,
  }));

  const statItems = computed(() => [
    {
      key: 'batches',
      label: '总库存批次',
      value: formatCount(stats.batches),
      unit: '批',
      tone: 'green',
      icon: DatabaseOutlined,
      hint: `可售 ${stats.active} · 停售 ${stats.batches - stats.active}`,
    },
    {
      key: 'capacity',
      label: '总容量',
      value: formatCount(stats.capacity),
      unit: '张',
      tone: 'blue',
      icon: AppstoreOutlined,
      hint: `已订 ${formatCount(stats.sold + stats.locked)} 张（含锁定）`,
    },
    {
      key: 'sold',
      label: '已售数量',
      value: formatCount(stats.sold),
      unit: '张',
      tone: 'gold',
      icon: ShoppingCartOutlined,
      hint: `锁定待支付 ${formatCount(stats.locked)} 张`,
    },
    {
      key: 'remaining',
      label: '可售余量',
      value: formatCount(stats.remaining),
      unit: '张',
      tone: stats.soldOut > 0 ? 'orange' : 'green',
      icon: PieChartOutlined,
      hint: `售罄 ${stats.soldOut} 批 · 余量紧张 ${stats.tight} 批`,
    },
  ]);

  function remainOf(record: TicketSlot): number {
    if (record.remaining !== undefined && record.remaining !== null) return Math.max(0, Number(record.remaining));
    return Math.max(0, Number(record.capacity || 0) - Number(record.sold || 0) - Number(record.locked || 0));
  }

  function isTight(record: TicketSlot): boolean {
    const remain = remainOf(record);
    const capacity = Number(record.capacity || 0);
    if (remain <= 0) return false;
    return remain < TIGHT_THRESHOLD || (capacity > 0 && remain / capacity <= TIGHT_RATIO);
  }

  function remainPercent(record: TicketSlot): number {
    const capacity = Number(record.capacity || 0);
    if (capacity <= 0) return 0;
    return Math.min(100, Math.max(0, Math.round((remainOf(record) / capacity) * 100)));
  }

  function remainClass(record: TicketSlot): string {
    if (record.status !== '1') return 'is-muted';
    const remain = remainOf(record);
    if (remain <= 0) return 'is-danger';
    if (isTight(record)) return 'is-warn';
    return 'is-ok';
  }

  function barClass(record: TicketSlot): string {
    if (record.status !== '1') return 'is-off';
    if (remainOf(record) <= 0) return 'is-empty';
    if (isTight(record)) return 'is-tight';
    return '';
  }

  /** 状态语义：有余量=绿，余量紧张=橙，已售罄=红，停售=灰 */
  function slotState(record: TicketSlot): { text: string; color: string } {
    if (record.status !== '1') return { text: '停售', color: 'default' };
    if (remainOf(record) <= 0) return { text: '已售罄', color: 'red' };
    if (isTight(record)) return { text: '余量紧张', color: 'orange' };
    return { text: '可售', color: 'green' };
  }

  async function loadTypeOptions() {
    try {
      const list = await listTypeOptions();
      typeOptions.value = (list || []).map((item) => ({
        label: `${item.typeName}（${item.stockMode === 'GLOBAL' ? 'GLOBAL' : 'SLOT'}）`,
        value: item.id as string,
      }));
    } catch (e) {
      message.error(getErrorMessage(e, '票种下拉加载失败'));
    }
  }

  async function loadStats() {
    try {
      const { records } = await fetchAllRecords(listTicketSlots, {});
      const next = { batches: records.length, active: 0, capacity: 0, sold: 0, locked: 0, remaining: 0, soldOut: 0, tight: 0 };
      records.forEach((item) => {
        const remain = remainOf(item);
        next.active += item.status === '1' ? 1 : 0;
        next.capacity += Number(item.capacity || 0);
        next.sold += Number(item.sold || 0);
        next.locked += Number(item.locked || 0);
        next.remaining += remain;
        if (remain <= 0) next.soldOut += 1;
        else if (isTight(item)) next.tight += 1;
      });
      Object.assign(stats, next);
    } catch {
      // 统计失败不阻断列表展示
    }
  }

  async function fetchList() {
    loading.value = true;
    try {
      query.beginDate = dateRange.value?.[0];
      query.endDate = dateRange.value?.[1];
      const res = await listTicketSlots(query);
      rows.value = res.records || [];
      total.value = Number(res.total || 0);
    } catch (e) {
      message.error(getErrorMessage(e, '库存列表加载失败'));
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
    query.ticketTypeId = undefined;
    query.status = undefined;
    query.onlyAvailable = false;
    dateRange.value = undefined;
    query.pageNo = 1;
    fetchList();
  }

  function handleTableChange(pag: any) {
    query.pageNo = pag.current;
    query.pageSize = pag.pageSize;
    fetchList();
  }

  function handleAdd() {
    editing.value = null;
    modalOpen.value = true;
  }

  function handleEdit(record: TicketSlot) {
    editing.value = { ...record };
    modalOpen.value = true;
  }

  async function handleDelete(record: TicketSlot) {
    try {
      await deleteTicketSlot(record.id as string);
      message.success('删除成功');
      if (rows.value.length === 1 && (query.pageNo || 1) > 1) {
        query.pageNo = (query.pageNo || 1) - 1;
      }
      await refreshAll();
    } catch (e) {
      message.error(getErrorMessage(e, '删除失败'));
    }
  }

  function handleSaved() {
    refreshAll();
  }

  onMounted(() => {
    loadTypeOptions();
    refreshAll();
  });
</script>

<style scoped>
  .wds-filter-checkbox {
    height: 32px;
    line-height: 32px;
  }
</style>
