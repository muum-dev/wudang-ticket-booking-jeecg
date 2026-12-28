<template>
  <div class="wds-admin-page">
    <a-card :bordered="false" class="wds-card">
      <div class="wds-page-head">
        <div>
          <h2>票种管理</h2>
          <p>配置景点下的门票票种、票价、实名要求与库存模式（SLOT 按场次 / GLOBAL 全场通用）</p>
        </div>
        <div class="wds-page-head-actions">
          <a-button type="primary" @click="handleAdd">
            <PlusOutlined />
            新增票种
          </a-button>
        </div>
      </div>

      <WdsStatCards :items="statItems" />

      <div class="wds-filter-panel">
        <a-form layout="vertical" :model="query" @submit.prevent="handleSearch">
          <a-row :gutter="16" align="bottom">
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="票种分类">
                <a-select v-model:value="query.categoryName" :options="CATEGORY_OPTIONS" placeholder="全部分类" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="套餐名称">
                <a-input v-model:value="query.typeName" placeholder="请输入套餐名称" allow-clear @press-enter="handleSearch" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="4">
              <a-form-item label="库存模式">
                <a-select v-model:value="query.stockMode" :options="STOCK_MODE_OPTIONS" placeholder="全部" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="8" :xl="3">
              <a-form-item label="状态">
                <a-select v-model:value="query.status" :options="STATUS_OPTIONS" placeholder="全部" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :lg="16" :xl="9" class="wds-filter-actions-col">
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
        :scroll="{ x: 1120 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'categoryName'">
            <a-tag color="red">{{ record.categoryName || '未分类' }}</a-tag>
          </template>
          <template v-else-if="column.key === 'includeJinding'">
            <a-tag :color="record.includeJinding === '1' ? 'blue' : 'default'">
              {{ record.includeJinding === '1' ? '含金顶' : '不含金顶' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'advanceDays'">
            <span v-if="Number(record.advanceDays || 0) > 0">提前{{ record.advanceDays }}天</span>
            <span v-else class="wds-muted">当日可订</span>
          </template>
          <template v-else-if="column.key === 'typeName'">
            <span class="wds-type-name" :title="record.typeName">{{ record.typeName }}</span>
          </template>
          <template v-else-if="column.key === 'typeCode'">
            <span class="wds-mono">{{ record.typeCode }}</span>
          </template>
          <template v-else-if="column.key === 'price'">
            <span class="wds-price">¥{{ formatMoney(record.price) }}</span>
          </template>
          <template v-else-if="column.key === 'needRealname'">
            <a-tag :color="record.needRealname === '1' ? 'gold' : 'default'">
              {{ record.needRealname === '1' ? '需实名' : '免实名' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'stockMode'">
            <a-tag :color="STOCK_MODE_MAP[record.stockMode]?.color || 'default'">
              {{ STOCK_MODE_MAP[record.stockMode]?.text || record.stockMode || '-' }}
            </a-tag>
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
                :title="`确定删除票种「${record.typeName}」吗？已生成库存批次或已被订单引用的票种需先清理关联数据。`"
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
          <a-empty description="暂无票种数据">
            <a-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</a-button>
          </a-empty>
        </template>
      </a-table>
    </a-card>

    <TicketTypeModal v-model:open="modalOpen" :record="editing" @success="handleSaved" />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue';
  import { message } from 'ant-design-vue';
  import {
    CheckCircleOutlined,
    GlobalOutlined,
    IdcardOutlined,
    PlusOutlined,
    ReloadOutlined,
    SearchOutlined,
    TagsOutlined,
  } from '@ant-design/icons-vue';
  import TicketTypeModal from './Modal.vue';
  import { deleteTicketType, listTicketTypes, type TicketType, type TicketTypeQuery } from './api';
  import { CATEGORY_OPTIONS, columns, STOCK_MODE_MAP, STOCK_MODE_OPTIONS, STATUS_OPTIONS } from './data';
  import { listScenics } from '../scenic/api';
  import { ENABLE_MAP, formatMoney } from '../shared/format';
  import { getErrorMessage } from '../shared/request';
  import { fetchAllRecords } from '../shared/stats';
  import WdsStatCards from '../shared/StatCards.vue';
  import '../shared/admin.css';

  defineOptions({ name: 'WdsTicketTypeList' });

  const rows = ref<TicketType[]>([]);
  const total = ref(0);
  const loading = ref(false);
  const modalOpen = ref(false);
  const editing = ref<TicketType | null>(null);
  const scenicOptions = ref<{ label: string; value: string }[]>([]);

  const query = reactive<TicketTypeQuery>({
    categoryName: undefined,
    typeName: '',
    stockMode: undefined,
    status: undefined,
    pageNo: 1,
    pageSize: 20,
  });

  const stats = reactive({ total: 0, enabled: 0, slot: 0, global: 0, realname: 0 });

  const tableColumns = computed(() => [...columns, { title: '操作', key: 'action', width: 140, fixed: 'right' as const }]);

  const hasFilter = computed(() => !!(query.categoryName || query.typeName || query.stockMode || query.status));

  const pagination = computed(() => ({
    current: query.pageNo,
    pageSize: query.pageSize,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (t: number) => `共 ${t} 个票种`,
  }));

  const statItems = computed(() => [
    {
      key: 'total',
      label: '票种总数',
      value: stats.total,
      unit: '个',
      tone: 'green',
      icon: TagsOutlined,
      hint: `启用 ${stats.enabled} · 停用 ${stats.total - stats.enabled}`,
    },
    {
      key: 'slot',
      label: '按场次 SLOT',
      value: stats.slot,
      unit: '个',
      tone: 'blue',
      icon: IdcardOutlined,
      hint: '需按日期与时段限量预约',
    },
    {
      key: 'global',
      label: '全场通用 GLOBAL',
      value: stats.global,
      unit: '个',
      tone: 'purple',
      icon: GlobalOutlined,
      hint: '不绑定入园时段',
    },
    {
      key: 'realname',
      label: '需实名票种',
      value: stats.realname,
      unit: '个',
      tone: 'gold',
      icon: CheckCircleOutlined,
      hint: '下单时须填写游客证件号',
    },
  ]);

  async function loadScenicOptions() {
    try {
      // 一次性拉全量景点：票种新增/编辑时选择所属景点（仅启用）
      const { records } = await fetchAllRecords(listScenics, {});
      scenicOptions.value = records
        .filter((item) => item.status === '1')
        .map((item) => ({ label: item.scenicName, value: item.id as string }));
    } catch (e) {
      message.error(getErrorMessage(e, '景点下拉加载失败'));
    }
  }

  async function loadStats() {
    try {
      const { records } = await fetchAllRecords(listTicketTypes, {});
      stats.total = records.length;
      stats.enabled = records.filter((item) => item.status === '1').length;
      stats.slot = records.filter((item) => item.stockMode === 'SLOT').length;
      stats.global = records.filter((item) => item.stockMode === 'GLOBAL').length;
      stats.realname = records.filter((item) => item.needRealname === '1').length;
    } catch {
      // 统计失败不阻断列表展示
    }
  }

  async function fetchList() {
    loading.value = true;
    try {
      const res = await listTicketTypes(query);
      rows.value = res.records || [];
      total.value = Number(res.total || 0);
    } catch (e) {
      message.error(getErrorMessage(e, '票种列表加载失败'));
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
    query.scenicId = undefined;
    query.categoryName = undefined;
    query.typeName = '';
    query.stockMode = undefined;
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

  function handleEdit(record: TicketType) {
    editing.value = { ...record };
    modalOpen.value = true;
  }

  async function handleDelete(record: TicketType) {
    try {
      await deleteTicketType(record.id as string);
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
    loadScenicOptions();
    refreshAll();
  }

  onMounted(() => {
    loadScenicOptions();
    refreshAll();
  });
</script>

<style scoped>
  .wds-type-name {
    font-weight: 600;
    color: #17251f;
  }
</style>
