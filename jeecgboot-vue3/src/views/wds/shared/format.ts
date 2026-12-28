export interface StatusMeta {
  text: string;
  color: string;
}

export const STATUS_OPTIONS = [
  { label: '启用', value: '1' },
  { label: '停用', value: '0' },
];

export const ENABLE_MAP: Record<string, StatusMeta> = {
  '1': { text: '启用', color: 'green' },
  '0': { text: '停用', color: 'default' },
};

export const ORDER_STATUS_OPTIONS = [
  { label: '待支付', value: '0' },
  { label: '已支付', value: '1' },
  { label: '已核销', value: '2' },
  { label: '已退票', value: '3' },
  { label: '已取消', value: '4' },
];

export const ORDER_STATUS_MAP: Record<string, StatusMeta> = {
  '0': { text: '待支付', color: 'orange' },
  '1': { text: '已支付', color: 'blue' },
  '2': { text: '已核销', color: 'green' },
  '3': { text: '已退票', color: 'red' },
  '4': { text: '已取消', color: 'default' },
};

export const ITEM_STATUS_OPTIONS = [
  { label: '未核销', value: '0' },
  { label: '已核销', value: '1' },
  { label: '已退票', value: '2' },
];

export const ITEM_STATUS_MAP: Record<string, StatusMeta> = {
  '0': { text: '未核销', color: 'orange' },
  '1': { text: '已核销', color: 'green' },
  '2': { text: '已退票', color: 'red' },
};

export const CHANNEL_OPTIONS = [
  { label: '闸机 GATE', value: 'GATE' },
  { label: '手持机 HANDHELD', value: 'HANDHELD' },
  { label: '后台 BACKEND', value: 'BACKEND' },
];

export const CHANNEL_MAP: Record<string, StatusMeta> = {
  GATE: { text: '闸机', color: 'blue' },
  HANDHELD: { text: '手持机', color: 'purple' },
  BACKEND: { text: '后台', color: 'cyan' },
};

export function formatMoney(value: any): string {
  const n = Number(value ?? 0);
  return Number.isFinite(n) ? n.toFixed(2) : '0.00';
}

export function maskIdCard(value?: string | null): string {
  if (!value) return '-';
  if (value.length <= 8) return value;
  return `${value.slice(0, 3)}********${value.slice(-4)}`;
}

/** 时段展示：GLOBAL 库存池显示“全天通用”，其余显示 HH:mm-HH:mm */
export function formatSlotTime(row: { stockMode?: string; startTime?: string; endTime?: string } | null | undefined): string {
  if (!row) return '-';
  if (row.stockMode === 'GLOBAL' || (row.startTime === '00:00:00' && row.endTime === '23:59:59')) {
    return '全天通用';
  }
  return `${(row.startTime || '').slice(0, 5)}-${(row.endTime || '').slice(0, 5)}`;
}
