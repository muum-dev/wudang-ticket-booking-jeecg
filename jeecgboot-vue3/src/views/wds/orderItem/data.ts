import { ITEM_STATUS_OPTIONS } from '../shared/format';

export const STATUS_OPTIONS = ITEM_STATUS_OPTIONS;

export const columns = [
  { title: '订单号', dataIndex: 'orderNo', key: 'orderNo', width: 225 },
  { title: '票种', dataIndex: 'typeName', key: 'typeName', width: 130 },
  { title: '游客', dataIndex: 'visitorName', key: 'visitorName', width: 100 },
  { title: '证件号（脱敏）', dataIndex: 'visitorIdCard', key: 'visitorIdCard', width: 180 },
  { title: '游玩日期', dataIndex: 'bizDate', key: 'bizDate', width: 110 },
  { title: '时段', key: 'slotTime', width: 115 },
  { title: '核销码', dataIndex: 'verifyCode', key: 'verifyCode', width: 200 },
  { title: '票状态', dataIndex: 'itemStatus', key: 'itemStatus', width: 96, align: 'center' as const },
  { title: '核销时间', dataIndex: 'verifyTime', key: 'verifyTime', width: 170 },
];
