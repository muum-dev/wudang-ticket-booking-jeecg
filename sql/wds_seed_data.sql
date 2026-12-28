-- =====================================================================
-- 武当山票务 - 初始化数据（MySQL 8）
-- 执行顺序：wds_schema.sql -> wds_seed_data.sql -> wds_menu.sql
--
-- 说明：票种按真实「武当山门票预订」小程序结构写入「套餐票」：
--   1) 先清空 6 张业务表（按外键顺序 DELETE），避免旧南岩/紫霄/金顶孤立票、
--      130 元 GLOBAL 冲突票等历史数据残留；
--   2) wds_scenic 初始化武当山主景区（套餐票归属）+ 五龙景区（入口展示）；
--   3) wds_ticket_type 按 10 个分类写入 19 个套餐，含 ticket_desc 与 fee_desc：
--      · 成人票(提前订)：提前1天预订：成人票A票(全山票) ¥235，SLOT/含金顶/advance_days=1
--      · 成人票(含金顶)：当日预订 A票(全山票) ¥240、B票(不含紫霄) ¥229、入境游客票(港澳台) ¥240
--      · 成人票(不含金顶)：C票(含紫霄) ¥217、D票 ¥202，GLOBAL/不含金顶
--      · 老人学生(含金顶)：60-69岁老人票 ¥158、70岁以上老人票 ¥76、学生优惠票 ¥138
--      · 老人学生(不含金顶)：60-69岁老人/学生不含金顶票 ¥139、70岁以上老人不含金顶票 ¥76
--      · 优待人群(含金顶) ¥101 / 优待人群(不含金顶) ¥76
--      · 西北优惠：西北优惠套票(含金顶) ¥198 / (不含金顶) ¥168
--      · 索道票：金顶索道上行票 ¥80 / 下行票 ¥80 / 往返票 ¥150，SLOT
--      · 二次进山：二次进山登记票 ¥20，GLOBAL
--   4) 库存：
--      · 12 个 SLOT 套餐 × 未来 7 天 × 2 批次（08:00-12:00 / 12:00-17:00）
--        含金顶套餐：上午 7000 / 下午 5000；索道票：上午 4000 / 下午 4000
--        = 12 × 7 × 2 = 168 条
--      · 7 个 GLOBAL 不含金顶套餐 × 未来 7 天 × 全天库存池（00:00:00-23:59:59）
--        C票 20000、D票 15000、老人学生不含金顶 8000、70岁以上不含金顶 4000、
--        优待不含金顶 2000、西北不含金顶 3000、二次进山 5000
--        = 7 × 7 = 49 条
--      · 合计 217 条库存批次；id 使用 MD5(票种id|日期|开始时间) 固定 32 位
-- =====================================================================
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 0. 清空旧业务数据（按外键依赖顺序）
-- ---------------------------------------------------------------------
DELETE FROM wds_verify_record;
DELETE FROM wds_order_item;
DELETE FROM wds_order;
DELETE FROM wds_ticket_slot;
DELETE FROM wds_ticket_type;
DELETE FROM wds_scenic;

-- ---------------------------------------------------------------------
-- 1. 景点：武当山主景区（套餐票归属）+ 五龙景区（入口展示）
-- ---------------------------------------------------------------------
INSERT INTO wds_scenic
(id, scenic_name, scenic_code, open_time, close_time, daily_capacity, status,
 create_by, create_time, update_by, update_time, del_flag)
VALUES
('wds_scenic_wudang', '武当山',   'WUDANG', '07:00:00', '17:30:00', 20000, '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_scenic_wulong', '五龙景区', 'WULONG', '08:00:00', '17:00:00',  8000, '1', 'admin', NOW(), 'admin', NOW(), 0);

-- ---------------------------------------------------------------------
-- 2. 套餐票种（全部绑定主景区 wds_scenic_wudang）
--    include_jinding=1：含金顶/需分时；advance_days：提前预订天数
--    fee_desc：费用说明详情（含/不含金顶、景区观光巴士、可游景点范围）
-- ---------------------------------------------------------------------
INSERT INTO wds_ticket_type
(id, scenic_id, type_name, type_code, price, need_realname, stock_mode,
 category_name, ticket_desc, fee_desc, advance_days, include_jinding, status,
 create_by, create_time, update_by, update_time, del_flag)
VALUES
-- ============ 成人票(提前订) ============
('wds_tt_a_adv1', 'wds_scenic_wudang', '提前1天预订：成人票A票(全山票)', 'WD_A_ADV1', 235.00, '1', 'SLOT',
 '成人票(提前订)',
 '含大门票126元、金顶25元、景区观光巴士，提前1天预订优惠',
 '含景区大门票（含金顶、紫霄宫）、景区观光巴士；可游览金顶、紫霄宫、磨针井、太子坡、逍遥谷、南岩宫、泰常观、榔梅祠、朝天宫、雷神洞等全部景点，景区观光巴士景区内不限次乘坐。',
 1, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 成人票(含金顶) ============
('wds_tt_a_today', 'wds_scenic_wudang', '当日预订：成人票A票(全山票)', 'WD_A_TODAY', 240.00, '1', 'SLOT',
 '成人票(含金顶)',
 '含大门票126元、金顶25元、景区观光巴士，可游金顶、紫霄宫等全部景点',
 '含景区大门票（含金顶、紫霄宫）、景区观光巴士；可游览金顶、紫霄宫、磨针井、太子坡、逍遥谷、南岩宫、泰常观、榔梅祠、朝天宫、雷神洞等全部景点，景区观光巴士景区内不限次乘坐。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_b_today', 'wds_scenic_wudang', '成人票B票(不含紫霄)', 'WD_B_TODAY', 229.00, '1', 'SLOT',
 '成人票(含金顶)',
 '含大门票126元、金顶27元、景区观光巴士，不含紫霄景点',
 '含景区大门票（含金顶、不含紫霄）、景区观光巴士；可游览金顶、太子坡、逍遥谷、南岩宫等景点，景区观光巴士不限次乘坐；该票不包含紫霄景点，如需游玩紫霄景点则单独补票。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_inbound', 'wds_scenic_wudang', '入境游客票(港澳台)', 'WD_INBOUND', 240.00, '1', 'SLOT',
 '成人票(含金顶)',
 '入境游客及港澳台游客适用，含大门票126元、金顶25元、景区观光巴士',
 '含景区大门票（含金顶、紫霄宫）、景区观光巴士；入境游客及港澳台游客凭二维码或护照等有效证件购票入园，可游览金顶、紫霄宫、磨针井、太子坡、逍遥谷、南岩宫等全部景点，景区观光巴士不限次乘坐。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 成人票(不含金顶) ============
('wds_tt_c_today', 'wds_scenic_wudang', '成人票C票(含紫霄)', 'WD_C_TODAY', 217.00, '1', 'GLOBAL',
 '成人票(不含金顶)',
 '含大门票126元、紫霄15元、景区观光巴士，不含金顶，当日通用',
 '含景区大门票（含紫霄、不含金顶）、景区观光巴士；可游览紫霄宫、磨针井、太子坡、逍遥谷、南岩宫、泰常观等景点，景区观光巴士不限次乘坐；不含金顶，如需登金顶另行购票。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_d_today', 'wds_scenic_wudang', '成人票D票', 'WD_D_TODAY', 202.00, '1', 'GLOBAL',
 '成人票(不含金顶)',
 '含大门票126元、车票76元、景区观光巴士，不含金顶、不含紫霄',
 '含景区大门票126元、景区观光巴士车票76元（不含金顶、不含紫霄）；景区观光巴士不限次乘坐，可游览太子坡、逍遥谷、南岩宫等景点；如需登金顶或游紫霄宫请另行购票。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 老人学生(含金顶) ============
('wds_tt_elder_60', 'wds_scenic_wudang', '60-69岁老人票', 'WD_ELDER_60', 158.00, '1', 'SLOT',
 '老人学生(含金顶)',
 '60-69岁老人适用，含大门票63元、金顶12元、紫霄7元、景区观光巴士',
 '含大门票63元（半价）、金顶12元、紫霄7元、景区观光巴士；适用于60-69岁老人，凭本人身份证原件检票入园，可游览金顶、紫霄宫、南岩宫等景点，景区观光巴士不限次乘坐。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_elder_70', 'wds_scenic_wudang', '70岁以上老人票', 'WD_ELDER_70', 76.00, '1', 'SLOT',
 '老人学生(含金顶)',
 '70岁以上老人适用，门票通票全免，含景区观光巴士车票76元',
 '门票通票全免，含景区观光巴士车票76元；适用于70岁以上老人，凭本人身份证原件检票入园，可游览金顶、紫霄宫、南岩宫等全部景点，景区观光巴士不限次乘坐。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_student_jd', 'wds_scenic_wudang', '学生优惠票', 'WD_STUDENT_JD', 138.00, '1', 'SLOT',
 '老人学生(含金顶)',
 '全日制在校学生适用，含半价大门票63元、金顶优惠12元、景区观光巴士63元',
 '含半价大门票63元、金顶优惠12元、景区观光巴士63元；适用于全日制在校学生，凭本人学生证及身份证原件检票入园，可游览金顶、紫霄宫、南岩宫等景点，景区观光巴士不限次乘坐。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 老人学生(不含金顶) ============
('wds_tt_elder_base', 'wds_scenic_wudang', '60-69岁老人/学生不含金顶票', 'WD_ELDER_BASE', 139.00, '1', 'GLOBAL',
 '老人学生(不含金顶)',
 '60-69岁老人及学生适用，含半价大门票63元、景区观光巴士76元，不含金顶',
 '含半价大门票63元、景区观光巴士76元（不含金顶、不含紫霄）；适用于60-69岁老人及全日制在校学生，凭本人身份证或学生证检票入园，景区观光巴士不限次乘坐；如需登金顶请另行购票。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_elder70_base', 'wds_scenic_wudang', '70岁以上老人不含金顶票', 'WD_ELDER70_BASE', 76.00, '1', 'GLOBAL',
 '老人学生(不含金顶)',
 '70岁以上老人适用，门票全免，含景区观光巴士76元，不含金顶',
 '门票通票全免，含景区观光巴士车票76元（不含金顶）；适用于70岁以上老人，凭本人身份证原件检票入园，景区观光巴士不限次乘坐；如需登金顶请另行购票。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 优待人群(含金顶) ============
('wds_tt_priority_jd', 'wds_scenic_wudang', '优待人群票(含金顶)', 'WD_PRIORITY_JD', 101.00, '1', 'SLOT',
 '优待人群(含金顶)',
 '军人、残疾人、消防救援等优待人群免大门票，含金顶25元、景区观光巴士76元',
 '优待人群免大门票，含金顶25元、景区观光巴士76元；适用于现役军人、退役军人、残疾人、消防救援人员等优待人群，凭本人有效优待证件及身份证原件检票入园，可游览金顶、紫霄宫、南岩宫等景点，景区观光巴士不限次乘坐。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 优待人群(不含金顶) ============
('wds_tt_priority_base', 'wds_scenic_wudang', '优待人群票(不含金顶)', 'WD_PRIORITY_BASE', 76.00, '1', 'GLOBAL',
 '优待人群(不含金顶)',
 '军人、残疾人、消防救援等优待人群免大门票，含景区观光巴士76元，不含金顶',
 '优待人群免大门票，含景区观光巴士76元（不含金顶）；适用于现役军人、退役军人、残疾人、消防救援人员等优待人群，凭本人有效优待证件及身份证原件检票入园，景区观光巴士不限次乘坐。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 西北优惠 ============
('wds_tt_nw_jd', 'wds_scenic_wudang', '西北优惠套票(含金顶)', 'WD_NW_JD', 198.00, '1', 'SLOT',
 '西北优惠',
 '西北地区游客专属优惠，含大门票126元、金顶25元、景区观光巴士',
 '西北地区游客专属优惠套票，含大门票126元、金顶25元、景区观光巴士；适用于陕西、甘肃、宁夏、青海、新疆等西北地区游客，凭本人西北地区身份证原件检票入园，可游览金顶、紫霄宫、南岩宫等全部景点，景区观光巴士不限次乘坐。',
 0, '1', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_nw_base', 'wds_scenic_wudang', '西北优惠套票(不含金顶)', 'WD_NW_BASE', 168.00, '1', 'GLOBAL',
 '西北优惠',
 '西北地区游客专属优惠，含大门票126元、景区观光巴士，不含金顶',
 '西北地区游客专属优惠套票，含大门票126元、景区观光巴士（不含金顶）；适用于陕西、甘肃、宁夏、青海、新疆等西北地区游客，凭本人西北地区身份证原件检票入园，景区观光巴士不限次乘坐；如需登金顶请另行购票。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 索道票 ============
('wds_tt_cable_up', 'wds_scenic_wudang', '金顶索道上行票', 'WD_CABLE_UP', 80.00, '1', 'SLOT',
 '索道票',
 '金顶索道上行（单程），按所选时段乘坐，不含景区大门票',
 '金顶索道上行票（单程），不含景区大门票及景区观光巴士；适用于已购买景区门票的游客，按所选时段乘坐，凭本人身份证原件检票乘坐索道。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_cable_down', 'wds_scenic_wudang', '金顶索道下行票', 'WD_CABLE_DOWN', 80.00, '1', 'SLOT',
 '索道票',
 '金顶索道下行（单程），按所选时段乘坐，不含景区大门票',
 '金顶索道下行票（单程），不含景区大门票及景区观光巴士；适用于已购买景区门票的游客，按所选时段乘坐，凭本人身份证原件检票乘坐索道。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
('wds_tt_cable_round', 'wds_scenic_wudang', '金顶索道往返票', 'WD_CABLE_ROUND', 150.00, '1', 'SLOT',
 '索道票',
 '金顶索道往返（上行+下行），按所选时段乘坐，不含景区大门票',
 '金顶索道往返票（上行+下行），不含景区大门票及景区观光巴士；适用于已购买景区门票的游客，按所选时段乘坐，凭本人身份证原件检票乘坐索道。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0),
-- ============ 二次进山 ============
('wds_tt_reentry', 'wds_scenic_wudang', '二次进山登记票', 'WD_REENTRY', 20.00, '1', 'GLOBAL',
 '二次进山',
 '已购主景区门票游客二次进山登记，含景区观光巴士，3日内有效',
 '二次进山登记票，含景区观光巴士乘坐及二次进山登记服务；适用于已购主景区门票的游客，凭本人身份证原件及原门票在3日内办理二次进山，景区观光巴士不限次乘坐。',
 0, '0', '1', 'admin', NOW(), 'admin', NOW(), 0);

-- ---------------------------------------------------------------------
-- 3.1 分时库存（SLOT 套餐）：未来 7 天 × 上午 08:00-12:00 / 下午 12:00-17:00
--     含金顶套餐：上午 7000 / 下午 5000；索道票：上午 4000 / 下午 4000
-- ---------------------------------------------------------------------
INSERT INTO wds_ticket_slot
(id, scenic_id, ticket_type_id, biz_date, start_time, end_time, capacity, sold, locked, status,
 create_by, create_time, update_by, update_time, del_flag)
SELECT
    MD5(CONCAT(tt.id, '|', d.biz_date, '|', s.start_time)) AS id,
    tt.scenic_id,
    tt.id                                                  AS ticket_type_id,
    d.biz_date,
    s.start_time,
    s.end_time,
    CASE
        WHEN tt.type_code LIKE 'WD_CABLE%' AND s.start_time = '08:00:00' THEN 4000
        WHEN tt.type_code LIKE 'WD_CABLE%' THEN 4000
        WHEN s.start_time = '08:00:00' THEN 7000
        ELSE 5000
    END                                                    AS capacity,
    0                                                      AS sold,
    0                                                      AS locked,
    '1'                                                    AS status,
    'admin', NOW(), 'admin', NOW(), 0
FROM wds_ticket_type tt
CROSS JOIN (
    SELECT (CURDATE() + INTERVAL 0 DAY) AS biz_date
    UNION ALL SELECT (CURDATE() + INTERVAL 1 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 2 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 3 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 4 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 5 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 6 DAY)
) d
CROSS JOIN (
    SELECT '08:00:00' AS start_time, '12:00:00' AS end_time
    UNION ALL
    SELECT '12:00:00' AS start_time, '17:00:00' AS end_time
) s
WHERE tt.stock_mode = 'SLOT'
  AND tt.del_flag = 0;

-- ---------------------------------------------------------------------
-- 3.2 全天库存池（GLOBAL 不含金顶套餐）：未来 7 天 × 00:00:00-23:59:59
--     前端仅选择游玩日期；后端按票种 + 日期解析该池并走条件 UPDATE 原子锁定
-- ---------------------------------------------------------------------
INSERT INTO wds_ticket_slot
(id, scenic_id, ticket_type_id, biz_date, start_time, end_time, capacity, sold, locked, status,
 create_by, create_time, update_by, update_time, del_flag)
SELECT
    MD5(CONCAT(tt.id, '|', d.biz_date, '|', '00:00:00')) AS id,
    tt.scenic_id,
    tt.id                                                AS ticket_type_id,
    d.biz_date,
    '00:00:00'                                           AS start_time,
    '23:59:59'                                           AS end_time,
    CASE
        WHEN tt.type_code = 'WD_C_TODAY' THEN 20000
        WHEN tt.type_code = 'WD_D_TODAY' THEN 15000
        WHEN tt.type_code = 'WD_ELDER_BASE' THEN 8000
        WHEN tt.type_code = 'WD_ELDER70_BASE' THEN 4000
        WHEN tt.type_code = 'WD_PRIORITY_BASE' THEN 2000
        WHEN tt.type_code = 'WD_NW_BASE' THEN 3000
        WHEN tt.type_code = 'WD_REENTRY' THEN 5000
        ELSE 5000
    END                                                  AS capacity,
    0                                                    AS sold,
    0                                                    AS locked,
    '1'                                                  AS status,
    'admin', NOW(), 'admin', NOW(), 0
FROM wds_ticket_type tt
CROSS JOIN (
    SELECT (CURDATE() + INTERVAL 0 DAY) AS biz_date
    UNION ALL SELECT (CURDATE() + INTERVAL 1 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 2 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 3 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 4 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 5 DAY)
    UNION ALL SELECT (CURDATE() + INTERVAL 6 DAY)
) d
WHERE tt.stock_mode = 'GLOBAL'
  AND tt.del_flag = 0;
