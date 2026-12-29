# 武当山景区游客预约与票务管理系统

基于 **JeecgBoot v3.9.6（Spring Boot 4 + Vue 3 + Vite）** 二次开发的景区在线票务系统，面向游客端提供景点浏览、分时段预约购票、订单支付/退票与核销记录查询，面向管理端提供景点、票种套餐、时段库存、订单与核销记录的一体化管理。

- 后端：`jeecg-boot/`（JDK 17、Maven、MyBatis-Plus、Spring Security、Druid、Quartz、Redis）
- 前端：`jeecgboot-vue3/`（Vue 3、Vite 5、TypeScript、ant-design-vue 4、pnpm）
- 业务模块：`wds`（6 张业务表：景点、票种、时段库存、订单、订单明细、核销记录）
- 数据库脚本：`sql/`（建表、初始化数据、菜单权限）

## 功能概览

**游客端（独立前台布局，不显示后台侧边栏）**

| 页面 | 路径 | 说明 |
|---|---|---|
| 票务首页 | `/wds/home` | 景区介绍、票种推荐、快捷入口 |
| 门票预订 | `/wds/booking` | 选择景区 → 票种套餐 → 游玩日期与时段 → 填写实名人信息 → 下单支付；支持查询订单、退票与核销码查看 |
| 核销工作台 | `/wds/verify` | 输入/扫描核销码完成入园核销、查看核销记录；提供「返回预约前台」「进入后台管理」入口 |

**管理端（JeecgBoot Layout，登录 + 菜单权限校验）**

| 页面 | 路径 | 说明 |
|---|---|---|
| 景点管理 | `/wds/scenic` | 景点信息、开放时间、每日承载量 |
| 票种管理 | `/wds/ticketType` | 票种分类、价格、提前预订天数、是否含金顶、退改说明等 |
| 时段库存 | `/wds/ticketSlot` | 分时段库存批次、锁库存/扣减、余量控制 |
| 订单管理 | `/wds/order` | 订单查询、支付、取消、退票 |
| 核销记录 | `/wds/verifyRecord` | 核销流水查询与统计 |

**核心业务设计**

- 库存防超卖：剩余库存通过原子条件 `UPDATE ... WHERE remaining >= ?` 扣减，下单失败自动释放
- 订单主从表：`wds_order` + `wds_order_item`，一单可含多个票种
- 实名制购票：下单记录出行人姓名与证件号，核销码一票一码
- 幂等与并发：下单/核销接口带唯一键与状态条件更新，重复提交不会产生重复扣减
- 权限与鉴权：游客端接口按白名单放行，后台接口走 JeecgBoot 原生 Token + 菜单权限

## 仓库结构

```
.
├── jeecg-boot/                  # 后端（JeecgBoot 底座 + wds 业务模块）
│   ├── db/jeecgboot-mysql-5.7.sql   # JeecgBoot 基础库
│   └── jeecg-module-system/jeecg-system-biz/src/main/java/org/jeecg/modules/wds/
├── jeecgboot-vue3/              # 前端（Vue3 + Vite）
│   └── src/views/wds/           # 游客端与管理端页面
│       ├── home/ booking/ verify/ scenic/ ticketType/ ticketSlot/ order/ verifyRecord/
│       └── shared/              # 公共头部、请求封装、前后台互跳等
├── sql/                         # 业务 SQL
│   ├── wds_schema.sql           # 6 张业务表建表
│   ├── wds_seed_data.sql        # 初始化数据（2 景点 / 19 票种 / 217 时段库存）
│   └── wds_menu.sql             # 菜单与授权（授权 admin）
├── start-full-*.bat             # 本地一键启动脚本（Windows）
├── README.md                    # 本文件
└── README-完整工程.md           # 本地完整工程说明（更细的本地环境说明）
```

## 快速开始（本地开发）

环境要求：JDK 17、Maven 3.6+、MySQL 8、Redis、Node.js 20+、pnpm 10+。

```bash
# 1. 导入数据库（库名 jeecg-boot）
mysql -uroot -p -e "CREATE DATABASE \`jeecg-boot\` DEFAULT CHARACTER SET utf8mb4"
mysql -uroot -p --default-character-set=utf8mb4 < jeecg-boot/db/jeecgboot-mysql-5.7.sql
mysql -uroot -p --default-character-set=utf8mb4 jeecg-boot < sql/wds_schema.sql
mysql -uroot -p --default-character-set=utf8mb4 jeecg-boot < sql/wds_seed_data.sql
mysql -uroot -p --default-character-set=utf8mb4 jeecg-boot < sql/wds_menu.sql

# 2. 后端：修改 application-dev.yml 的数据库地址/密码与 Redis 地址后启动
cd jeecg-boot
mvn -DskipTests clean package -pl jeecg-module-system/jeecg-system-start -am
java -jar jeecg-module-system/jeecg-system-start/target/jeecg-system-start-3.9.6.jar

# 3. 前端
cd jeecgboot-vue3
pnpm install
pnpm dev        # 默认 http://localhost:3100
pnpm build      # 生产构建，产物在 dist/
```

- 后端地址：`http://localhost:8080/jeecg-boot`，接口文档：`http://localhost:8080/jeecg-boot/doc.html`
- 前端地址：`http://localhost:3100`，默认账号 `admin / 123456`（登录页带图形验证码）
- 生产环境变量见 `jeecgboot-vue3/.env.production`：`VITE_USE_MOCK=false`，接口前缀 `VITE_GLOB_API_URL=/jeecg-boot`，与 Nginx 反向代理保持一致。

## 生产部署要点（单机 Nginx）

面向 2 核 2G 云服务器的最小部署方案：

1. 安装 JDK 17、Maven、MySQL 8、Redis、Nginx、Node.js 20 + pnpm
2. 数据库导入顺序：`jeecgboot-mysql-5.7.sql` → `sql/wds_schema.sql` → `sql/wds_seed_data.sql` → `sql/wds_menu.sql`（Linux 下注意 MySQL 表名大小写，Quartz 表需大写）
3. 后端：`mvn -DskipTests clean package -pl jeecg-module-system/jeecg-system-start -am`，以 `-Xms256m -Xmx512m --spring.profiles.active=dev --server.address=127.0.0.1` 常驻运行
4. 前端：`pnpm build` 后将 `dist/` 放到 Nginx 站点目录（如 `/var/www/wds`），配置 history 路由回退 `try_files $uri $uri/ /index.html`
5. Nginx 将 `/jeecg-boot/` 反向代理到 `http://127.0.0.1:8080`，80 端口对外，8080 / 3306 / 6379 仅监听本机
6. 内存建议：MySQL `innodb_buffer_pool_size=128M`、Redis `maxmemory 128mb`、开启 Swap

线上示例地址（`http://8.140.61.149`）：

- 游客预约：`/wds/booking`　核销工作台：`/wds/verify`　后台登录：`/login`

## 说明

- 本项目基于 JeecgBoot v3.9.6 官方底座开发，`jeecg-boot/`、`jeecgboot-vue3/` 内保留了官方模块；武当山票务业务代码集中在 `org.jeecg.modules.wds` 与 `src/views/wds/`。
- 仓库不含数据库真实密码、服务器密码等敏感信息，部署时请通过环境变量或本地配置自行设置。
