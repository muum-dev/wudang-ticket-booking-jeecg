import type { FormInstance } from 'ant-design-vue';
import type { Scenic } from './api';

export const STATUS_OPTIONS = [
  { label: '启用', value: '1' },
  { label: '停用', value: '0' },
];

export const columns = [
  { title: '景点名称', dataIndex: 'scenicName', key: 'scenicName', width: 160, ellipsis: true },
  { title: '景点编码', dataIndex: 'scenicCode', key: 'scenicCode', width: 130 },
  { title: '开放时间', key: 'openTime', width: 150 },
  { title: '日最大承载量', dataIndex: 'dailyCapacity', key: 'dailyCapacity', width: 150, align: 'right' as const },
  { title: '状态', dataIndex: 'status', key: 'status', width: 96, align: 'center' as const },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
];

export function createEmptyScenic(): Scenic {
  return {
    scenicName: '',
    scenicCode: '',
    openTime: '08:00:00',
    closeTime: '17:30:00',
    dailyCapacity: 5000,
    status: '1',
  };
}

export const formRules = {
  scenicName: [
    { required: true, message: '请输入景点名称', trigger: 'blur' },
    { max: 100, message: '景点名称不能超过100个字符', trigger: 'blur' },
  ],
  scenicCode: [
    { required: true, message: '请输入景点编码', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_-]+$/, message: '编码只能包含字母、数字、下划线和短横线', trigger: 'blur' },
  ],
  dailyCapacity: [{ type: 'number', min: 0, message: '日最大承载量不能小于0', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
};

export type ScenicFormRef = FormInstance;
