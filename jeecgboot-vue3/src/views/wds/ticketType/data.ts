import type { TicketType } from './api';

export const STOCK_MODE_OPTIONS = [
  { label: 'SLOT 按场次', value: 'SLOT' },
  { label: 'GLOBAL 全场通用', value: 'GLOBAL' },
];

export const STOCK_MODE_MAP: Record<string, { text: string; color: string }> = {
  SLOT: { text: '按场次 SLOT', color: 'blue' },
  GLOBAL: { text: '全场通用 GLOBAL', color: 'purple' },
};

export const REALNAME_OPTIONS = [
  { label: '实名制', value: '1' },
  { label: '无需实名', value: '0' },
];

export const STATUS_OPTIONS = [
  { label: '启用', value: '1' },
  { label: '停用', value: '0' },
];

export const CATEGORY_OPTIONS = [
  '成人票(提前订)',
  '成人票(含金顶)',
  '成人票(不含金顶)',
  '老人学生(含金顶)',
  '老人学生(不含金顶)',
  '优待人群(含金顶)',
  '优待人群(不含金顶)',
  '西北优惠',
  '索道票',
  '二次进山',
].map((item) => ({ label: item, value: item }));

export const INCLUDE_JINDING_OPTIONS = [
  { label: '含金顶 / 需分时', value: '1' },
  { label: '不含金顶', value: '0' },
];

export const columns = [
  { title: '票种分类', dataIndex: 'categoryName', key: 'categoryName', width: 150 },
  { title: '套餐名称', dataIndex: 'typeName', key: 'typeName', width: 200, ellipsis: true },
  { title: '票种编码', dataIndex: 'typeCode', key: 'typeCode', width: 150 },
  { title: '票价', dataIndex: 'price', key: 'price', width: 100, align: 'right' as const },
  { title: '含金顶', dataIndex: 'includeJinding', key: 'includeJinding', width: 100, align: 'center' as const },
  { title: '提前预订', dataIndex: 'advanceDays', key: 'advanceDays', width: 96, align: 'center' as const },
  { title: '是否实名', dataIndex: 'needRealname', key: 'needRealname', width: 96, align: 'center' as const },
  { title: '库存模式', dataIndex: 'stockMode', key: 'stockMode', width: 140, align: 'center' as const },
  { title: '状态', dataIndex: 'status', key: 'status', width: 80, align: 'center' as const },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
];

export function createEmptyTicketType(): TicketType {
  return {
    scenicId: undefined as unknown as string,
    typeName: '',
    typeCode: '',
    price: 0,
    needRealname: '1',
    stockMode: 'SLOT',
    categoryName: '成人票(含金顶)',
    ticketDesc: '',
    feeDesc: '',
    advanceDays: 0,
    includeJinding: '1',
    status: '1',
  };
}

export const formRules = {
  scenicId: [{ required: true, message: '请选择所属景点', trigger: 'change' }],
  typeName: [
    { required: true, message: '请输入票种名称', trigger: 'blur' },
    { max: 80, message: '票种名称不能超过80个字符', trigger: 'blur' },
  ],
  typeCode: [
    { required: true, message: '请输入票种编码', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_-]+$/, message: '编码只能包含字母、数字、下划线和短横线', trigger: 'blur' },
  ],
  price: [{ required: true, type: 'number', min: 0, message: '请输入不小于0的票价', trigger: 'change' }],
  needRealname: [{ required: true, message: '请选择是否实名', trigger: 'change' }],
  stockMode: [{ required: true, message: '请选择库存模式', trigger: 'change' }],
  categoryName: [
    { required: true, message: '请选择或输入票种分类', trigger: 'change' },
    { max: 50, message: '票种分类不能超过50个字符', trigger: 'blur' },
  ],
  ticketDesc: [{ max: 255, message: '套餐说明不能超过255个字符', trigger: 'blur' }],
  feeDesc: [{ max: 500, message: '费用说明不能超过500个字符', trigger: 'blur' }],
  advanceDays: [{ type: 'number', min: 0, max: 30, message: '提前预订天数为 0-30', trigger: 'change' }],
  includeJinding: [{ required: true, message: '请选择是否含金顶', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
};
