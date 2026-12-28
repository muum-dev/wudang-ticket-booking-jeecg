<template>
  <a-modal
    v-model:open="visible"
    :title="isEdit ? '编辑库存批次' : '新增库存批次'"
    :confirm-loading="submitting"
    :mask-closable="false"
    width="660px"
    ok-text="保存"
    cancel-text="取消"
    @ok="handleSubmit"
    @cancel="handleCancel"
  >
    <a-form ref="formRef" :model="formModel" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
      <a-form-item label="票种" name="ticketTypeId">
        <a-select
          v-model:value="formModel.ticketTypeId"
          :options="typeOptions"
          :disabled="scopeLocked"
          placeholder="请选择票种（景点由票种自动带出）"
          show-search
          option-filter-prop="label"
        />
      </a-form-item>
      <a-form-item label="游玩日期" name="bizDate">
        <a-date-picker
          v-model:value="formModel.bizDate"
          value-format="YYYY-MM-DD"
          :disabled="scopeLocked"
          placeholder="选择游玩日期"
          style="width: 100%"
        />
      </a-form-item>

      <a-form-item v-if="!isGlobal" label="时段" required>
        <a-space>
          <a-time-picker
            v-model:value="formModel.startTime"
            value-format="HH:mm:ss"
            format="HH:mm"
            :disabled="scopeLocked"
            placeholder="开始时间"
            style="width: 150px"
          />
          <span>至</span>
          <a-time-picker
            v-model:value="formModel.endTime"
            value-format="HH:mm:ss"
            format="HH:mm"
            :disabled="scopeLocked"
            placeholder="结束时间"
            style="width: 150px"
          />
        </a-space>
      </a-form-item>
      <a-form-item v-else label="时段">
        <a-alert type="info" show-icon message="GLOBAL 票种不绑定时段" description="系统自动使用 00:00:00-23:59:59 的全天库存池作为按日库存，C 端游客只选日期、不选时段。" />
      </a-form-item>

      <a-form-item label="库存总量" name="capacity">
        <a-input-number v-model:value="formModel.capacity" :min="minCapacity" :max="9999999" :precision="0" placeholder="请输入库存总量" style="width: 100%" />
        <div v-if="isEdit" class="wds-form-tip">
          已售 {{ sold }} 张，已锁定 {{ locked }} 张，库存总量不能小于 {{ sold + locked }}。
        </div>
      </a-form-item>
      <a-form-item label="状态" name="status">
        <a-radio-group v-model:value="formModel.status" option-type="button" button-style="solid">
          <a-radio-button value="1">可售</a-radio-button>
          <a-radio-button value="0">停售</a-radio-button>
        </a-radio-group>
      </a-form-item>
      <a-alert
        v-if="scopeLocked"
        type="warning"
        show-icon
        message="该批次已有售票或锁定库存，票种、日期、时段已锁定不可修改，仅可调整库存总量与状态。"
      />
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
  import { computed, nextTick, ref, watch } from 'vue';
  import dayjs from 'dayjs';
  import { message, type FormInstance } from 'ant-design-vue';
  import { addTicketSlot, editTicketSlot, type TicketSlot } from './api';
  import { createEmptyTicketSlot, formRules } from './data';
  import { listTypeOptions } from '../ticketType/api';
  import { getErrorMessage } from '../shared/request';

  defineOptions({ name: 'WdsTicketSlotModal' });

  const props = defineProps<{
    open: boolean;
    record?: TicketSlot | null;
  }>();

  const emit = defineEmits<{
    (e: 'update:open', value: boolean): void;
    (e: 'success'): void;
  }>();

  const formRef = ref<FormInstance>();
  const formModel = ref<TicketSlot>(createEmptyTicketSlot());
  const submitting = ref(false);
  const typeOptions = ref<{ label: string; value: string; stockMode?: string }[]>([]);

  const visible = computed({
    get: () => props.open,
    set: (value: boolean) => emit('update:open', value),
  });

  const isEdit = computed(() => Boolean(props.record?.id));
  const sold = computed(() => Number(props.record?.sold || 0));
  const locked = computed(() => Number(props.record?.locked || 0));
  const scopeLocked = computed(() => isEdit.value && sold.value + locked.value > 0);
  const minCapacity = computed(() => Math.max(1, sold.value + locked.value));

  const selectedType = computed(() => typeOptions.value.find((item) => item.value === formModel.value.ticketTypeId));
  const isGlobal = computed(() => selectedType.value?.stockMode === 'GLOBAL');

  async function loadTypeOptions() {
    try {
      const list = await listTypeOptions();
      const options = (list || []).map((item) => ({
        label: `${item.typeName}（${item.stockMode === 'GLOBAL' ? 'GLOBAL 全场通用' : 'SLOT 按场次'}）`,
        value: item.id as string,
        stockMode: item.stockMode,
      }));
      if (props.record?.ticketTypeId && !options.some((o) => o.value === props.record?.ticketTypeId)) {
        options.push({
          label: `${props.record.typeName || props.record.ticketTypeId}（${props.record.stockMode || 'SLOT'}）`,
          value: props.record.ticketTypeId,
          stockMode: props.record.stockMode || 'SLOT',
        });
      }
      typeOptions.value = options;
    } catch (e) {
      message.error(getErrorMessage(e, '票种下拉加载失败'));
    }
  }

  function applyModeToTimes() {
    if (isGlobal.value) {
      formModel.value.startTime = '00:00:00';
      formModel.value.endTime = '23:59:59';
    } else if (
      formModel.value.startTime === '00:00:00' ||
      formModel.value.endTime === '23:59:59' ||
      !formModel.value.startTime ||
      !formModel.value.endTime
    ) {
      formModel.value.startTime = '08:00:00';
      formModel.value.endTime = '12:00:00';
    }
  }

  watch(
    () => props.open,
    async (open) => {
      if (!open) return;
      await nextTick();
      formModel.value = {
        ...createEmptyTicketSlot(),
        ...(props.record || {}),
        bizDate: props.record?.bizDate || dayjs().format('YYYY-MM-DD'),
        startTime: props.record?.startTime || '08:00:00',
        endTime: props.record?.endTime || '12:00:00',
        capacity: props.record?.capacity ?? 5000,
      };
      await loadTypeOptions();
      applyModeToTimes();
      formRef.value?.clearValidate();
    }
  );

  watch(
    () => formModel.value.ticketTypeId,
    () => {
      if (props.open) {
        applyModeToTimes();
      }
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
    if (!isGlobal.value) {
      if (!formModel.value.startTime || !formModel.value.endTime) {
        message.warning('请选择时段开始时间和结束时间');
        return;
      }
      if (formModel.value.endTime <= formModel.value.startTime) {
        message.warning('时段结束时间必须晚于开始时间');
        return;
      }
    }
    submitting.value = true;
    try {
      const payload: TicketSlot = {
        ...formModel.value,
        ticketTypeId: formModel.value.ticketTypeId,
        bizDate: formModel.value.bizDate,
        startTime: isGlobal.value ? '00:00:00' : formModel.value.startTime,
        endTime: isGlobal.value ? '23:59:59' : formModel.value.endTime,
        capacity: formModel.value.capacity == null ? null : Number(formModel.value.capacity),
      };
      if (isEdit.value) {
        await editTicketSlot(payload);
        message.success('库存批次修改成功');
      } else {
        delete payload.id;
        await addTicketSlot(payload);
        message.success('库存批次新增成功');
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
    margin-top: 6px;
    color: rgba(0, 0, 0, 0.45);
    font-size: 12px;
    line-height: 1.6;
  }
</style>
