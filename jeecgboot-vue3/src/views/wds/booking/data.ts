export const BOOKING_STEPS = [
  { title: '选择景点与票种', description: '基础票 / 分时票 / 优惠票' },
  { title: '选择日期与时段', description: '实时余量，先到先得' },
  { title: '填写游客实名', description: '一证一票，入园核验' },
  { title: '提交并支付', description: '锁定库存，支付后出票' },
];

export const MAX_VISITORS = 10;

/** 联系人 / 游客姓名长度范围（去除首尾空白后） */
export const NAME_MIN_LENGTH = 2;
export const NAME_MAX_LENGTH = 30;

export interface VisitorForm {
  visitorName: string;
  visitorIdCard: string;
}

export function createVisitor(): VisitorForm {
  return { visitorName: '', visitorIdCard: '' };
}

/** 身份证号：18 位，末位可为 X */
export const ID_CARD_REGEX = /^\d{17}[0-9Xx]$/;
export const PHONE_REGEX = /^1[3-9]\d{9}$/;
