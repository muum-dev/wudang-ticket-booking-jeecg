-- =====================================================================
-- 武当山景区游客预约与票务管理系统 - 权威表结构 DDL（MySQL 8）
-- 严格保留 6 张业务表：wds_scenic / wds_ticket_type / wds_ticket_slot /
--                       wds_order / wds_order_item / wds_verify_record
-- 不增删表、不修改表名、不改动表间外键关系
--
-- 注意：本脚本可重复执行。为了把 wds_ticket_type 升级到「套餐票」结构
-- （category_name / ticket_desc / advance_days / include_jinding / fee_desc），
-- 脚本开头会按外键顺序删除这 6 张业务表后重建，旧业务数据会一并清空，
-- 随后请重新执行 wds_seed_data.sql 灌入初始化数据。
--
-- 已有库增量升级（不重建表时手工执行一次）：
-- ALTER TABLE wds_ticket_type ADD COLUMN fee_desc varchar(500) NULL COMMENT '费用说明详情';
-- =====================================================================
SET NAMES utf8mb4;

DROP TABLE IF EXISTS wds_verify_record;
DROP TABLE IF EXISTS wds_order_item;
DROP TABLE IF EXISTS wds_order;
DROP TABLE IF EXISTS wds_ticket_slot;
DROP TABLE IF EXISTS wds_ticket_type;
DROP TABLE IF EXISTS wds_scenic;

CREATE TABLE wds_scenic (
  id varchar(32) NOT NULL COMMENT '主键',
  scenic_name varchar(100) NOT NULL COMMENT '景点名称',
  scenic_code varchar(30) NOT NULL COMMENT '景点编码',
  open_time time DEFAULT NULL, close_time time DEFAULT NULL,
  daily_capacity int DEFAULT NULL,
  status varchar(2) NOT NULL DEFAULT '1' COMMENT '1启用0停用',
  create_by varchar(32), create_time datetime, update_by varchar(32), update_time datetime,
  del_flag int(1) DEFAULT 0,
  PRIMARY KEY (id), UNIQUE KEY uk_scenic_code (scenic_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

CREATE TABLE wds_ticket_type (
  id varchar(32) NOT NULL COMMENT '主键',
  scenic_id varchar(32) NOT NULL COMMENT '所属景点ID',
  type_name varchar(80) NOT NULL, type_code varchar(30) NOT NULL,
  price decimal(10,2) NOT NULL,
  need_realname varchar(1) NOT NULL DEFAULT '1' COMMENT '1是0否',
  stock_mode varchar(10) NOT NULL DEFAULT 'SLOT' COMMENT 'SLOT按场次 GLOBAL全场通用',
  category_name varchar(50) DEFAULT NULL COMMENT '票种分类（套餐分类，如：成人票(含金顶)）',
  ticket_desc varchar(255) DEFAULT NULL COMMENT '套餐说明',
  advance_days int NOT NULL DEFAULT 0 COMMENT '提前预订天数：0当日可订，1提前1天',
  include_jinding varchar(1) NOT NULL DEFAULT '0' COMMENT '是否含金顶/需分时：1是0否',
  fee_desc varchar(500) DEFAULT NULL COMMENT '费用说明详情（含/不含金顶、观光巴士、可游景点范围）',
  status varchar(2) NOT NULL DEFAULT '1',
  create_by varchar(32), create_time datetime, update_by varchar(32), update_time datetime,
  del_flag int(1) DEFAULT 0,
  PRIMARY KEY (id), UNIQUE KEY uk_tt_code (type_code), KEY idx_tt_scenic (scenic_id),
  KEY idx_tt_category (category_name),
  CONSTRAINT fk_tt_scenic FOREIGN KEY (scenic_id) REFERENCES wds_scenic(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票种表（套餐票）';

CREATE TABLE wds_ticket_slot (
  id varchar(32) NOT NULL COMMENT '主键',
  scenic_id varchar(32) NOT NULL, ticket_type_id varchar(32) NOT NULL,
  biz_date date NOT NULL, start_time time NOT NULL, end_time time NOT NULL,
  capacity int NOT NULL, sold int NOT NULL DEFAULT 0, locked int NOT NULL DEFAULT 0,
  status varchar(2) NOT NULL DEFAULT '1',
  create_by varchar(32), create_time datetime, update_by varchar(32), update_time datetime,
  del_flag int(1) DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_slot_scope (ticket_type_id, biz_date, start_time),
  KEY idx_slot_date (biz_date), KEY idx_slot_scenic (scenic_id),
  CONSTRAINT fk_slot_tt FOREIGN KEY (ticket_type_id) REFERENCES wds_ticket_type(id),
  CONSTRAINT fk_slot_scenic FOREIGN KEY (scenic_id) REFERENCES wds_scenic(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分时库存表';

CREATE TABLE wds_order (
  id varchar(32) NOT NULL COMMENT '主键',
  order_no varchar(40) NOT NULL, contact_name varchar(60), contact_phone varchar(20),
  total_amount decimal(10,2) NOT NULL DEFAULT 0, pay_amount decimal(10,2) NOT NULL DEFAULT 0,
  order_status varchar(2) NOT NULL DEFAULT '0' COMMENT '0待支付1已支付2已核销3已退票4已取消',
  pay_time datetime,
  create_by varchar(32), create_time datetime, update_by varchar(32), update_time datetime,
  del_flag int(1) DEFAULT 0,
  PRIMARY KEY (id), UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_status (order_status), KEY idx_order_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

CREATE TABLE wds_order_item (
  id varchar(32) NOT NULL COMMENT '主键',
  order_id varchar(32) NOT NULL, slot_id varchar(32) DEFAULT NULL,
  ticket_type_id varchar(32) NOT NULL,
  visitor_name varchar(60), visitor_id_card varchar(30),
  verify_code varchar(64) NOT NULL,
  item_status varchar(2) NOT NULL DEFAULT '0' COMMENT '0未核销1已核销2已退票',
  verify_time datetime,
  create_by varchar(32), create_time datetime, update_by varchar(32), update_time datetime,
  del_flag int(1) DEFAULT 0,
  PRIMARY KEY (id), UNIQUE KEY uk_item_verify_code (verify_code),
  KEY idx_item_order (order_id), KEY idx_item_slot (slot_id),
  CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES wds_order(id),
  CONSTRAINT fk_item_slot FOREIGN KEY (slot_id) REFERENCES wds_ticket_slot(id),
  CONSTRAINT fk_item_tt FOREIGN KEY (ticket_type_id) REFERENCES wds_ticket_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票明细表';

CREATE TABLE wds_verify_record (
  id varchar(32) NOT NULL COMMENT '主键',
  order_item_id varchar(32) NOT NULL, verify_by varchar(32),
  verify_time datetime NOT NULL, verify_channel varchar(20) COMMENT 'GATE/HANDHELD/BACKEND',
  create_by varchar(32), create_time datetime,
  PRIMARY KEY (id), UNIQUE KEY uk_verify_item (order_item_id),
  CONSTRAINT fk_verify_item FOREIGN KEY (order_item_id) REFERENCES wds_order_item(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='核销记录表';

-- =====================================================================
-- 已有库增量升级（新库由上方 CREATE TABLE 直接包含 fee_desc，无需执行）
-- 若要在不重建表的情况下为旧库补充「费用说明」字段，请单独执行：
-- ALTER TABLE wds_ticket_type ADD COLUMN fee_desc varchar(500) NULL COMMENT '费用说明详情';
-- =====================================================================
