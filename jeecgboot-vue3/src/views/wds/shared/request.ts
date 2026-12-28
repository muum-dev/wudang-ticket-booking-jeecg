import { defHttp } from '/@/utils/http/axios';

/** JeecgBoot 分页返回结构（IPage） */
export interface PageResult<T> {
  records: T[];
  total: number;
  current?: number;
  size?: number;
}

function unwrap<T>(res: any): T {
  // defHttp 默认会把 Result.result 解包；这里同时兼容未解包的原始 Result 结构
  if (res && typeof res === 'object' && 'success' in res) {
    if (res.success === false) {
      throw new Error(res.message || '请求失败');
    }
    return res.result as T;
  }
  return res as T;
}

export async function wdsGet<T = any>(url: string, params?: Record<string, any>): Promise<T> {
  return unwrap<T>(await defHttp.get({ url, params }));
}

export async function wdsPost<T = any>(url: string, data?: any): Promise<T> {
  return unwrap<T>(await defHttp.post({ url, params: data }));
}

export async function wdsDelete<T = any>(url: string, params?: Record<string, any>): Promise<T> {
  return unwrap<T>(await defHttp.delete({ url, params }));
}

export function getErrorMessage(error: any, fallback = '操作失败，请稍后重试'): string {
  if (!error) return fallback;
  if (typeof error === 'string') return error;
  return error.message || error.msg || error.response?.data?.message || fallback;
}
