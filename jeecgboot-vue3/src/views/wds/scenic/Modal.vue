<template>
  <a-modal
    v-model:open="visible"
    :title="isEdit ? '编辑景点' : '新增景点'"
    :confirm-loading="submitting"
    :mask-closable="false"
    width="620px"
    ok-text="保存"
    cancel-text="取消"
    @ok="handleSubmit"
    @cancel="handleCancel"
  >
    <a-form ref="formRef" :model="formModel" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
      <a-form-item label="景点名称" name="scenicName">
        <a-input v-model:value="formModel.scenicName" placeholder="如：金顶" :maxlength="100" show-count />
      </a-form-item>
      <a-form-item label="景点编码" name="scenicCode">
        <a-input v-model:value="formModel.scenicCode" placeholder="如：JINDING（唯一）" :maxlength="30" />
      </a-form-item>
      <a-form-item label="开放时间" name="openTime">
        <a-time-picker v-model:value="formModel.openTime" value-format="HH:mm:ss" format="HH:mm" placeholder="选择开放时间" style="width: 100%" />
      </a-form-item>
      <a-form-item label="关闭时间" name="closeTime">
        <a-time-picker v-model:value="formModel.closeTime" value-format="HH:mm:ss" format="HH:mm" placeholder="选择关闭时间" style="width: 100%" />
      </a-form-item>
      <a-form-item label="日最大承载量" name="dailyCapacity">
        <a-input-number v-model:value="formModel.dailyCapacity" :min="0" :max="99999999" :precision="0" placeholder="请输入日最大承载量" style="width: 100%" />
      </a-form-item>
      <a-form-item label="状态" name="status">
        <a-radio-group v-model:value="formModel.status" :options="STATUS_OPTIONS" option-type="button" button-style="solid" />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
  import { computed, nextTick, ref, watch } from 'vue';
  import { message, type FormInstance } from 'ant-design-vue';
  import { addScenic, editScenic, type Scenic } from './api';
  import { createEmptyScenic, formRules, STATUS_OPTIONS } from './data';
  import { getErrorMessage } from '../shared/request';

  defineOptions({ name: 'WdsScenicModal' });

  const props = defineProps<{
    open: boolean;
    record?: Scenic | null;
  }>();

  const emit = defineEmits<{
    (e: 'update:open', value: boolean): void;
    (e: 'success'): void;
  }>();

  const formRef = ref<FormInstance>();
  const formModel = ref<Scenic>(createEmptyScenic());
  const submitting = ref(false);

  const visible = computed({
    get: () => props.open,
    set: (value: boolean) => emit('update:open', value),
  });

  const isEdit = computed(() => Boolean(props.record?.id));

  watch(
    () => props.open,
    async (open) => {
      if (!open) return;
      await nextTick();
      formModel.value = {
        ...createEmptyScenic(),
        ...(props.record || {}),
        openTime: props.record?.openTime || null,
        closeTime: props.record?.closeTime || null,
        dailyCapacity: props.record?.dailyCapacity ?? null,
      };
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
      const payload: Scenic = {
        ...formModel.value,
        scenicName: formModel.value.scenicName?.trim(),
        scenicCode: formModel.value.scenicCode?.trim().toUpperCase(),
        openTime: formModel.value.openTime || null,
        closeTime: formModel.value.closeTime || null,
        dailyCapacity: formModel.value.dailyCapacity ?? null,
      };
      if (isEdit.value) {
        await editScenic(payload);
        message.success('景点修改成功');
      } else {
        delete payload.id;
        await addScenic(payload);
        message.success('景点新增成功');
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
