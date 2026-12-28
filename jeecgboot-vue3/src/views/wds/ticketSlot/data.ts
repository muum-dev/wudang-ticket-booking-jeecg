import type { TicketSlot } from './api';

export const STATUS_OPTIONS = [
  { label: '可售', value: '1' },
  { label: '停售', value: '0' },
];

export const columns = [
  { title: '游玩日期', dataIndex: 'bizDate', key: 'bizDate', width: 112 },
  { title: '景点', dataIndex: 'scenicName', key: 'scenicName', width: 90 },
  { title: '票种', dataIndex: 'typeName', key: 'typeName', width: 150, ellipsis: true },
  { title: '库存模式', dataIndex: 'stockMode', key: 'stockMode', width: 110, align: 'center' as const },
  { title: '时段', key: 'slotTime', width: 120 },
  { title: '总容量', dataIndex: 'capacity', key: 'capacity', width: 96, align: 'right' as const },
  { title: '已售', dataIndex: 'sold', key: 'sold', width: 80, align: 'right' as const },
  { title: '锁定', dataIndex: 'locked', key: 'locked', width: 80, align: 'right' as const },
  { title: '剩余', dataIndex: 'remaining', key: 'remaining', width: 120, align: 'right' as const },
  { title: '状态', dataIndex: 'status', key: 'status', width: 104, align: 'center' as const },
];

export function createEmptyTicketSlot(): TicketSlot {
  return {
    ticketTypeId: undefined as unknown as string,
    bizDate: '',
    startTime: '08:00:00',
    endTime: '12:00:00',
    capacity: 5000,
    status: '1',
  };
}

export const formRules = {
  ticketTypeId: [{ required: true, message: '请选择票种', trigger: 'change' }],
  bizDate: [{ required: true, message: '请选择游玩日期', trigger: 'change' }],
  capacity: [{ required: true, type: 'number', min: 1, message: '库存总量必须大于0', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
};
