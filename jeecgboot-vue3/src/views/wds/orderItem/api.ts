import { wdsGet, wdsPost, type PageResult } from '../shared/request';
import type { Order } from '../order/api';
import type { VerifyRecord } from '../verifyRecord/api';

export interface OrderItemVO {
  id: string;
  orderId: string;
  orderNo?: string;
  slotId?: string | null;
  ticketTypeId: string;
  typeName?: string;
  typeCode?: string;
  scenicName?: string;
  stockMode?: string;
  price?: number | string;
  visitorName?: string;
  visitorIdCard?: string;
  verifyCode: string;
  itemStatus: string;
  verifyTime?: string | null;
  bizDate?: string;
  startTime?: string;
  endTime?: string;
  orderStatus?: string;
  contactName?: string;
  contactPhone?: string;
  createTime?: string;
}

export interface OrderItemQuery {
  orderId?: string;
  orderNo?: string;
  ticketTypeId?: string;
  visitorName?: string;
  visitorIdCard?: string;
  itemStatus?: string;
  verifyCode?: string;
  pageNo?: number;
  pageSize?: number;
}

export interface VerifyPayload {
  verifyCode: string;
  channel?: string;
}

export const listOrderItems = (params: OrderItemQuery) => wdsGet<PageResult<OrderItemVO>>('/wds/wdsOrderItem/list', params);

export const getOrderItem = (id: string) => wdsGet<OrderItemVO>('/wds/wdsOrderItem/queryById', { id });

/** B3 核销：返回核销记录（含票种、游客、订单号等） */
export const verifyTicket = (data: VerifyPayload) => wdsPost<VerifyRecord>('/wds/wdsOrderItem/verify', data);

/** B4 整单退票并回补库存：传订单下任意一张票明细ID，返回退票后的订单（含票明细） */
export const refundOrderByItem = (itemId: string) => wdsPost<Order>('/wds/wdsOrderItem/refund', { id: itemId });
