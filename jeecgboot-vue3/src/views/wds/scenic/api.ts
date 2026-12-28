import { wdsDelete, wdsGet, wdsPost, type PageResult } from '../shared/request';

export interface Scenic {
  id?: string;
  scenicName: string;
  scenicCode: string;
  openTime?: string | null;
  closeTime?: string | null;
  dailyCapacity?: number | null;
  status: string;
  createTime?: string;
  updateTime?: string;
}

export interface ScenicQuery {
  scenicName?: string;
  scenicCode?: string;
  status?: string;
  pageNo?: number;
  pageSize?: number;
}

export const listScenics = (params: ScenicQuery) => wdsGet<PageResult<Scenic>>('/wds/wdsScenic/list', params);

export const getScenic = (id: string) => wdsGet<Scenic>('/wds/wdsScenic/queryById', { id });

export const addScenic = (data: Scenic) => wdsPost<string>('/wds/wdsScenic/add', data);

export const editScenic = (data: Scenic) => wdsPost<string>('/wds/wdsScenic/edit', data);

export const deleteScenic = (id: string) => wdsDelete<string>('/wds/wdsScenic/delete', { id });

/** 启用中的景点，C 端预约与下拉共用 */
export const listEnabledScenics = () => wdsGet<Scenic[]>('/wds/wdsScenic/listEnabled');
