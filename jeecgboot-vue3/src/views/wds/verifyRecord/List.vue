<template>
  <div class="wds-admin-page">
    <a-card :bordered="false" class="wds-card">
      <div class="wds-page-head">
        <div>
          <h2>核销记录</h2>
          <p>核销记录只增不改：每条记录唯一关联一张票明细，用于入园审计与对账</p>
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
              <a-form-item label="核销码">
                <a-input v-model:value="query.verifyCode" placeholder="请输入核销码" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="5">
              <a-form-item label="订单号">
                <a-input v-model:value="query.orderNo" placeholder="请输入订单号" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="游客">
                <a-input v-model:value="query.visitorName" placeholder="游客姓名" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="核销渠道">
                <a-select v-model:value="query.verifyChannel" :options="CHANNEL_FILTER_OPTIONS" placeholder="全部" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="6">
              <a-form-item label="核销日期">
                <a-range-picker v-model:value="dateRange" value-format="YYYY-MM-DD" style="width: 100%" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="24" class="wds-filter-actions-col">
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
        :scroll="{ x: 1320 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'verifyCode'">
            <span class="wds-mono wds-code-strong">{{ record.verifyCode || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'orderNo'">
            <span class="wds-mono">{{ record.orderNo || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'visitorName'">
            <span class="wds-visitor-name">{{ record.visitorName || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'typeName'">
            {{ record.typeName || '-' }}
          </template>
          <template v-else-if="column.key === 'verifyChannel'">
            <a-tag :color="CHANNEL_MAP[record.verifyChannel || '']?.color || 'default'">
              {{ CHANNEL_MAP[record.verifyChannel || '']?.text || record.verifyChannel || '-' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'verifyBy'">
            <a-tag v-if="record.verifyBy === 'system'" color="default">system（匿名核销）</a-tag>
            <span v-else>{{ record.verifyBy || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'verifyTime'">
            <span class="wds-verified-at">{{ record.verifyTime || '-' }}</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-button type="link" size="small" @click="handleDetail(record)">详情</a-button>
          </template>
        </template>
        <template #emptyText>
          <a-empty description="暂无核销记录">
            <a-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</a-button>
          </a-empty>
        </template>
      </a-table>
    </a-card>

    <VerifyRecordModal v-model:open="detailOpen" :record="current" />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue';
  import dayjs from 'dayjs';
  import { message } from 'ant-design-vue';
  import {
    ClockCircleOutlined,
    DesktopOutlined,
    HistoryOutlined,
    MobileOutlined,
    ReloadOutlined,
    ScanOutlined,
    SearchOutlined,
  } from '@ant-design/icons-vue';
  import VerifyRecordModal from './Modal.vue';
  import { listVerifyRecords, type VerifyRecord, type VerifyRecordQuery } from './api';
  import { CHANNEL_FILTER_OPTIONS, columns } from './data';
  import { CHANNEL_MAP } from '../shared/format';
  import { getErrorMessage } from '../shared/request';
  import { countBy, formatCount } from '../shared/stats';
  import WdsStatCards from '../shared/StatCards.vue';
  import '../shared/admin.css';

  defineOptions({ name: 'WdsVerifyRecordList' });

  const rows = ref<VerifyRecord[]>([]);
  const total = ref(0);
  const loading = ref(false);
  const dateRange = ref<[string, string] | undefined>(undefined);
  const detailOpen = ref(false);
  const current = ref<VerifyRecord | null>(null);

  const query = reactive<VerifyRecordQuery>({
    verifyCode: '',
    orderNo: '',
    visitorName: '',
    verifyChannel: undefined,
    pageNo: 1,
    pageSize: 10,
  });

  const stats = reactive({ total: 0, today: 0, gate: 0, handheld: 0, backend: 0 });

  const tableColumns = computed(() => [...columns, { title: '操作', key: 'action', width: 90, fixed: 'right' as const }]);

  const hasFilter = computed(
    () => !!(query.verifyCode || query.orderNo || query.visitorName || query.verifyChannel || dateRange.value?.length)
  );

  const pagination = computed(() => ({
    current: query.pageNo,
    pageSize: query.pageSize,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (t: number) => `共 ${t} 条记录`,
  }));

  const statItems = computed(() => [
    {
      key: 'total',
      label: '核销记录总数',
      value: formatCount(stats.total),
      unit: '条',
      tone: 'gold',
      icon: HistoryOutlined,
      hint: '一票一记录，只增不改',
    },
    {
      key: 'today',
      label: '今日核销',
      value: formatCount(stats.today),
      unit: '条',
      tone: 'blue',
      icon: ClockCircleOutlined,
      hint: `${dayjs().format('YYYY-MM-DD')} 当日`,
    },
    {
      key: 'gate',
      label: '闸机 GATE',
      value: formatCount(stats.gate),
      unit: '条',
      tone: 'cyan',
      icon: ScanOutlined,
      hint: '闸机通道核销',
    },
    {
      key: 'handheld',
      label: '手持机 HANDHELD',
      value: formatCount(stats.handheld),
      unit: '条',
      tone: 'purple',
      icon: MobileOutlined,
      hint: '移动手持设备核销',
    },
    {
      key: 'backend',
      label: '后台 BACKEND',
      value: formatCount(stats.backend),
      unit: '条',
      tone: 'green',
      icon: DesktopOutlined,
      hint: '后台管理端核销',
    },
  ]);

  async function loadStats() {
    try {
      const today = dayjs().format('YYYY-MM-DD');
      const [all, todayCount, gate, handheld, backend] = await Promise.all([
        countBy(listVerifyRecords, {}),
        countBy(listVerifyRecords, { beginTime: `${today} 00:00:00`, endTime: `${today} 23:59:59` }),
        countBy(listVerifyRecords, { verifyChannel: 'GATE' }),
        countBy(listVerifyRecords, { verifyChannel: 'HANDHELD' }),
        countBy(listVerifyRecords, { verifyChannel: 'BACKEND' }),
      ]);
      Object.assign(stats, { total: all, today: todayCount, gate, handheld, backend });
    } catch {
      // 统计失败不阻断列表展示
    }
  }

  async function fetchList() {
    loading.value = true;
    try {
      query.beginTime = dateRange.value ? `${dateRange.value[0]} 00:00:00` : undefined;
      query.endTime = dateRange.value ? `${dateRange.value[1]} 23:59:59` : undefined;
      const res = await listVerifyRecords(query);
      rows.value = res.records || [];
      total.value = Number(res.total || 0);
    } catch (e) {
      message.error(getErrorMessage(e, '核销记录加载失败'));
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
    query.verifyCode = '';
    query.orderNo = '';
    query.visitorName = '';
    query.verifyChannel = undefined;
    dateRange.value = undefined;
    query.pageNo = 1;
    fetchList();
  }

  function handleTableChange(pag: any) {
    query.pageNo = pag.current;
    query.pageSize = pag.pageSize;
    fetchList();
  }

  function handleDetail(record: VerifyRecord) {
    current.value = { ...record };
    detailOpen.value = true;
  }

  onMounted(refreshAll);
</script>

<style scoped>
  .wds-code-strong {
    font-weight: 600;
    color: #173a2b;
  }

  .wds-visitor-name {
    font-weight: 600;
  }
</style>
