import { CHANNEL_OPTIONS } from '../shared/format';

export const CHANNEL_FILTER_OPTIONS = CHANNEL_OPTIONS;

export const columns = [
  { title: '核销码', dataIndex: 'verifyCode', key: 'verifyCode', width: 190 },
  { title: '订单号', dataIndex: 'orderNo', key: 'orderNo', width: 210 },
  { title: '游客', dataIndex: 'visitorName', key: 'visitorName', width: 100 },
  { title: '票种', dataIndex: 'typeName', key: 'typeName', width: 130 },
  { title: '景点', dataIndex: 'scenicName', key: 'scenicName', width: 90 },
  { title: '核销渠道', dataIndex: 'verifyChannel', key: 'verifyChannel', width: 110, align: 'center' },
  { title: '核销人', dataIndex: 'verifyBy', key: 'verifyBy', width: 100 },
  { title: '核销时间', dataIndex: 'verifyTime', key: 'verifyTime', width: 170 },
];
