# 武当山票务系统 · 完整 JeecgBoot 本地工程说明

本目录现在是**可直接启动的完整 JeecgBoot 工程**（官方底座 + 武当山票务业务模块），不再是只含业务源码的目录树或精简运行壳。

## 1. 目录结构

| 路径 | 说明 |
|---|---|
| `jeecg-boot/` | **完整后端**：JeecgBoot v3.9.6（`jeecg-boot-base-core`、`jeecg-module-system`、`jeecg-boot-module`、`jeecg-server-cloud`、`db/` 官方初始化 SQL、根 `pom.xml`）；wds 模块位于 `jeecg-module-system/jeecg-system-biz/src/main/java/org/jeecg/modules/wds`，Mapper XML 位于 `.../resources/org/jeecg/modules/wds/mapper` |
| `jeecgboot-vue3/` | **完整前端**：JeecgBoot 官方 vue3 前端（Vue 3 + Vite 5 + ant-design-vue 4 + TypeScript）；wds 页面位于 `src/views/wds/` |
| `sql/` | 业务 SQL：`wds_schema.sql`（6 张表，含 `category_name / ticket_desc / advance_days / include_jinding / fee_desc` 套餐字段，含旧库 ALTER 注释）、`wds_seed_data.sql`（v4：清空 6 张业务表后写入 2 景点 / 10 分类 19 个武当山套餐票种 / 217 条库存批次）、`wds_menu.sql`（武当山票务 + 6 个子菜单，授权 admin） |
| `wds-local/` | 本地运行环境：MySQL 8.0 独立实例数据目录（3307）、Redis 5.0（`redis/`）；此前的独立演示壳（`backend/`、`frontend/`）仅作历史保留，**当前完整工程不依赖它** |
| `start-full-*.bat` | 完整工程一键启动脚本 |
| `wds_delivery.zip` | 早些时候打包的业务代码交付包（不含官方底座） |

## 2. 版本

- 后端：JeecgBoot **v3.9.6**（Spring Boot 4.1.0、JDK 17、MyBatis-Plus 3.5.16、Spring Security 7.1、Druid、Quartz、Flyway）
- 前端：jeecgboot-vue3 官方 master（Vite 5.4.21、Vue 3.5.x、ant-design-vue 4.x、pnpm 12）
- 业务模块：wds（6 张业务表，主子表订单，原子条件 UPDATE 防超卖）

## 3. 本地环境与端口

| 服务 | 地址 | 说明 |
|---|---|---|
| MySQL 8.0.46 | `127.0.0.1:3307` | 项目内独立实例（`wds-local/mysql/my.ini`，数据目录 `wds-local/mysql/data`），用户 `root`，密码见环境变量 `WDS_DB_PASSWORD`（不要提交真实密码），库名 **`jeecg-boot`** |
| Redis 5.0.14 | `127.0.0.1:6379` | `wds-local/redis/`（Windows 版），JeecgBoot 登录验证码 / 令牌 / 字典缓存依赖，**必须先启动** |
| 后端 | http://127.0.0.1:8080/jeecg-boot | Swagger：http://127.0.0.1:8080/jeecg-boot/doc.html |
| 前端 | http://127.0.0.1:3100/ | admin / 123456 + 图形验证码（登录页默认已填账号密码） |

> 当前四项服务均已启动（MySQL 3307 / Redis 6379 / 后端 8080 / 前端 3100）；如重启机器后需重新启动，先设置环境变量 `WDS_DB_PASSWORD`（数据库密码）再双击 `start-full-all.bat` 即可。

## 4. 数据库初始化（已完成）

库 `jeecg-boot` 内已有：
- JeecgBoot 官方表 **143 张**（`jeecg-boot/db/jeecgboot-mysql-5.7.sql`，含 4 个默认用户、652 条系统菜单权限、Flyway 历史记录）
- wds 业务表 6 张：`wds_scenic`、`wds_ticket_type`、`wds_ticket_slot`、`wds_order`、`wds_order_item`、`wds_verify_record`
- 业务初始化数据（v2 票种结构）：3 个景点（金顶 JINDING / 紫霄 ZIXIAO / 南岩 NANYAN）、9 个票种（均需实名）：
  - 金顶：金顶基础门票 `JD_BASE`（GLOBAL，130）、金顶优惠票（学生/老人）`JD_DISCOUNT`（GLOBAL，65）、金顶上午票 `JD_AM`（SLOT，27）、金顶下午票 `JD_PM`（SLOT，27）、金顶索道票 `JD_CABLE`（SLOT，80）
  - 紫霄：紫霄基础门票 `ZX_BASE`（SLOT，30）、紫霄优惠票（学生/老人）`ZX_DISCOUNT`（SLOT，15）
  - 南岩：南岩基础门票 `NY_BASE`（SLOT，30）、南岩优惠票（学生/老人）`NY_DISCOUNT`（SLOT，15）
  - 库存 112 条：7 个 SLOT 票种 × 未来 7 天 × 上午 08:00-12:00 / 下午 12:00-17:00 = 98 条（容量按票种区分：基础/分时 7000/5000，索道 3000/2000，优惠票 2000/1000）；2 个 GLOBAL 票种 × 未来 7 天 × 全天库存池 00:00:00-23:59:59 = 14 条（金顶基础门票 12000/天、金顶优惠票 3000/天）
- 菜单：`sys_permission` 新增 7 条（`wds_root` 武当山票务 + `wds_menu_scenic/ticketType/ticketSlot/order/orderItem/verifyRecord`），`sys_role_permission` 为 admin 授权 7 条
- 订单 / 票明细 / 核销记录：0 条；所有时段 `sold=0, locked=0`（干净初始态）

> `sql/wds_seed_data.sql` 已内置清空旧 `wds_` 六张业务表（按外键顺序 `TRUNCATE`）后再重建的步骤：从旧版 4 票种（仅金顶有票种）升级到 v2 时**需要重新执行该脚本**，无需先手工清空；若库中已有需保留的订单/核销记录请先备份。

重新导入（如需，先把 `WDS_DB_PASSWORD` 设为你的数据库密码；示例使用占位符 `<WDS_DB_PASSWORD>`）：
```bat
"D:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h127.0.0.1 -P3307 -uroot -p<WDS_DB_PASSWORD> --default-character-set=utf8mb4 < jeecg-boot\db\jeecgboot-mysql-5.7.sql
"D:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h127.0.0.1 -P3307 -uroot -p<WDS_DB_PASSWORD> --default-character-set=utf8mb4 jeecg-boot < sql\wds_schema.sql
"D:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h127.0.0.1 -P3307 -uroot -p<WDS_DB_PASSWORD> --default-character-set=utf8mb4 jeecg-boot < sql\wds_seed_data.sql
"D:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h127.0.0.1 -P3307 -uroot -p<WDS_DB_PASSWORD> --default-character-set=utf8mb4 jeecg-boot < sql\wds_menu.sql
```

## 5. 相对官方源码的本地化改动

1. `jeecg-boot/jeecg-module-system/jeecg-system-start/src/main/resources/application-dev.yml`
   - 数据源：`127.0.0.1:3306/jeecg-boot`、`root/root` → `127.0.0.1:3307/jeecg-boot`、用户 `root`、密码 `${WDS_DB_PASSWORD:your_mysql_password}`（占位符，启动前请设置环境变量 `WDS_DB_PASSWORD`，勿提交真实密码）
   - Redis 保持 `127.0.0.1:6379` 无密码
   - `jeecg.shiro.excludeUrls` 追加 7 个前台/核销接口，使 `/wds/booking`、`/wds/verify` 免登录即可调用（不改业务逻辑、不改库）：
     `/wds/wdsScenic/listEnabled`、`/wds/wdsTicketType/listByScenic`、`/wds/wdsTicketSlot/available`、`/wds/wdsOrder/place`、`/wds/wdsOrder/pay`、`/wds/wdsOrder/cancel`、`/wds/wdsOrderItem/verify`
2. `jeecgboot-vue3/.env.development`：`VITE_USE_MOCK = false`（走真实后端 `/jeecgboot -> http://localhost:8080/jeecg-boot`）
3. `jeecgboot-vue3/package.json`：`vue-router` 由 `^4.3.0` 锁定为 **`4.3.3`**（官方 lockfile 版本；vue-router 4.6 会因官方 404 路由父子同名定义直接抛错导致白屏）
4. `jeecgboot-vue3/.npmrc` / `pnpm-workspace.yaml`：允许依赖构建脚本（pnpm 12 的 `allowBuilds`）
5. `jeecgboot-vue3/src/router/routes/index.ts`：新增两条**顶级静态路由**（不套后台 Layout，不出现左侧菜单），`meta.ignoreAuth = true`
   - `/wds/booking` → `views/wds/booking/index.vue`（游客预约前台）
   - `/wds/verify` → `views/wds/verify/index.vue`（核销工作台）
   - `sql/wds_menu.sql` 严格保持「1 个一级菜单 + 6 个子菜单」，前台页面不占后台菜单
6. `jeecgboot-vue3/src/router/guard/permissionGuard.ts`：`whitePathList` 加入 `/wds/booking`、`/wds/verify`（末尾斜杠自动归一化），免登录直接进入，不再被重定向到 `/login`
7. 前台页面独立化与视觉优化（仅前端）：
   - `views/wds/booking/index.vue`：新增独立品牌顶栏（门票预约 / 核销工作台 / 后台管理 三入口切换）、页脚、`min-height:100vh` 全屏背景
   - `views/wds/verify/index.vue`：同一套品牌顶栏；核销失败细分为「已核销（琥珀色提示）」/「无效码」/「其他失败」三种结果态，成功态展示游客、票种、景点、时段、核销码、订单号、操作人
8. 整体视觉与交互升级（**仅前端 `src/views/wds/`，未改数据库、未改后端 API 路径/DTO/VO、未改业务逻辑**）：
   - 新增 3 个公共文件：`shared/admin.css`（后台统一主题：墨绿主色 `#0f5132` + 金色点缀、卡片/页头/筛选面板/等宽数字/金额/余量进度条/操作列/展开票明细样式，全部以 `.wds-admin-page` 作用域前缀隔离）、`shared/stats.ts`（`fetchAllRecords` 逐页拉全量、`countBy` 取 total 做状态计数、`formatCount` 千分位）、`shared/StatCards.vue`（通用统计卡，支持 8 种色调、可点击筛选与选中态）
   - 6 个后台页面 `scenic / ticketType / ticketSlot / order / orderItem / verifyRecord` 的 `List.vue` 重写 + `data.ts` 列调整：顶部统计卡（景点 4 / 票种 4 / 库存 4 / 订单 6（可点击按状态筛选）/ 票明细 4 / 核销记录 5）、筛选区统一 `a-form layout="vertical"` + `a-row :gutter="16"` + `a-col`、表格补齐关键列并设置 `scroll.x`（操作列 `fixed: 'right'`）、危险操作 `a-popconfirm` + 红色确认按钮 + 二次确认文案、`a-empty` 空态（有筛选时提供「清空筛选条件」）、loading、分页回退
   - 分时库存页：剩余列 = 数字 + 进度条，状态按语义着色（可售绿 / 余量紧张橙 / 已售罄红 / 停售灰）；已有售出或锁定的批次禁用删除并提示
   - 订单管理页：主子表展开票明细（点行展开，操作列 `@click.stop` 不误触发），票明细含游客、脱敏证件号、票种、游玩日期、时段、等宽核销码、票状态 tag、核销时间
   - 游客预约前台：横幅新增副标题「实名制分时预约 · 金顶分时限量」；票种卡显示 `按场次 SLOT / 全场通用 GLOBAL` 与 `需实名 / 免实名` 标签；时段卡显示 `08:00-12:00`、总容量、已订、剩余（`capacity-sold-locked`）、余量进度条，售罄置灰禁用并标「已售罄」，余量紧张（剩余 < 500 或占比 ≤ 10%）橙色提示并默认跳过；联系人 / 游客实名行内错误提示（实名票种必填姓名与 18 位身份证、同单证件号不可重复）；日期时段默认选中首个有余量时段；整页**唯一主按钮**固定在右侧预约摘要底部（步骤 0/1 为「下一步：选择日期与时段 / 填写游客实名」，步骤 2 为「提交预约 · 立即下单（¥xx）」，未勾选须知禁用并提示，勾选后若联系人或实名未填完整实时提示待完善项数，点击后走 `validateStep2` 逐项提示 + 行内错误并滚动定位到第一个错误字段）；左侧只负责表单与「上一步」，不显示提交按钮、不重复显示合计；窄屏（≤1024px）改为表单在上、摘要（含唯一提交按钮）在下的上下排列，预订须知保持可见
   - 核销工作台：失败态按后端文案细分为 已核销（琥珀）/ 无效码（红）/ 已退票（红）/ 待支付（橙）/ 已取消（橙）/ 其他；最近核销记录保留 8 条并展示票种、核销码、渠道 tag 与完整核销时间
   - `tsconfig.wds.json`：临时限定范围的 `vue-tsc` 配置（官方底座 TS 4.9.5 全量检查会栈溢出，用该配置检查 `src/views/wds/**`）
9. 票种结构、下单校验与预约页交互重构（v2，前端 `views/wds/` + 后端 `wds` 模块 Service/Controller/Mapper + `sql/wds_seed_data.sql`；表结构/接口路径/核心字段不变）：
   - 种子数据：`wds_seed_data.sql` 清空旧数据并重建为 3 景点 / 9 票种 / 112 条库存（详见第 4 节）；紫霄、南岩各有基础票 + 优惠票，金顶有基础票、上午票、下午票、索道票、优惠票
   - 票种查询：`WdsTicketTypeMapper.xml#selectEnabledTypes` 带 `scenicId` 时返回 `tt.scenic_id = #{scenicId} OR tt.stock_mode = 'GLOBAL'`（本景点优先排序），GLOBAL 全场通用票不再因 scenic_id 过滤丢失；同时把 `sc.scenic_name AS scenicName` 修正为 `sc.scenic_name`，`scenicName` 字段现由 SQL 正常映射（前端票种页兜底映射仍保留）
   - 库存查询：`GET /wds/wdsTicketSlot/available` 新增可选参数 `includeAll`（默认 false 保持旧行为），true 时返回已售罄/已关闭批次；`selectGlobalPool` 不再过滤 status，由 `resolveSlot` 区分「已关闭」与「未配置」；预约页统一带 `includeAll=true` 拉取并按 `可预约 / 余量紧张 / 已售罄 / 已关闭` 展示与置灰禁用
   - 下单校验：`WdsOrderServiceImpl.placeOrder` 改为「校验阶段 → 条件 UPDATE 锁定阶段」两段式；新增联系人/游客姓名长度 2-30、11 位手机号、18 位身份证（末位可 X，`WdsConstants.ID_CARD_REGEX` 收紧）校验；同一订单内重复证件号购买同票种拒绝；同票种 + 同游玩日期 + 同身份证号已存在有效预约（待支付/已支付/已核销，按 `wds_order_item + wds_order + wds_ticket_slot.biz_date` 统计，新增 `countActivePurchase`）拒绝并返回明确文案，事务回滚；库存扣减仍为条件 UPDATE `lockStock` 原子扣减
   - 预约页 `booking/index.vue`：票种按「本景点票种 / 全场通用票（GLOBAL·其他景点）」分组展示并带 `基础门票 / 分时门票 / 索道票 / 优惠票` 类型标签；时段卡展示总容量/已订/剩余/进度条与状态标签（可预约/余票紧张/已售罄/已关闭），售罄与关闭置灰不可选；GLOBAL 票展示全天库存池余量；新增「刷新余量」按钮 + 每 20 秒静默自动刷新 + `最近刷新 HH:mm:ss`；点击进入下一步与提交前均静默刷新并校验库存/余量，提交前余量不足或售罄直接拦截，后端失败原因同时用 toast + 摘要区错误条持久展示；摘要新增 `数量 / 库存状态（含实时余量）/ 预约须知（已勾选/未勾选）` 并随游客增删、票种/日期/时段实时联动；整页唯一主按钮仍在摘要底部，左侧仅「上一步」
   - 验收脚本 `.verify/frontend/booking-v2-e2e.mjs`（截图 `.verify/frontend/shots/v2/`）全流程通过；详见第 8 节

另外注入了 wds 业务代码（原本就是交付的源码路径，未改动官方文件）：`org.jeecg.modules.wds`（56 个 Java 文件 + 6 个 Mapper XML）、`src/views/wds`（9 个目录）。

## 6. 启动与构建

一键启动（MySQL → Redis → 后端 → 前端，各开一个窗口）：
```bat
start-full-all.bat
```
或单独启动：
```bat
wds-local\start-mysql.bat        & rem MySQL 3307
start-full-redis.bat             & rem Redis 6379
start-full-backend.bat           & rem 后端 8080
start-full-frontend.bat          & rem 前端 3100
```

重新构建后端（首次需下载较多依赖）：
```bat
cd jeecg-boot
"C:\Users\30520\WorkBuddy\tools\apache-maven-3.9.16\bin\mvn.cmd" -DskipTests clean package -pl jeecg-module-system/jeecg-system-start -am
```
前端依赖已安装，开发模式 `cd jeecgboot-vue3 && pnpm dev`；生产构建 `pnpm build`（产物 `jeecgboot-vue3/dist/`，本轮已重新构建成功）；如重装依赖：`pnpm install --registry=https://registry.npmmirror.com`。

## 7. 三个入口（均可直接访问）

| 入口 | 地址 | 说明 |
|---|---|---|
| 1. 游客预约前台 | http://127.0.0.1:3100/wds/booking | **免登录直接打开**；独立前台布局、无后台左侧菜单；景点 → 票种（SLOT/GLOBAL、实名/免实名）→ 日期/上午下午时段卡（总容量、剩余、进度条、售罄禁用）→ 游客实名（行内校验）→ 勾选预约须知 → 提交预约 / 模拟支付出票 |
| 2. 核销工作台 | http://127.0.0.1:3100/wds/verify | **免登录直接打开**；大号核销码输入框自动聚焦；结果大状态卡：绿「核销成功」/ 琥珀「已核销」/ 红「无效码 · 已退票」/ 橙「待支付 · 已取消」，展示游客、票种、景点、时段、核销码与订单号；下方最近核销记录（含渠道 tag 与时间） |
| 3. 后台管理端 | http://127.0.0.1:3100/ | JeecgBoot 登录（admin / 123456 + 图形验证码）→ 左侧「武当山票务」6 个菜单：景点管理 / 票种管理 / 分时库存 / 订单管理（可点击状态统计卡筛选、点行展开票明细）/ 票明细 / 核销记录；每页顶部统计卡 + 统一栅格筛选区 + 语义色状态 tag |

前台两页的顶部导航可在「门票预约 / 核销工作台 / 后台管理」之间互相切换。

## 8. 已验证结果

- 后端 Maven 全量构建成功（`jeecg-boot-base-core`、`jeecg-boot-module-airag`、`jeecg-system-biz`（含 wds）、`jeecg-module-demo`、`jeecg-system-start` 全部 SUCCESS，产物 `jeecg-module-system/jeecg-system-start/target/jeecg-system-start-3.9.6.jar`）
- 完整后端启动成功（8080），`/sys/login`（admin/123456 + 验证码）登录成功，菜单接口返回「武当山票务」+ 6 个子菜单
- 前端 `pnpm dev`（3100）启动成功；Edge 无头浏览器 E2E：登录 → 6 个 wds 后台页面全部渲染并出数据 → `/wds/booking`、`/wds/verify` 正常
- 完整工程内真实业务链路（带登录令牌）：
  - SLOT 票下单锁库存（locked+2）→ 支付（sold+2，locked 归零）→ 核销成功（`verify_by=admin`）→ 重复核销被拒（"该票已核销，请勿重复核销"）→ 部分核销后退票被拒 → 第二张核销成功、写入核销记录
  - GLOBAL 景区大门票：不选时段下单（`slot_id=NULL`）→ 支付 → 退票成功，订单状态变为已退款
  - SLOT 票下单后取消：锁定库存归还（locked 恢复），订单状态变为已取消
  - `/wds/wdsOrder/list` 返回记录带 `orderItems`（主子表）
- 测试数据已清理，业务库回到「3 景点 / 4 票种 / 42 库存 / 0 订单 / 0 票明细 / 0 核销记录」
- 三入口拆分后（`.verify/frontend/public-routes.mjs`，无登录态新会话 + 接口 Mock）：
  - `/wds/booking` 直接打开，不跳登录、无后台侧栏；景点 3 → 选金顶/金顶上午票 → 时段余量 6856/4758 → 填实名 → 下单（`POST /wds/wdsOrder/place`）→ 模拟支付出票，全流程通过
  - `/wds/verify` 直接打开；核销成功（展示 张三 / 金顶上午票 / 金顶 · 08:00-12:00）、已核销、无效码 三态全部按预期展示
  - 前端生产构建 `pnpm build` 成功（`jeecgboot-vue3/dist/`，含 `booking-*.js` / `verify-*.js`）；后端重新 `mvn package` 成功（`jeecg-system-start-3.9.6.jar` 内 `application-dev.yml` 已含 7 条放行路径）
- 真实匿名联调复验（`.verify/frontend/anon-real.mjs`，**不带任何 token** 直连 8080 `/jeecg-boot`，MySQL/Redis/后端均已启动）：
  - 放行的 7 个接口全部 `200 success=true`：`wdsScenic/listEnabled`（3 条）、`wdsTicketType/listByScenic`（3 条：金顶上午票/下午票/索道票）、`wdsTicketSlot/available`（2 个时段 7000/5000）、`wdsOrder/place`（`locked 0→1`）、`wdsOrder/pay`（`locked 1→0, sold 0→1`）、`wdsOrderItem/verify`（成功，二次核销返回“该票已核销，请勿重复核销”；无效码返回“核销码无效，未找到对应门票”）、`wdsOrder/place`+`cancel`（`locked 1→0` 释放）
  - 未放行的后台接口仍 `401 token为空!`：`/wds/wdsOrder/list`、`/wds/wdsScenic/list`、`/wds/wdsVerifyRecord/list`
  - 前端代理 `http://127.0.0.1:3100/jeecgboot/wds/wdsScenic/listEnabled` 返回 200 / 3 条
  - 真实浏览器（`.verify/frontend/real-open.mjs`，无 Mock、无登录态）：`/wds/booking` 不跳登录、无侧栏、3 景点/3 票种/2 时段余量正常；`/wds/verify` 直接打开，页面无 4xx 请求
  - 复验产生的测试订单/核销记录已清理，业务库回到「3 景点 / 4 票种 / 42 库存 / 0 订单 / 0 票明细 / 0 核销记录，`sold=locked=0`」
- 视觉与交互升级验收（`.verify/frontend/upgrade-e2e.mjs`，Edge 无头浏览器，截图在 `.verify/frontend/shots/upgrade/`；初始库为 0 订单 / 0 票明细 / 0 核销 / `sold=locked=0`，3 景点 / 4 票种 / 42 库存）：
  - 类型检查：`vue-tsc --noEmit -p tsconfig.wds.json` 中 `src/views/wds/` 错误数 **0**；生产构建 `pnpm build` 成功（exit 0）
  - `/wds/booking`（匿名）：不跳登录、无后台侧栏；顶栏「门票预约 / 核销工作台 / 后台管理」；标题「武当山景区预约」+ 副标题「实名制分时预约 · 金顶分时限量」；3 景点；票种卡含 `按场次 SLOT`、`需实名`；2 个时段卡含 `总容量 7,000 / 已订 0 / 剩余 7,000`、进度条 100%；未勾选须知时「提交预约」与汇总 CTA 均禁用；勾选后空表单提交出现 4 条行内错误（联系人姓名/手机号/游客姓名/身份证号）；下单 → 待支付（订单号 + 等宽核销码）→ 模拟支付 → 出票成功（展示订单号与核销码）；订单 B（李四）同流程完成
  - `/wds/verify`（匿名）：自动聚焦、直接打开；核销订单 A 成功（绿色 `wds-result-success`，展示 张三 / 金顶上午票 / 金顶 · 08:00-12:00 / 核销码与订单号），最近核销记录出现「张三 · 金顶上午票 / 后台 tag / 完整时间」；重复核销 → 琥珀色「该票已核销」；无效码 → 红色「未找到对应门票」；已退票 → 红色「该门票已退票 … 库存已自动回补」
  - 后台（admin / 123456 + 验证码，`/dashboard/analysis` 登录成功）：6 页统计卡数量 景点 4 / 票种 4 / 库存 4 / 订单 6 / 票明细 4 / 核销记录 5；库存统计「42 批 / 252,000 张 / 已售 2 张 / 可售余量 251,998 张」；订单统计「总数 2 / 已支付 1 / 已核销 1 / 已退票 0」；核销记录统计「总数 1 / 今日 1 / 后台 BACKEND 1」
  - 订单页点击李四订单行展开票明细（李四 / `420********1234` / 金顶上午票 / 2026-12-28 / 08:00-12:00 / 等宽核销码 / 未核销 / 核销时间 `-`）；退票二次确认后行状态变「已退票」；该订单对应时段 `sold` 由 2 回落为 1（订单 A 已核销的 1 张保留），验证退票库存回补；点击「已退票」统计卡后列表仅剩 2 行且状态筛选联动为「已退票」
  - 票种页「所属景点」修复：后端 `WdsTicketTypeMapper.xml` 的 `sc.name AS scenicName` 与 `resultMap` 列名 `scenic_name` 不一致导致 `scenicName` 返回空；在前端用景点列表（`listScenics` 全量）建立 `scenicId → scenicName` 映射兜底，页面已正确显示 金顶 / 南岩，**未改后端 SQL**
  - 验收产生的测试数据已清理，业务库回到干净初始态（3 景点 / 4 票种 / 42 库存 / 0 订单 / 0 票明细 / 0 核销记录，`sold=locked=0`）
- 预约页「单一主按钮」布局优化（仅 `views/wds/booking/index.vue` + 验收脚本；不改后端接口与下单逻辑）：
  - 删除左侧表单底部的橙色「提交预约 · 锁定库存（¥xx）」按钮，以及步骤 0/1 左侧的「下一步」按钮；左侧各步骤仅保留「上一步」，不再展示任何合计金额
  - 右侧「预约摘要」保留 景点 / 票种 / 游玩日期 / 入园时段 / 游客人数 / 票面单价 / 合计 / 预订须知 / 协议勾选；底部 CTA 为全页唯一主按钮，步骤 2 文案统一为「提交预约 · 立即下单（¥27.00）」
  - 未勾选协议：按钮禁用 + 提示「勾选同意《预约须知》后可提交预约」；勾选后若联系人/游客实名不完整：实时提示「还有 N 项联系人或游客实名信息未完善，点击提交后将逐项提示并定位」，点击仍调用原 `submitOrder` → `validateStep2`（行内错误 + `scrollIntoView` 定位首个错误）；信息完整时提示自动消失
  - 窄屏（≤1024px）：去掉摘要 `order:-1`，改为表单在上、摘要在下，保留预订须知；≤680px 摘要行单列
  - 复验（`.verify/frontend/upgrade-e2e.mjs` 更新版）：步骤 0/1/2 每屏仅 1 个主按钮（`button:has-text("提交预约")` 计数 = 1，左侧 0 个）；左侧步骤 2 仅「上一步」且无「合计/¥27.00」；勾选前按钮禁用、勾选后启用并提示 4 项待完善 → 点击后 4 条行内错误；填完后提示消失并成功下单支付（订单号 + 核销码）、订单 B 退票后时段 `sold` 由 2 回落 1；390×844 窄屏 `stacked=true`、无横向溢出（`overflowX=0`）、提交按钮宽 324px 且仅 1 个；后台 6 页与核销三态回归通过；`vue-tsc -p tsconfig.wds.json` 中 wds 错误 0；`pnpm build` 成功；测试数据已清理回初始态
- 票种结构与下单校验重构验收（`.verify/frontend/booking-v2-e2e.mjs`，Edge 无头，截图在 `.verify/frontend/shots/v2/`；初始数据 3 景点 / 9 票种 / 112 库存）：
  - 金顶：票种 5 个（基础门票、上午票、下午票、索道票、优惠票），默认选中金顶基础门票（GLOBAL 日库存池余 12,000 张）；切金顶上午票后 2 个时段卡 `08:00-12:00 / 12:00-17:00`，均 `可预约`、总容量 7,000/5,000、剩余 7,000/5,000
  - 紫霄：本景点票种（紫霄基础门票、紫霄优惠票）+ 全场通用票（金顶基础门票、金顶优惠票）共 4 个；紫霄基础门票 2 个时段（其中下午场预置 `status=0` 显示灰色「已关闭」且禁用，上午场 `可预约`）；紫霄优惠票上午场预置售罄（`sold=capacity`）显示红色「已售罄」且禁用，下午场可选
  - 南岩：本景点票种（南岩基础门票、南岩优惠票）+ 全场通用票共 4 个，2 个时段卡均正常展示容量/剩余
  - 摘要联动：添加/删除游客后 游客人数 1↔2、数量 1↔2 张、合计 ¥27.00↔¥54.00 自动重算；库存状态 tag 实时显示 `余量充足 · 余 7,000 张`；预约须知 未勾选→已勾选联动
  - 校验：未勾选须知按钮禁用 + 提示；勾选后空表单提示「还有 4 项…」；点击提交出现 4 条行内错误；输入短姓名/错误手机号/17 位身份证时分别提示「联系人姓名需为 2-30 个字符」「手机号格式不正确，应为 11 位大陆手机号」「游客姓名需为 2-30 个字符」「身份证号格式不正确（18 位，末位可为 X）」；改正后提示与错误自动消失
  - 下单/支付/核销：订单 A 下单成功（金顶上午票，待支付页展示订单号与核销码）→ 模拟支付出票；`/wds/verify` 匿名核销成功（张三 / 金顶上午票 / 金顶 · 08:00-12:00）
  - 重复预约：同一证件号再次购买同日同票种，被后端拒绝并展示「第1位游客 张三（证件号 420********1234）在 2026-12-28 已预约【金顶上午票】，同一景点同一日期同一证件不可重复购买同票种」（摘要区红色错误条 + toast，仍停留在步骤 2）；同单内重复证件号、15 位旧身份证、1 字姓名均被直接拒绝
  - 订单 B（换李四证件号）下单支付成功；后台订单页展开票明细（李四 / `420********1234` / 金顶上午票 / 2026-12-28 / 08:00-12:00 / 等宽核销码）→ 退票二次确认后行变「已退票」；数据库复核 `orders=2 items=2 verified=1 refunded=1 verify_rec=1`，金顶上午票当日 `sold=1, locked=0`（订单 B 已回补）；另单独验证 GLOBAL 金顶基础门票下单会解析并锁定日库存池（`slot_id` 非空、`locked=1`）
  - 窄屏 390×844：步骤 0/2 均 `stacked=true`、`overflowX=0`、页面仅 1 个「提交预约」按钮且左侧 0 个，左侧仅「上一步」
  - 后台票种页展示 9 个新票种（所属景点列正常显示紫霄/南岩/金顶）；`vue-tsc --noEmit -p tsconfig.wds.json` 中 `src/views/wds/` 错误 0；`pnpm build` 成功；后端 `mvn -DskipTests clean package -pl jeecg-module-system/jeecg-system-start -am` 成功
  - 验收数据已清理，业务库回到干净初始态：3 景点 / 9 票种 / 112 库存（0 订单 / 0 票明细 / 0 核销，`sold=locked=0`，所有批次 `status=1`）

## 8.1 v3 套餐票重构与方案 A 单列预约流程（当前版本）

- 票种数据（`sql/wds_schema.sql` + `sql/wds_seed_data.sql`）：
  - `wds_ticket_type` 新增 `category_name / ticket_desc / advance_days / include_jinding`，保留 6 张表与外键关系。
  - 旧南岩/紫霄/金顶孤立基础票与 130 元 GLOBAL 冲突票全部删除；初始化武当山主景区（`WDS`）+ 五龙景区入口数据。
  - 13 个套餐票种：成人票(提前订) `成人票A票(全山票)` ¥235 / 含金顶 / 提前1天；成人票(含金顶) 全山票A ¥240、B票(不含紫霄) ¥229、入境游客/港澳台成人票 ¥240；成人票(不含金顶) `成人票大门票` ¥126 GLOBAL；老人学生(含金顶) ¥145 / (不含金顶) ¥63 GLOBAL；优待人群(含金顶) ¥25 / (不含金顶) ¥0 GLOBAL；索道票 上行/下行 ¥80、往返 ¥150（SLOT）；二次进山登记票 ¥20（GLOBAL）。
  - 库存：9 个 SLOT 套餐 × 未来 7 天 × 2 批次（含金顶 7000/5000，索道 4000/4000）= 126 条；4 个 GLOBAL 套餐 × 7 天 × 全天池 = 28 条，合计 154 条。
- 后端：
  - `WdsTicketType` 实体 / Query / Mapper 增加新字段与筛选；`selectEnabledTypes` 返回全部可售套餐并按 `category_name` 固定顺序排序，去掉 `GLOBAL 跨景点混排` 逻辑。
  - `WdsOrderServiceImpl.placeOrder`：校验 `advance_days`（提前票只能选明天及以后）；`include_jinding='1'` 或 `SLOT` 必须传 `slot_id` 并走条件 UPDATE 原子扣减；不含金顶 GLOBAL 不要求时段、按日库存池原子锁定（无池则 slot_id 落 NULL）；同票种/含金顶套餐同证件同日重复预约均拒绝并回滚。
  - `WdsOrderItemMapper.countActiveJindingPurchase` 校验同一证件同一天不可预订多份含金顶套餐。
- 前端（`jeecgboot-vue3/src/views/wds/`）：
  - 新增 `/wds/home`（公告条 + 国风横幅 + 入口卡片：武当山景区门票/五龙景区预约/淡季优惠票/周边好景特价门票 + 快捷入口门票预约/核销/后台/订单）与 `/wds/tickets`（顶部标题 + 红色入园提示 + 活动横幅；左侧分类、右侧套餐卡片，缩略图占位/CSS 图标，立即预订带入 `typeId`）。
  - `/wds/booking` 重写为方案 A：去掉右侧常驻摘要与双栏，单列居中（最大 640px，移动端全宽）；5 步流程 确认套餐 → 游玩日期（提前票禁用今天）→ 入园时段（含金顶/索道显示上午/下午库存卡，售罄置灰、关闭置灰；不含金顶显示当日通用无需选时段）→ 联系人与游客实名（行内标红、重复证件校验）→ 预约须知勾选；底部吸底结算栏实时显示套餐/日期时段/人数/合计与唯一主按钮；提交前弹出「确认订单」弹层（脱敏证件、单价、数量、合计、须知状态），弹层内唯一「确认提交 · 立即下单」调用原 `placeOrder`，失败展示后端文案，成功进入待支付/已支付页展示订单号与核销码。
  - 后台票种管理新增 分类 / 套餐说明 / 提前预订天数 / 含金顶/分时 字段；后台 6 个菜单保持不变。
- 验收：``.verify/frontend/booking-v3-e2e.mjs``（截图 `.verify/frontend/shots/v3/`）全流程通过：13 套餐无旧票种跨景点混票、提前票日期限制、时段库存/关闭/售罄、游客金额联动 ¥235↔¥470、重复证件与重复预约拦截、须知未勾选禁用、确认弹层脱敏、下单→支付→核销→后台展开票明细→退票回补、GLOBAL 无需时段下单、提前天数与含金顶互斥接口校验、桌面 1440 与移动 390 无横向溢出；验收后数据已清理为 2 景点 / 13 票种 / 154 库存 / 0 订单。

## 8.2 v4 票务预订页重构 + 云雾山背景 + 小仙鹤桌宠（当前版本）

- 数据库与种子数据：
  - `sql/wds_schema.sql`：`wds_ticket_type` 新增 `fee_desc varchar(500) COMMENT '费用说明详情'`；脚本头部与尾部注释提供旧库增量 `ALTER TABLE wds_ticket_type ADD COLUMN fee_desc varchar(500) NULL COMMENT '费用说明详情';`（重建脚本直接 CREATE 含该列，无需重复执行 ALTER）。
  - `sql/wds_seed_data.sql` 重写：2 景点（武当山 WDS + 五龙景区展示）/ 10 分类 19 个套餐 / 217 条库存（12 个 SLOT × 7 天 × 上午 7000、下午 5000，索道 4000/4000 → 168 条；7 个 GLOBAL × 7 天全天池 → 49 条）。
  - 19 个套餐：提前订 A票 ¥235（advance_days=1）；含金顶 A票 ¥240、B票 ¥229、入境游客票 ¥240；不含金顶 C票(含紫霄) ¥217、D票 ¥202（GLOBAL）；老人学生含金顶 60-69 岁 ¥158 / 70 岁以上 ¥76 / 学生 ¥138；老人学生不含金顶 ¥139 / 70 岁以上 ¥76；优待人群含金顶 ¥101 / 不含 ¥76；西北优惠含金顶 ¥198 / 不含 ¥168；索道上/下 ¥80、往返 ¥150（SLOT）；二次进山登记票 ¥20（GLOBAL）。每个套餐均有 `ticket_desc` 摘要与 `fee_desc` 完整费用说明（含/不含金顶、紫霄、景区观光巴士、可游景点范围）。
  - 旧南岩/紫霄/金顶孤立票、130 元 GLOBAL 冲突票、成人票大门票等旧数据已全部清除。
- 后端（`jeecg-boot/.../modules/wds/`）：
  - `WdsTicketType` 实体增加 `feeDesc`（@Size max 500）；`WdsTicketTypeMapper.xml` resultMap/列增加 `fee_desc`，分类排序 `FIELD` 加入「西北优惠」；`WdsTicketTypeServiceImpl` 保存/更新/规范化 `feeDesc`。
  - 新增 `WdsTicketTypeGroupVO` 与 `GET /wds/wdsTicketType/grouped?scenicId=`（按 `category_name` 分组返回 `categoryName / count / types`，含 `feeDesc / ticketDesc / advanceDays / includeJinding / stockMode / price / needRealname`）；`application-dev.yml` 的 `jeecg.shiro.excludeUrls` 追加 `/wds/wdsTicketType/grouped` 放行匿名访问。
  - 下单 `placeOrder`（advance_days 校验、含金顶/SLOT 必须 slot_id 且条件 UPDATE 原子扣减、不含金顶 GLOBAL 日库存池、同票种/含金顶同证件同日重复预约校验、支付 locked→sold、核销写记录、退票回补）保持原逻辑未改。
- 前端（`jeecgboot-vue3/src/views/wds/`）：
  - `/wds/booking` 统一为游客票务入口：无 `typeId` 展示票务预订页（`WdsTicketCatalog.vue`），带 `typeId` 进入方案 A 单列预约填写流程；`/wds/tickets` 改为保留 query 重定向到 `/wds/booking`，首页与 `FrontHeader` 链接同步指向 `/wds/booking`。
  - `WdsTicketCatalog.vue`：顶部标题「武当山门票预订」+ 红色入园提示全文；活动横幅；左侧 10 个分类垂直导航（移动端横向滚动）；右侧套餐卡片（内联 SVG 山门/金顶缩略图、套餐名、`ticket_desc` 摘要、证件标签/需实名/含金顶·分时预约或不含金顶·当日通用/提前天数、景区观光巴士与景点范围 chips、红色 ¥xxx.00 起、立即预订、费用说明）；「费用说明」弹窗展示 `fee_desc` 分点 + 游览范围与使用说明。
  - `WdsMountainBackdrop.vue`：纯内联 SVG + CSS 动态背景（sky 渐变、淡金晨光、4 层模糊流云横向漂移、3 层青绿/黛蓝远山剪影、3 条山间雾带、飞鸟剪影、微光粒子），`position: fixed; pointer-events: none`，transform 动画，移动端隐藏部分层、`prefers-reduced-motion` 关闭动画。
  - `WdsCranePet.vue`：内联 SVG Q 版小仙鹤（白羽、红顶、黑翅尖/颈纹、细腿、祥云底座、飘带、金色描边），浮动/扇翅/点头/眨眼/祥云/飘带动画；悬停或点击随机切换 5 条气泡文案，可收起为「小仙鹤」药丸按钮并展开；固定右下角，`z-index: 900`，预约流程中上移避开吸底结算栏，移动端缩小至 94px。
  - `booking/index.vue`：票务预订/预约流程双模式；面板/步骤条/吸底栏/返回按钮改为半透明磨砂玻璃（`backdrop-filter: blur(10px)`）；步骤 1 增加「费用包含」预览与「费用说明」弹窗；确认弹层、结算栏、校验逻辑、桌宠与背景挂载保留。
  - 后台 `ticketType` 接口类型/表单新增 `feeDesc` 编辑（Modal 费用说明 textarea，data 分类补「西北优惠」）。
- 验收（`.verify/frontend/booking-v4-e2e.mjs`，截图 `shots/v4/`，全部通过 exit 0，无控制台错误）：
  - 10 分类、19 套餐名称/价格/标签齐全，无旧票种；红色提示全文一致；A 票卡片含「景区观光巴士 / 身份证原件或二维码 / 需实名 / 含金顶·分时预约」；入境票「二维码或护照等」；C 票「不含金顶·当日通用」；费用说明弹窗展示完整 `fee_desc`。
  - 背景 4 云 + 3 雾带 + 3 远山 + 飞鸟，`pointer-events: none`，卡片 `backdrop-filter: blur(10px)`；桌宠存在、浮动/扇翅/眨眼动画生效、点击切换气泡、可收起/展开、流程页 bottom=116px 避开结算栏。
  - 预约流程单列 640px、无右侧摘要、唯一吸底 CTA；含金顶显示上午 7,000 / 下午 5,000，预置关闭的下场置灰不可选；不含金顶 C 票不显示时段、日池 20,000；实名校验、金额 ¥240↔¥480 联动、重复证件拦截、须知未勾选禁用、确认弹层脱敏与唯一提交。
  - 全链路：下单（订单号 + 核销码，上午场 locked 1）→ 支付（locked→sold）→ 核销工作台核销成功 → 后台票种 19 个且含西北优惠 → 订单展开票明细（脱敏证件、全天通用、核销码）→ GLOBAL 退票日池回补 0|0 → SLOT 退票时段 sold 回补 2→1；接口校验提前票当日被拒、含金顶同证件同日互斥被拒。
  - 移动端 390×844：目录无横向溢出、分类可横向滚动、桌宠 94px、流程吸底栏在视口内、桌宠不遮挡结算栏、无右侧摘要。
  - `vue-tsc --noEmit -p tsconfig.wds.json` wds 错误 0；`pnpm build` 成功；后端 `mvn -DskipTests clean package` 成功并重启 8080；验收后数据清理回 2 景点 / 19 票种 / 217 库存 / 0 订单 / sold=locked=0 / status 全 1。

## 9. 备注

- 后端日志中 AI 模块（airag）定时任务会出现 `Cannot read Redis info`（Redis 5.0 的 INFO 输出与 Spring Data Redis 7 解析不兼容），属官方 AI 模块后台任务，不影响票务与后台功能，可忽略。
- `jeecg-boot/config/` 为后端首次启动时自动生成的代码模板目录，属正常行为。
- `wds-local/backend`、`wds-local/frontend` 是之前的独立演示壳（已停止），保留仅为对照；其 MySQL 数据目录与 Redis 被完整工程复用。
