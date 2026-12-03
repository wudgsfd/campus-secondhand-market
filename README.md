# 校园二手交易平台（Spring Boot 3 + Vue 3 全栈毕设成品）

面向高校学生的二手物品交易平台：学生可发布闲置、浏览/搜索/收藏商品、站内留言与私信沟通、下单交易并互评；管理员负责用户、商品审核、举报与公告分类管理，并在后台查看平台数据统计。

本项目为**可直接运行的完整成品**，包含后端工程、前端工程、数据库脚本与测试数据、演示账号、接口与设计文档。

---

## 一、技术栈

### 后端
| 组件 | 版本 | 说明 |
|---|---|---|
| Java | 21 | 编译与运行环境 |
| Spring Boot | 3.3.5 | Web / Validation |
| MyBatis-Plus | 3.5.7（`mybatis-plus-spring-boot3-starter`） | ORM 与分页插件 |
| MySQL Connector/J | 8.x | 数据库驱动 |
| JJWT | 0.11.5 | 无状态 JWT 鉴权（不引入 Spring Security 过滤器链） |
| spring-security-crypto | 仅用 BCrypt 密码编码器 | 密码加密 |
| Maven | 3.9 | 构建工具 |

> 本期**不使用 Redis、消息队列、搜索引擎、真实支付/短信/OSS**；鉴权为无状态 JWT，图片存服务器本地 `uploads/` 目录（预留 OSS 扩展点）。

### 前端
| 组件 | 版本 | 说明 |
|---|---|---|
| Vue | 3.4 | 组合式 API（`<script setup>`） |
| Vite | 5.4 | 开发服务器与构建 |
| Vue Router | 4.4 | 前台 `/` 与后台 `/admin` 路由 + 守卫 |
| Pinia | 2.2 | 用户登录态存储 |
| Axios | 1.7 | 请求封装与拦截器 |
| Element Plus | 2.8 | UI 组件库 |
| ECharts | 5.5 | 后台仪表盘折线图 / 饼图 |

---

## 二、环境要求（本机实测）

| 软件 | 推荐版本 | 备注 |
|---|---|---|
| JDK | OpenJDK 21 | 需配置 `JAVA_HOME` |
| Maven | 3.9.x | 需配置 `MAVEN_HOME` / PATH |
| Node.js | 18+（本机 v22.23.2） | 配套 npm 10.x |
| MySQL | 8.0.x（本机 8.0.28） | 端口 3306 |
| 浏览器 | Chrome / Edge 最新版 | 建议 |

> 不需要安装 Redis；后端仅依赖 MySQL。

---

## 三、目录结构

```
demo3/
├── README.md                       # 本文档
├── sql/
│   └── init.sql                     # 建库建表 + 演示数据（可重复执行）
├── docs/
│   ├── 数据库设计说明.md
│   └── 接口文档.md
├── secondhand-backend/              # Spring Boot 后端工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/school/secondhand/
│       │   ├── SecondhandApplication.java
│       │   ├── common/             # 统一响应、异常、常量、JWT、BCrypt 工具
│       │   ├── config/              # 跨域、MP 分页、静态资源、拦截器
│       │   ├── controller/          # 接口层
│       │   ├── service/impl/         # 业务层（接口 + 实现）
│       │   ├── mapper/             # 数据访问层
│       │   ├── entity/  dto/  vo/
│       └── resources/application.yml
└── secondhand-frontend/            # Vue 3 前端工程
    ├── package.json  vite.config.js  index.html
    └── src/
        ├── main.js  App.vue
        ├── router/   store/   api/   utils/
        ├── components/  layouts/
        └── views/front/（C 端）  views/admin/（管理端）
```

---

## 四、快速启动（从零跑通）

### 1. 初始化数据库

确保 MySQL 已启动（3306 端口），在命令行执行脚本（会自动创建库 `secondhand_trade`、10 张表并写入演示数据）：

```powershell
# 方式一：命令行（密码交互输入）
& "C:\Users\admin\.tools\mysql-8.0\bin\mysql.exe" -uroot -p < D:\demo3\sql\init.sql

# 方式二：在 Navicat / VS Code MySQL 客户端中打开 init.sql 直接执行
```

> 脚本内含 `DROP TABLE IF EXISTS`，重复执行会清空旧表并重建，可随时重置为演示基线数据。

### 2. 修改数据库连接（如密码不同）

打开 `secondhand-backend/src/main/resources/application.yml`，按本机情况修改：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/secondhand_trade?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false&rewriteBatchedStatements=true
    username: root
    password: root        # ← 改成你本机 MySQL 的 root 密码
```

### 3. 启动后端（端口 8080，接口前缀 `/api`）

```powershell
cd D:\demo3\secondhand-backend
mvn spring-boot:run
```

启动成功日志：`Started SecondhandApplication`，Tomcat 监听 `8080`，context-path 为 `/api`。

> 也可在 IDE 的 Spring Boot 面板中运行启动类 `SecondhandApplication`。

### 4. 启动前端（开发端口 5173）

```powershell
cd D:\demo3\secondhand-frontend
npm install        # 首次运行先装依赖
npm run dev
```

浏览器访问 Vite 提示的地址（默认 `http://localhost:5173/`；若 5173 被占用会自动顺延到 5174 等）。

> 开发环境已在 `vite.config.js` 配置代理：`/api`、`/uploads` → `http://localhost:8080`，前端无需跨域处理。

---

## 五、演示账号

| 角色 | 账号 | 密码 | 入口 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 前台登录页右下角「管理员入口」，或直接访问 `/admin/login` |
| 普通用户（买家示例） | `user01` | `123456` | 前台 `/login` |
| 普通用户（卖家示例） | `user02` | `123456` | 前台 `/login` |
| 普通用户（卖家示例） | `user03` | `123456` | 前台 `/login` |

> 其余演示账号 `user04` ~ `user09` 密码均为 `123456`。

---

## 六、功能清单

### 前台 C 端（游客 / 登录用户）
- **首页**：公告列表、分类入口、最新商品卡片网格（封面、标题、价格、成色、地点、卖家头像昵称）。
- **分类 / 搜索**：按分类浏览；关键字、价格区间、成色筛选与排序。
- **商品详情**：图片轮播、价格/原价、成色、地点、描述、卖家信息卡、收藏 toggle、公开留言区、「立即购买」「私信 TA」「举报」。
- **发布 / 编辑**：分类、标题、现价/原价、成色、地点、描述、最多 6 张图片；提交后进入待审核。
- **个人中心**：
  - 资料编辑（昵称、头像、手机、邮箱、性别、学号、学院、简介）；
  - 我的发布（全部 / 待审核 / 在售 / 已售出 / 已下架 / 审核驳回），可下架、删除；
  - 我买入的 / 我卖出的订单（按状态筛选），操作：模拟付款、确认收货、取消、去评价、私信卖家；
  - 我的收藏（取消收藏、进入详情）；
  - 消息中心：商品留言、私信会话（未读角标）与一对一聊天窗口；
  - 设置：修改密码、退出登录。

### 后台管理端（`/admin`，仅 ADMIN）
- **仪表盘**：用户总数、近 7 天新增、商品总数、在售数、订单总数、成交额；近 7 天订单趋势折线图、分类商品占比环形饼图。
- **用户管理**：关键字 / 状态筛选、分页、封禁 / 解封。
- **商品审核**：待审核列表，通过 / 驳回；在售商品可强制下架。
- **举报管理**：举报列表、理由与说明、处理结论（已处理 / 已驳回）、处理备注，已处理可联动下架商品。
- **公告管理**：发布 / 编辑 / 删除、发布与下架。
- **分类管理**：新增 / 编辑 / 删除、排序、启用 / 停用。

### 核心业务规则
- **商品审核流**：发布 → `0 待审核` → 通过 `1 在售` / 驳回 `4 审核驳回`；驳回后可修改重新提交；已售出商品不可编辑、下架。
- **交易状态机**：下单 `0 待付款` → 模拟付款 `1 待确认收货` → 确认收货 `2 已完成`；任意待付款 / 待收货可取消 `3 已取消`。确认收货后商品置 `2 已售出`；取消后若未被其他订单占用，商品恢复 `1 在售`。
- **下单唯一性**：一件商品同一时刻只允许一笔未完成订单，重复下单被拦截。
- **评价**：仅已完成订单可评价；买卖双方均可评价对方；同一订单同一人仅可评价一次。
- **收藏**：toggle 维护商品收藏数；留言公开可见，私信为双方一对一。

### 状态字典（前后端统一，请勿自创）
- 商品：`0 待审核` `1 在售` `2 已售出` `3 已下架` `4 审核驳回`
- 订单：`0 待付款` `1 待确认收货` `2 已完成` `3 已取消` `4 已关闭`
- 成色：`1 全新` `2 九成新` `3 八成新` `4 明显使用痕迹`
- 用户：`1 正常` `0 封禁`
- 举报：`0 待处理` `1 已处理` `2 已驳回`

---

## 七、测试数据基线（`init.sql` 导入后）

| 数据 | 数量 | 说明 |
|---|---|---|
| 用户 | 12 | 含 1 名管理员 + 11 名学生，含头像、昵称、学院、简介 |
| 分类 | 8 | 数码电子、图书教材、生活用品、服饰鞋包、运动户外、乐器文娱、美妆护肤、其他杂物 |
| 商品 | 32 | 覆盖待审核 / 在售 / 已售出 / 已下架 / 驳回等状态 |
| 收藏 | 6 | — |
| 商品留言 | 18 | — |
| 私信 | 7 | 多组会话 |
| 订单 | 10 | 覆盖待付款 / 待确认收货 / 已完成 / 已取消 |
| 评价 | 10 | 1~5 星混合 |
| 举报 | 4 | 待处理 / 已处理 / 已驳回 |
| 公告 | 5 | — |

> 演示商品与头像使用 `picsum.photos` 占位图 URL；若需本地图片，可通过商品上传接口存入 `uploads/`。

---

## 八、生产打包与部署（可选）

### 前端打包
```powershell
cd D:\demo3\secondhand-frontend
npm run build        # 产物输出到 dist/
```
将 `dist/` 交给 Nginx 托管，并把 `/api`、`/uploads` 反向代理到后端 `8080`。

### 后端打包
```powershell
cd D:\demo3\secondhand-backend
mvn clean package
# 产物 target/secondhand-backend-*.jar
java -jar target/secondhand-backend-*.jar
```

### Nginx 参考片段
```nginx
location /api/ {
  proxy_pass http://127.0.0.1:8080/api/;
}
location /uploads/ {
  proxy_pass http://127.0.0.1:8080/api/uploads/;
}
location / {
  root /path/to/secondhand-frontend/dist;
  try_files $uri $uri/ /index.html;   # Vue history 路由回退
}
```

---

## 九、常见问题（FAQ）

**Q1：后端启动报数据库连接失败 / Access denied？**
检查 MySQL 是否已启动、`application.yml` 中 `username` / `password` 是否与本机一致；脚本是否已执行 `init.sql` 建库。

**Q2：前端打开页面空白、接口 404？**
确认后端 8080 已启动；前端通过 Vite 代理访问 `/api`，不要直接用文件方式打开 HTML。若 5173 被占用，Vite 会自动换端口，以终端提示为准。

**Q3：上传图片不显示？**
图片存后端 `./uploads` 目录，访问路径为 `/api/uploads/文件名`；确保 `uploads` 目录可写、后端静态资源映射未被拦截（登录态白名单已放行 `/uploads/**`）。

**Q4：忘记管理员密码？**
可在 `sys_user` 表中重置：使用 BCrypt 工具生成 `123456` 对应的哈希写入，或重新执行 `init.sql` 恢复基线账号 `admin / admin123`。

**Q5：JWT 有效期多久？**
默认 24 小时（`application.yml` 中 `jwt.expire: 86400`，单位秒）；过期后前端拦截器收到 401 会清空登录态并跳转登录页。

**Q6：如何重置成干净演示数据？**
重新执行一次 `sql/init.sql` 即可：脚本会 DROP 旧表并重建，写入基线演示数据。

**Q7：本期为什么没有 Redis / 真实支付？**
按需求约定：鉴权采用无状态 JWT，不引入 Redis；支付为模拟「模拟付款」按钮，未接第三方支付与短信；图片本地存储，预留 OSS 扩展点。

---

## 十、验收对照

- [x] 后端 `mvn spring-boot:run` 可启动，前端 `npm install && npm run dev` 可启动，无报错。
- [x] 游客可浏览首页、分类、商品列表与详情；未登录访问需登录接口被拦截。
- [x] 注册 / 登录 / 登出 / 改资料 / 改密码闭环可用，Token 正常签发与校验。
- [x] 用户可发布商品（进审核）、编辑、下架、删除；后台可审核通过 / 驳回、强制下架。
- [x] 收藏 toggle、商品留言、私信会话与聊天可用。
- [x] 下单 → 模拟付款 → 确认收货 → 评价全流程走通；取消订单恢复商品在售；重复下单被拦截。
- [x] 举报提交、后台处理、公告与分类管理功能完整。
- [x] 后台仪表盘统计数字与图表可展示；用户封禁 / 解封生效。
- [x] 测试数据齐全，三类演示账号可直接登录演示。
- [x] 代码分层清晰、命名规范，关键业务有注释；本文档可指导从零跑通。
