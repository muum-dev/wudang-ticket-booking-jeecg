-- =====================================================================
-- 武当山票务 - 菜单初始化与管理员授权（JeecgBoot 3.x）
-- 目标表：sys_permission / sys_role / sys_role_permission
-- 说明：
--   1. 一级菜单「武当山票务」下挂 6 个子菜单：
--      景点管理 / 票种管理 / 分时库存 / 订单管理 / 票明细 / 核销记录
--   2. menu_type：0 一级菜单，1 子菜单；component_name 与前端 defineOptions({ name }) 一致
--   3. 固定 ID + INSERT IGNORE，可重复执行；
--   4. 文末自动把 7 个菜单授权给 role_code = 'admin' 的管理员角色（NOT EXISTS 幂等）。
-- =====================================================================
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. 一级菜单 + 6 个子菜单
-- ---------------------------------------------------------------------
INSERT IGNORE INTO sys_permission
(id, parent_id, name, url, component, component_name, redirect, menu_type, perms, perms_type,
 sort_no, always_show, icon, is_route, is_leaf, keep_alive, hidden, hide_tab, description,
 status, del_flag, rule_flag, create_by, create_time, update_by, update_time, internal_or_external)
VALUES
('wds_root', NULL, '武当山票务', '/wds', 'layouts/default/index', 'WdsTicket', '/wds/scenic',
 0, NULL, '1', 10.00, 0, 'ant-design:credit-card-outlined', 1, 0, 0, 0, 0,
 '武当山景区游客预约与票务管理系统', '1', 0, 0, 'admin', NOW(), NULL, NULL, 0),

('wds_menu_scenic', 'wds_root', '景点管理', '/wds/scenic', 'wds/scenic/List', 'WdsScenicList', NULL,
 1, 'wds:scenic:list', '1', 1.00, 0, 'ant-design:environment-outlined', 1, 1, 1, 0, 0,
 '景点表 wds_scenic 管理', '1', 0, 0, 'admin', NOW(), NULL, NULL, 0),

('wds_menu_ticketType', 'wds_root', '票种管理', '/wds/ticketType', 'wds/ticketType/List', 'WdsTicketTypeList', NULL,
 1, 'wds:ticketType:list', '1', 2.00, 0, 'ant-design:tags-outlined', 1, 1, 1, 0, 0,
 '票种表 wds_ticket_type 管理', '1', 0, 0, 'admin', NOW(), NULL, NULL, 0),

('wds_menu_ticketSlot', 'wds_root', '分时库存', '/wds/ticketSlot', 'wds/ticketSlot/List', 'WdsTicketSlotList', NULL,
 1, 'wds:ticketSlot:list', '1', 3.00, 0, 'ant-design:clock-circle-outlined', 1, 1, 1, 0, 0,
 '分时库存表 wds_ticket_slot 管理', '1', 0, 0, 'admin', NOW(), NULL, NULL, 0),

('wds_menu_order', 'wds_root', '订单管理', '/wds/order', 'wds/order/List', 'WdsOrderList', NULL,
 1, 'wds:order:list', '1', 4.00, 0, 'ant-design:profile-outlined', 1, 1, 1, 0, 0,
 '订单主表 wds_order 管理（主子表展开票明细）', '1', 0, 0, 'admin', NOW(), NULL, NULL, 0),

('wds_menu_orderItem', 'wds_root', '票明细', '/wds/orderItem', 'wds/orderItem/List', 'WdsOrderItemList', NULL,
 1, 'wds:orderItem:list', '1', 5.00, 0, 'ant-design:ticket-outlined', 1, 1, 1, 0, 0,
 '票明细表 wds_order_item 管理', '1', 0, 0, 'admin', NOW(), NULL, NULL, 0),

('wds_menu_verifyRecord', 'wds_root', '核销记录', '/wds/verifyRecord', 'wds/verifyRecord/List', 'WdsVerifyRecordList', NULL,
 1, 'wds:verifyRecord:list', '1', 6.00, 0, 'ant-design:safety-certificate-outlined', 1, 1, 1, 0, 0,
 '核销记录表 wds_verify_record 查询', '1', 0, 0, 'admin', NOW(), NULL, NULL, 0);

-- ---------------------------------------------------------------------
-- 2. 授权给 admin 角色（role_code = 'admin'）
--    覆盖一级菜单 + 6 个子菜单；NOT EXISTS 保证重复执行不会产生重复授权。
-- ---------------------------------------------------------------------
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip)
SELECT REPLACE(UUID(), '-', ''), r.id, p.id, NULL, NOW(), '127.0.0.1'
FROM sys_role r
JOIN sys_permission p
  ON p.id IN (
    'wds_root',
    'wds_menu_scenic',
    'wds_menu_ticketType',
    'wds_menu_ticketSlot',
    'wds_menu_order',
    'wds_menu_orderItem',
    'wds_menu_verifyRecord'
  )
WHERE r.role_code = 'admin'
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 执行后请退出登录重新进入（或清理权限缓存），左侧菜单即可看到「武当山票务」及其 6 个子菜单。
--
-- 【可选】若曾执行过旧版菜单脚本（含 "在线预约/门票核销" 2 个子菜单和按钮权限），可先执行以下清理再运行本脚本：
-- DELETE FROM sys_role_permission WHERE permission_id IN (SELECT id FROM sys_permission WHERE id LIKE 'wds\_%');
-- DELETE FROM sys_permission WHERE id LIKE 'wds\_%';
