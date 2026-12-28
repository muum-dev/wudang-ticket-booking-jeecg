import { wdsDelete, wdsGet, wdsPost, type PageResult } from '../shared/request';

export interface TicketType {
  id?: string;
  scenicId: string;
  scenicName?: string;
  typeName: string;
  typeCode: string;
  price: number | string;
  needRealname: string;
  stockMode: string;
  categoryName?: string;
  ticketDesc?: string;
  feeDesc?: string;
  advanceDays?: number;
  includeJinding?: string;
  status: string;
  createTime?: string;
}

export interface TicketTypeQuery {
  scenicId?: string;
  typeName?: string;
  typeCode?: string;
  stockMode?: string;
  categoryName?: string;
  includeJinding?: string;
  status?: string;
  pageNo?: number;
  pageSize?: number;
}

export const listTicketTypes = (params: TicketTypeQuery) => wdsGet<PageResult<TicketType>>('/wds/wdsTicketType/list', params);

export const getTicketType = (id: string) => wdsGet<TicketType>('/wds/wdsTicketType/queryById', { id });

export const addTicketType = (data: TicketType) => wdsPost<string>('/wds/wdsTicketType/add', data);

export const editTicketType = (data: TicketType) => wdsPost<string>('/wds/wdsTicketType/edit', data);

export const deleteTicketType = (id: string) => wdsDelete<string>('/wds/wdsTicketType/delete', { id });

/** 启用票种下拉：scenicId 为空返回全部启用票种 */
export const listTypeOptions = (scenicId?: string) =>
  wdsGet<TicketType[]>('/wds/wdsTicketType/listByScenic', scenicId ? { scenicId } : {});

/** 票种分组（按 category_name 分组，含 feeDesc 费用说明） */
export interface TicketTypeGroup {
  categoryName: string;
  count: number;
  types: TicketType[];
}

export const listGroupedTypeOptions = (scenicId?: string) =>
  wdsGet<TicketTypeGroup[]>('/wds/wdsTicketType/grouped', scenicId ? { scenicId } : {});
