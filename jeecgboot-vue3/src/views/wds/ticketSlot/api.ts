import { wdsDelete, wdsGet, wdsPost, type PageResult } from '../shared/request';

export interface TicketSlot {
  id?: string;
  scenicId?: string;
  scenicName?: string;
  ticketTypeId: string;
  typeName?: string;
  typeCode?: string;
  stockMode?: string;
  price?: number | string;
  bizDate: string;
  startTime?: string | null;
  endTime?: string | null;
  capacity: number | null;
  sold?: number;
  locked?: number;
  remaining?: number;
  status: string;
  createTime?: string;
}

export interface TicketSlotQuery {
  scenicId?: string;
  ticketTypeId?: string;
  status?: string;
  beginDate?: string;
  endDate?: string;
  onlyAvailable?: boolean;
  pageNo?: number;
  pageSize?: number;
}

export const listTicketSlots = (params: TicketSlotQuery) => wdsGet<PageResult<TicketSlot>>('/wds/wdsTicketSlot/list', params);

export const getTicketSlot = (id: string) => wdsGet<TicketSlot>('/wds/wdsTicketSlot/queryById', { id });

export const addTicketSlot = (data: TicketSlot) => wdsPost<string>('/wds/wdsTicketSlot/add', data);

export const editTicketSlot = (data: TicketSlot) => wdsPost<string>('/wds/wdsTicketSlot/edit', data);

export const deleteTicketSlot = (id: string) => wdsDelete<string>('/wds/wdsTicketSlot/delete', { id });

/**
 * 查询某票种某天的库存批次。
 * includeAll=true 时同时返回已售罄 / 已关闭批次（预约页用于置灰展示），默认 false 仅返回可售批次。
 */
export const listAvailableSlots = (ticketTypeId: string, bizDate: string, includeAll = false) =>
  wdsGet<TicketSlot[]>(
    '/wds/wdsTicketSlot/available',
    includeAll ? { ticketTypeId, bizDate, includeAll: true } : { ticketTypeId, bizDate }
  );
