import { wdsDelete, wdsGet, wdsPost, type PageResult } from '../shared/request';

export interface OrderItem {
  id: string;
  orderId: string;
  slotId?: string | null;
  ticketTypeId: string;
  visitorName?: string;
  visitorIdCard?: string;
  verifyCode: string;
  itemStatus: string;
  verifyTime?: string | null;
  typeName?: string;
  typeCode?: string;
  price?: number | string;
  stockMode?: string;
  needRealname?: string;
  scenicId?: string;
  scenicName?: string;
  bizDate?: string;
  startTime?: string;
  endTime?: string;
  orderNo?: string;
  contactName?: string;
  contactPhone?: string;
  orderStatus?: string;
  createTime?: string;
}

export interface Order {
  id: string;
  orderNo: string;
  contactName?: string;
  contactPhone?: string;
  totalAmount: number | string;
  payAmount: number | string;
  orderStatus: string;
  payTime?: string | null;
  createTime?: string;
  updateTime?: string;
  orderItems: OrderItem[];
}

export interface OrderQuery {
  orderNo?: string;
  contactName?: string;
  contactPhone?: string;
  orderStatus?: string;
  beginTime?: string;
  endTime?: string;
  pageNo?: number;
  pageSize?: number;
}

export interface PlaceOrderItem {
  ticketTypeId: string;
  slotId?: string | null;
  bizDate: string;
  visitorName: string;
  visitorIdCard: string;
}

export interface PlaceOrderPayload {
  contactName: string;
  contactPhone: string;
  items: PlaceOrderItem[];
}

export const listOrders = (params: OrderQuery) => wdsGet<PageResult<Order>>('/wds/wdsOrder/list', params);

export const getOrder = (id: string) => wdsGet<Order>('/wds/wdsOrder/queryById', { id });

export const placeOrder = (data: PlaceOrderPayload) => wdsPost<Order>('/wds/wdsOrder/place', data);

export const payOrder = (id: string) => wdsPost<Order>('/wds/wdsOrder/pay', { id });

export const cancelOrder = (id: string) => wdsPost<Order>('/wds/wdsOrder/cancel', { id });

export const deleteOrder = (id: string) => wdsDelete<string>('/wds/wdsOrder/delete', { id });
