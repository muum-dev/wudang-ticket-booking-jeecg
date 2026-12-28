import type { PageResult } from './request';

/** 后端分页接口对 pageSize 有上限（票种/库存/核销记录 100，订单 50） */
export const MAX_PAGE_SIZE = 100;

/**
 * 逐页拉取全部记录。
 * 仅用于「统计卡片需要全量汇总」的场景（如总容量、已售总量）；列表本身仍走正常分页。
 * 加 maxPages 防御，避免异常数据导致无限翻页。
 */
export async function fetchAllRecords<T>(
  fetcher: (params: any) => Promise<PageResult<T>>,
  params: Record<string, any> = {},
  pageSize = MAX_PAGE_SIZE,
  maxPages = 20
): Promise<{ records: T[]; total: number; complete: boolean }> {
  const records: T[] = [];
  let total = 0;
  for (let pageNo = 1; pageNo <= maxPages; pageNo++) {
    const res = await fetcher({ ...params, pageNo, pageSize });
    const list = res?.records || [];
    total = Number(res?.total || 0);
    records.push(...list);
    if (records.length >= total || list.length < pageSize) break;
  }
  return { records, total, complete: records.length >= total };
}

/** 以 pageSize=1 取某筛选条件下的总条数，用于状态分组统计（不拉明细，开销极小） */
export async function countBy<T>(fetcher: (params: any) => Promise<PageResult<T>>, params: Record<string, any> = {}): Promise<number> {
  const res = await fetcher({ ...params, pageNo: 1, pageSize: 1 });
  return Number(res?.total || 0);
}

/** 千分位格式化（统计卡展示数字用） */
export function formatCount(value: number | string | null | undefined): string {
  const n = Number(value ?? 0);
  if (!Number.isFinite(n)) return '0';
  return n.toLocaleString('zh-CN');
}
