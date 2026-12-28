<template>
  <a-modal
    v-model:open="visible"
    :title="isEdit ? '编辑票种' : '新增票种'"
    :confirm-loading="submitting"
    :mask-closable="false"
    width="680px"
    ok-text="保存"
    cancel-text="取消"
    @ok="handleSubmit"
    @cancel="handleCancel"
  >
    <a-form ref="formRef" :model="formModel" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
      <a-form-item label="所属景点" name="scenicId">
        <a-select v-model:value="formModel.scenicId" :options="scenicOptions" placeholder="请选择所属景点" show-search option-filter-prop="label" />
      </a-form-item>
      <a-form-item label="票种分类" name="categoryName">
        <a-select
          v-model:value="formModel.categoryName"
          :options="CATEGORY_OPTIONS"
          placeholder="请选择套餐分类"
          show-search
          option-filter-prop="label"
        />
      </a-form-item>
      <a-form-item label="套餐名称" name="typeName">
        <a-input v-model:value="formModel.typeName" placeholder="如：成人票A票(全山票)" :maxlength="80" show-count />
      </a-form-item>
      <a-form-item label="票种编码" name="typeCode">
        <a-input v-model:value="formModel.typeCode" placeholder="如：WD_A_TODAY（唯一）" :maxlength="30" />
      </a-form-item>
      <a-form-item label="套餐说明" name="ticketDesc">
        <a-textarea
          v-model:value="formModel.ticketDesc"
          placeholder="如：含大门票126元+金顶25元，当日可订"
          :maxlength="255"
          :rows="2"
          show-count
        />
      </a-form-item>
      <a-form-item label="费用说明" name="feeDesc">
        <a-textarea
          v-model:value="formModel.feeDesc"
          placeholder="如：含景区大门票（含金顶、紫霄宫）、景区观光巴士；可游览金顶、紫霄宫、南岩宫等景点，观光巴士不限次乘坐。"
          :maxlength="500"
          :rows="3"
          show-count
        />
      </a-form-item>
      <a-form-item label="票价（元）" name="price">
        <a-input-number v-model:value="formModel.price" :min="0" :max="99999999" :precision="2" :step="1" placeholder="请输入票价" style="width: 100%" />
      </a-form-item>
      <a-form-item label="含金顶/分时" name="includeJinding">
        <a-radio-group v-model:value="formModel.includeJinding" :options="INCLUDE_JINDING_OPTIONS" option-type="button" button-style="solid" />
        <div class="wds-form-tip">含金顶套餐必须选择入园时段（上午 08:00-12:00 / 下午 12:00-17:00）并按条件 UPDATE 原子扣减库存。</div>
      </a-form-item>
      <a-form-item label="提前预订天数" name="advanceDays">
        <a-input-number v-model:value="formModel.advanceDays" :min="0" :max="30" :precision="0" style="width: 160px" />
        <div class="wds-form-tip">0 表示当日可订；1 表示须提前 1 天预订（只能选明天及以后）。</div>
      </a-form-item>
      <a-form-item label="实名要求" name="needRealname">
        <a-radio-group v-model:value="formModel.needRealname" :options="REALNAME_OPTIONS" option-type="button" button-style="solid" />
      </a-form-item>
      <a-form-item label="库存模式" name="stockMode">
        <a-radio-group v-model:value="formModel.stockMode" option-type="button" button-style="solid">
          <a-radio-button value="SLOT">SLOT 按场次</a-radio-button>
          <a-radio-button value="GLOBAL">GLOBAL 全场通用</a-radio-button>
        </a-radio-group>
        <div class="wds-form-tip">
          <template v-if="formModel.stockMode === 'SLOT'">
            SLOT：游客须按日期选择具体入园时段（如金顶上午 08:00-12:00 / 下午 12:00-16:30），每个时段独立限量。
          </template>
          <template v-else>
            GLOBAL：游客只选游玩日期、不选时段；系统按日使用 00:00:00-23:59:59 的全天库存池原子扣减。
          </template>
        </div>
      </a-form-item>
      <a-form-item label="状态" name="status">
        <a-radio-group v-model:value="formModel.status" :options="STATUS_OPTIONS" option-type="button" button-style="solid" />
      </a-form-item>
      <a-alert
        v-if="isEdit"
        type="info"
        show-icon
        message="所属景点与库存模式在票种已生成库存批次后不可修改；如确需调整，请先删除该票种下的库存批次。"
      />
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
  import { computed, nextTick, ref, watch } from 'vue';
  import { message, type FormInstance } from 'ant-design-vue';
  import { addTicketType, editTicketType, type TicketType } from './api';
  import { CATEGORY_OPTIONS, createEmptyTicketType, formRules, INCLUDE_JINDING_OPTIONS, REALNAME_OPTIONS, STATUS_OPTIONS } from './data';
  import { listEnabledScenics } from '../scenic/api';
  import { getErrorMessage } from '../shared/request';

  defineOptions({ name: 'WdsTicketTypeModal' });

  const props = defineProps<{
    open: boolean;
    record?: TicketType | null;
  }>();

  const emit = defineEmits<{
    (e: 'update:open', value: boolean): void;
    (e: 'success'): void;
  }>();

  const formRef = ref<FormInstance>();
  const formModel = ref<TicketType>(createEmptyTicketType());
  const submitting = ref(false);
  const scenicOptions = ref<{ label: string; value: string }[]>([]);

  const visible = computed({
    get: () => props.open,
    set: (value: boolean) => emit('update:open', value),
  });

  const isEdit = computed(() => Boolean(props.record?.id));

  async function loadScenicOptions() {
    try {
      const list = await listEnabledScenics();
      const options = (list || []).map((item) => ({ label: item.scenicName, value: item.id as string }));
      if (props.record?.scenicId && !options.some((o) => o.value === props.record?.scenicId)) {
        options.push({ label: props.record.scenicName || props.record.scenicId, value: props.record.scenicId });
      }
      scenicOptions.value = options;
    } catch (e) {
      message.error(getErrorMessage(e, '景点下拉加载失败'));
    }
  }

  watch(
    () => props.open,
    async (open) => {
      if (!open) return;
      await nextTick();
      formModel.value = {
        ...createEmptyTicketType(),
        ...(props.record || {}),
        price: Number(props.record?.price ?? 0),
        advanceDays: Number(props.record?.advanceDays ?? 0),
        includeJinding: props.record?.includeJinding ?? (props.record?.stockMode === 'SLOT' ? '1' : '0'),
      };
      await loadScenicOptions();
      formRef.value?.clearValidate();
    }
  );

  function handleCancel() {
    visible.value = false;
  }

  async function handleSubmit() {
    try {
      await formRef.value?.validate();
    } catch {
      return;
    }
    submitting.value = true;
    try {
      const payload: TicketType = {
        ...formModel.value,
        scenicId: formModel.value.scenicId,
        typeName: formModel.value.typeName?.trim(),
        typeCode: formModel.value.typeCode?.trim().toUpperCase(),
        price: Number(formModel.value.price ?? 0),
      };
      if (isEdit.value) {
        await editTicketType(payload);
        message.success('票种修改成功');
      } else {
        delete payload.id;
        await addTicketType(payload);
        message.success('票种新增成功');
      }
      visible.value = false;
      emit('success');
    } catch (e) {
      message.error(getErrorMessage(e, '保存失败'));
    } finally {
      submitting.value = false;
    }
  }
</script>

<style scoped>
  .wds-form-tip {
    margin-top: 8px;
    color: rgba(0, 0, 0, 0.45);
    font-size: 12px;
    line-height: 1.6;
  }
</style>
