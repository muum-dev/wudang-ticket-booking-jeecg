import { ORDER_STATUS_OPTIONS } from '../shared/format';

export const STATUS_OPTIONS = ORDER_STATUS_OPTIONS;

/** 订单主表列（操作列与展开列在 List.vue 中追加） */
export const columns = [
  { title: '订单号', dataIndex: 'orderNo', key: 'orderNo', width: 230 },
  { title: '联系人', dataIndex: 'contactName', key: 'contactName', width: 100 },
  { title: '手机号', dataIndex: 'contactPhone', key: 'contactPhone', width: 130 },
  { title: '票数', key: 'itemCount', width: 90, align: 'center' as const },
  { title: '订单金额', dataIndex: 'totalAmount', key: 'totalAmount', width: 130, align: 'right' as const },
  { title: '实付金额', dataIndex: 'payAmount', key: 'payAmount', width: 130, align: 'right' as const },
  { title: '订单状态', dataIndex: 'orderStatus', key: 'orderStatus', width: 106, align: 'center' as const },
  { title: '下单时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '支付时间', dataIndex: 'payTime', key: 'payTime', width: 170 },
];

/** 展开行 / 详情弹窗中的票明细列 */
export const orderItemColumns = [
  { title: '游客姓名', dataIndex: 'visitorName', key: 'visitorName', width: 100 },
  { title: '证件号（脱敏）', dataIndex: 'visitorIdCard', key: 'visitorIdCard', width: 180 },
  { title: '票种名称', dataIndex: 'typeName', key: 'typeName', width: 140 },
  { title: '游玩日期', dataIndex: 'bizDate', key: 'bizDate', width: 110 },
  { title: '时段', key: 'slotTime', width: 110 },
  { title: '核销码', dataIndex: 'verifyCode', key: 'verifyCode', width: 200 },
  { title: '票状态', dataIndex: 'itemStatus', key: 'itemStatus', width: 96, align: 'center' as const },
  { title: '核销时间', dataIndex: 'verifyTime', key: 'verifyTime', width: 170 },
];
