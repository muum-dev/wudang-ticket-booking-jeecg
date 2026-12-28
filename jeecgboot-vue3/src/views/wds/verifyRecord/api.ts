import { wdsGet, type PageResult } from '../shared/request';

export interface VerifyRecord {
  id: string;
  orderItemId: string;
  verifyCode?: string;
  visitorName?: string;
  visitorIdCard?: string;
  orderId?: string;
  orderNo?: string;
  typeName?: string;
  scenicName?: string;
  bizDate?: string;
  startTime?: string;
  endTime?: string;
  itemStatus?: string;
  orderStatus?: string;
  verifyBy?: string;
  verifyTime: string;
  verifyChannel?: string;
  createBy?: string;
  createTime?: string;
}

export interface VerifyRecordQuery {
  orderNo?: string;
  verifyCode?: string;
  visitorName?: string;
  verifyBy?: string;
  verifyChannel?: string;
  beginTime?: string;
  endTime?: string;
  pageNo?: number;
  pageSize?: number;
}

export const listVerifyRecords = (params: VerifyRecordQuery) =>
  wdsGet<PageResult<VerifyRecord>>('/wds/wdsVerifyRecord/list', params);

export const getVerifyRecord = (id: string) => wdsGet<VerifyRecord>('/wds/wdsVerifyRecord/queryById', { id });
