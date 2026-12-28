export const VERIFY_CHANNEL_OPTIONS = [
  { label: '后台核销 BACKEND', value: 'BACKEND' },
  { label: '手持机 HANDHELD', value: 'HANDHELD' },
  { label: '闸机 GATE', value: 'GATE' },
];

export const VERIFY_CHANNEL_LABEL: Record<string, string> = {
  BACKEND: '后台核销',
  HANDHELD: '手持机',
  GATE: '闸机',
};

export const VERIFY_TIPS = [
  '请确认门票状态为「已支付」，未支付、已退票、已取消的门票不可核销。',
  '每张门票只能核销一次，系统通过票明细状态条件更新 + 核销记录唯一键双重防重。',
  '订单内全部门票核销完成后，订单状态自动变为「已核销」。',
];
