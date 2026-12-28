<template>
  <div class="wds-admin-page">
    <a-card :bordered="false" class="wds-card">
      <div class="wds-page-head">
        <div>
          <h2>景点管理</h2>
          <p>维护武当山各景点基础信息、开放时间与日最大承载量；停用后的景点不再对游客端开放预约</p>
        </div>
        <div class="wds-page-head-actions">
          <a-button type="primary" @click="handleAdd">
            <PlusOutlined />
            新增景点
          </a-button>
        </div>
      </div>

      <WdsStatCards :items="statItems" />

      <div class="wds-filter-panel">
        <a-form layout="vertical" :model="query" @submit.prevent="handleSearch">
          <a-row :gutter="16" align="bottom">
            <a-col :xs="24" :sm="12" :lg="8" :xl="6">
              <a-form-item label="景点名称">
                <a-input v-model:value="query.scenicName" placeholder="请输入景点名称" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="6">
              <a-form-item label="景点编码">
                <a-input v-model:value="query.scenicCode" placeholder="如 JINDING" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="5">
              <a-form-item label="状态">
                <a-select v-model:value="query.status" :options="STATUS_OPTIONS" placeholder="全部" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="24" :xl="7" class="wds-filter-actions-col">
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
        :scroll="{ x: 960 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'scenicName'">
            <div class="wds-scenic-name">
              <span class="wds-scenic-dot"></span>
              <span class="wds-name-ellipsis" :title="record.scenicName">{{ record.scenicName }}</span>
            </div>
          </template>
          <template v-else-if="column.key === 'scenicCode'">
            <span class="wds-mono">{{ record.scenicCode }}</span>
          </template>
          <template v-else-if="column.key === 'openTime'">
            <span class="wds-mono">
              {{ (record.openTime || '--').slice(0, 5) }} - {{ (record.closeTime || '--').slice(0, 5) }}
            </span>
          </template>
          <template v-else-if="column.key === 'dailyCapacity'">
            <span class="wds-num">{{ formatCount(record.dailyCapacity) }}</span>
            <span class="wds-unit">人</span>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="ENABLE_MAP[record.status]?.color || 'default'">
              {{ ENABLE_MAP[record.status]?.text || '未知' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space :size="2">
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-popconfirm
                :title="`确定删除景点「${record.scenicName}」吗？该操作不可恢复。`"
                ok-text="删除"
                cancel-text="取消"
                :ok-button-props="{ danger: true }"
                @confirm="handleDelete(record)"
              >
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
        <template #emptyText>
          <a-empty description="暂无景点数据">
            <a-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</a-button>
          </a-empty>
        </template>
      </a-table>
    </a-card>

    <ScenicModal v-model:open="modalOpen" :record="editing" @success="handleSaved" />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue';
  import { message } from 'ant-design-vue';
  import {
    BarChartOutlined,
    CheckCircleOutlined,
    EnvironmentOutlined,
    PlusOutlined,
    ReloadOutlined,
    SearchOutlined,
    TeamOutlined,
  } from '@ant-design/icons-vue';
  import ScenicModal from './Modal.vue';
  import { deleteScenic, listScenics, type Scenic, type ScenicQuery } from './api';
  import { columns, STATUS_OPTIONS } from './data';
  import { ENABLE_MAP } from '../shared/format';
  import { getErrorMessage } from '../shared/request';
  import { fetchAllRecords, formatCount } from '../shared/stats';
  import WdsStatCards from '../shared/StatCards.vue';
  import '../shared/admin.css';

  defineOptions({ name: 'WdsScenicList' });

  const rows = ref<Scenic[]>([]);
  const total = ref(0);
  const loading = ref(false);
  const modalOpen = ref(false);
  const editing = ref<Scenic | null>(null);

  const query = reactive<ScenicQuery>({
    scenicName: '',
    scenicCode: '',
    status: undefined,
    pageNo: 1,
    pageSize: 10,
  });

  const stats = reactive({ total: 0, enabled: 0, disabled: 0, capacitySum: 0 });

  const tableColumns = computed(() => [...columns, { title: '操作', key: 'action', width: 140, fixed: 'right' as const }]);

  const hasFilter = computed(() => !!(query.scenicName || query.scenicCode || query.status));

  const pagination = computed(() => ({
    current: query.pageNo,
    pageSize: query.pageSize,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (t: number) => `共 ${t} 个景点`,
  }));

  const statItems = computed(() => [
    {
      key: 'total',
      label: '景点总数',
      value: stats.total,
      unit: '个',
      tone: 'green',
      icon: EnvironmentOutlined,
      hint: `启用 ${stats.enabled} · 停用 ${stats.disabled}`,
    },
    {
      key: 'enabled',
      label: '启用中景点',
      value: stats.enabled,
      unit: '个',
      tone: 'cyan',
      icon: CheckCircleOutlined,
      hint: '对游客端开放预约',
    },
    {
      key: 'capacity',
      label: '日承载量合计',
      value: formatCount(stats.capacitySum),
      unit: '人',
      tone: 'gold',
      icon: TeamOutlined,
      hint: '全部景点日最大承载量之和',
    },
    {
      key: 'avg',
      label: '平均日承载量',
      value: formatCount(Math.round(stats.capacitySum / Math.max(stats.total, 1))),
      unit: '人',
      tone: 'purple',
      icon: BarChartOutlined,
      hint: '按全部景点计算',
    },
  ]);

  async function loadStats() {
    try {
      const { records } = await fetchAllRecords(listScenics, {});
      const enabled = records.filter((item) => item.status === '1').length;
      stats.total = records.length;
      stats.enabled = enabled;
      stats.disabled = records.length - enabled;
      stats.capacitySum = records.reduce((sum, item) => sum + Number(item.dailyCapacity || 0), 0);
    } catch {
      // 统计失败不阻断列表展示，下次刷新会重试
    }
  }

  async function fetchList() {
    loading.value = true;
    try {
      const res = await listScenics(query);
      rows.value = res.records || [];
      total.value = Number(res.total || 0);
    } catch (e) {
      message.error(getErrorMessage(e, '景点列表加载失败'));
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
    query.scenicName = '';
    query.scenicCode = '';
    query.status = undefined;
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

  function handleEdit(record: Scenic) {
    editing.value = { ...record };
    modalOpen.value = true;
  }

  async function handleDelete(record: Scenic) {
    try {
      await deleteScenic(record.id as string);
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

  onMounted(refreshAll);
</script>

<style scoped>
  .wds-scenic-name {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
  }

  .wds-scenic-dot {
    flex: none;
    width: 8px;
    height: 8px;
    background: linear-gradient(135deg, #2f9e6e, #0f5132);
    border-radius: 50%;
  }

  .wds-name-ellipsis {
    overflow: hidden;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
</style>
