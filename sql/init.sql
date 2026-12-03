-- =====================================================================
-- 校园二手交易平台 数据库初始化脚本（MySQL 8.0）
-- 包含：建库、建表、演示账号、分类、商品、订单、评价、留言、私信、举报、公告
-- 字符集 utf8mb4；引擎 InnoDB
-- 用法：mysql -uroot -p < init.sql   （或在客户端执行本脚本）
-- =====================================================================

CREATE DATABASE IF NOT EXISTS secondhand_trade
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;
USE secondhand_trade;

-- 若重复执行，先清空旧表（本项目表间未建物理外键，顺序可自由调整）
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS product_message;
DROP TABLE IF EXISTS private_message;
DROP TABLE IF EXISTS trade_order;
DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS report;
DROP TABLE IF EXISTS notice;

-- ---------------------------------------------------------------------
-- 1. 用户表
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username        VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password        VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密存储',
    nickname        VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    avatar          VARCHAR(255) DEFAULT NULL COMMENT '头像 URL',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email           VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    gender          TINYINT      DEFAULT 0 COMMENT '0 未知 / 1 男 / 2 女',
    student_no      VARCHAR(30)  DEFAULT NULL COMMENT '学号',
    college         VARCHAR(50)  DEFAULT NULL COMMENT '学院/专业',
    intro           VARCHAR(255) DEFAULT NULL COMMENT '个人简介',
    role            VARCHAR(20)  DEFAULT 'USER' COMMENT 'USER / ADMIN',
    status          TINYINT      DEFAULT 1 COMMENT '1 正常 / 0 封禁',
    last_login_time DATETIME     DEFAULT NULL COMMENT '最近登录时间',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ---------------------------------------------------------------------
-- 2. 商品分类表
-- ---------------------------------------------------------------------
CREATE TABLE category (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL COMMENT '分类名',
    icon        VARCHAR(255) DEFAULT NULL COMMENT '分类图标 URL',
    sort        INT         DEFAULT 0 COMMENT '排序号，越小越靠前',
    status      TINYINT     DEFAULT 1 COMMENT '1 启用 / 0 停用',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品分类表';

-- ---------------------------------------------------------------------
-- 3. 商品表
-- ---------------------------------------------------------------------
CREATE TABLE product (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    seller_id      BIGINT        NOT NULL COMMENT '卖家用户ID',
    category_id    BIGINT        NOT NULL COMMENT '分类ID',
    title          VARCHAR(100)  NOT NULL COMMENT '商品标题',
    description    TEXT          COMMENT '商品描述',
    images         VARCHAR(1000) COMMENT '图片 URL，英文逗号分隔，最多6张',
    price          DECIMAL(10,2) NOT NULL COMMENT '现价',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `condition`    TINYINT       NOT NULL COMMENT '1 全新 / 2 九成新 / 3 八成新 / 4 明显使用痕迹',
    location       VARCHAR(100)  DEFAULT NULL COMMENT '交易地点',
    status         TINYINT       DEFAULT 0 COMMENT '0 待审核 / 1 在售 / 2 已售出 / 3 已下架 / 4 审核驳回',
    view_count     INT           DEFAULT 0 COMMENT '浏览量',
    favorite_count INT           DEFAULT 0 COMMENT '收藏数（冗余）',
    create_time    DATETIME      DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_seller (seller_id),
    KEY idx_category (category_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time),
    KEY idx_title (title)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品表';

-- ---------------------------------------------------------------------
-- 4. 收藏表
-- ---------------------------------------------------------------------
CREATE TABLE favorite (
    id         BIGINT   NOT NULL AUTO_INCREMENT,
    user_id    BIGINT   NOT NULL COMMENT '收藏人',
    product_id BIGINT   NOT NULL COMMENT '收藏商品',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '收藏表';

-- ---------------------------------------------------------------------
-- 5. 商品留言表
-- ---------------------------------------------------------------------
CREATE TABLE product_message (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    product_id BIGINT       NOT NULL COMMENT '所属商品',
    user_id    BIGINT       NOT NULL COMMENT '留言人',
    content    VARCHAR(500) NOT NULL COMMENT '留言内容',
    status     TINYINT      DEFAULT 1 COMMENT '1 正常 / 0 已删除',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_product (product_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品留言表';

-- ---------------------------------------------------------------------
-- 6. 私信表
-- ---------------------------------------------------------------------
CREATE TABLE private_message (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    from_id    BIGINT       NOT NULL COMMENT '发送人',
    to_id      BIGINT       NOT NULL COMMENT '接收人',
    content    VARCHAR(500) NOT NULL COMMENT '私信内容',
    is_read    TINYINT      DEFAULT 0 COMMENT '0 未读 / 1 已读',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_from_to (from_id, to_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '私信表';

-- ---------------------------------------------------------------------
-- 7. 交易订单表
-- ---------------------------------------------------------------------
CREATE TABLE trade_order (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    order_no      VARCHAR(32)   NOT NULL COMMENT '订单号',
    buyer_id      BIGINT        NOT NULL COMMENT '买家',
    seller_id     BIGINT        NOT NULL COMMENT '卖家',
    product_id    BIGINT        NOT NULL COMMENT '商品',
    price         DECIMAL(10,2) NOT NULL COMMENT '成交价格快照',
    status        TINYINT       DEFAULT 0 COMMENT '0 待付款 / 1 待确认收货 / 2 已完成 / 3 已取消 / 4 已关闭',
    contact_name  VARCHAR(20)   DEFAULT NULL COMMENT '联系人',
    contact_phone VARCHAR(20)   DEFAULT NULL COMMENT '联系电话',
    remark        VARCHAR(255)  DEFAULT NULL COMMENT '买家备注',
    pay_time      DATETIME      DEFAULT NULL COMMENT '付款时间',
    finish_time   DATETIME      DEFAULT NULL COMMENT '确认收货时间',
    cancel_time   DATETIME      DEFAULT NULL COMMENT '取消时间',
    create_time   DATETIME      DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_buyer (buyer_id),
    KEY idx_seller (seller_id),
    KEY idx_product (product_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '交易订单表';

-- ---------------------------------------------------------------------
-- 8. 评价表
-- ---------------------------------------------------------------------
CREATE TABLE review (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    order_id    BIGINT       NOT NULL COMMENT '关联订单',
    reviewer_id BIGINT       NOT NULL COMMENT '评价人',
    reviewee_id BIGINT       NOT NULL COMMENT '被评价人',
    score       TINYINT      NOT NULL COMMENT '1~5 星',
    content     VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_reviewer (order_id, reviewer_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '评价表';

-- ---------------------------------------------------------------------
-- 9. 举报表
-- ---------------------------------------------------------------------
CREATE TABLE report (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    reporter_id BIGINT       NOT NULL COMMENT '举报人',
    product_id  BIGINT       NOT NULL COMMENT '被举报商品',
    reason      VARCHAR(100) NOT NULL COMMENT '举报理由',
    description VARCHAR(500) DEFAULT NULL COMMENT '补充说明',
    status      TINYINT      DEFAULT 0 COMMENT '0 待处理 / 1 已处理 / 2 已驳回',
    handle_note VARCHAR(255) DEFAULT NULL COMMENT '处理备注',
    admin_id    BIGINT       DEFAULT NULL COMMENT '处理管理员',
    handle_time DATETIME     DEFAULT NULL COMMENT '处理时间',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '举报表';

-- ---------------------------------------------------------------------
-- 10. 公告表
-- ---------------------------------------------------------------------
CREATE TABLE notice (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL COMMENT '公告标题',
    content     TEXT        NOT NULL COMMENT '公告正文',
    status      TINYINT     DEFAULT 1 COMMENT '1 发布 / 0 下架',
    publisher_id BIGINT     DEFAULT NULL COMMENT '发布管理员',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '公告表';

-- =====================================================================
-- 初始化测试数据
-- =====================================================================

-- ---------------------------------------------------------------------
-- 用户（密码均为 BCrypt 加密；演示账号见 README）
--   admin / admin123 ； user01~user10 / 123456
-- ---------------------------------------------------------------------
INSERT INTO sys_user (id, username, password, nickname, avatar, phone, email, gender, student_no, college, intro, role, status, last_login_time) VALUES
(1,  'admin',   '$2a$10$Ugso5/v5mFVAkaGyBVNoWugabYyp/vBD3YLamM292o7IvZVFQ5ywm', '平台管理员', 'https://picsum.photos/seed/avatar1/200/200', '13800000001', 'admin@school.edu.cn', 1, 'A0001', '信息中心', '负责平台日常运营与审核。', 'ADMIN', 1, '2026-12-03 09:00:00'),
(2,  'user01',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '小书虫',     'https://picsum.photos/seed/avatar2/200/200', '13800000002', 'user01@school.edu.cn', 2, '20230102', '计算机学院', '大三在读，喜欢淘二手教材。', 'USER', 1, '2026-12-03 10:12:00'),
(3,  'user02',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '数码控阿泽', 'https://picsum.photos/seed/avatar3/200/200', '13800000003', 'user02@school.edu.cn', 1, '20220315', '电子工程学院', '出一些自用数码配件，成色新。', 'USER', 1, '2026-12-02 18:30:00'),
(4,  'user03',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '省钱小能手', 'https://picsum.photos/seed/avatar4/200/200', '13800000004', 'user03@school.edu.cn', 2, '20230520', '经济管理学院', '闲置生活用品随缘出，可小刀。', 'USER', 1, '2026-12-03 08:45:00'),
(5,  'user04',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '运动少年',   'https://picsum.photos/seed/avatar5/200/200', '13800000005', 'user04@school.edu.cn', 1, '20220708', '体育学院', '出球拍、球鞋等运动装备。', 'USER', 1, '2026-12-01 14:20:00'),
(6,  'user05',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '音乐生小棠', 'https://picsum.photos/seed/avatar6/200/200', '13800000006', 'user05@school.edu.cn', 2, '20230911', '音乐学院', '出吉他与乐理书籍。', 'USER', 1, '2026-11-30 20:05:00'),
(7,  'user06',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '穿搭博主',   'https://picsum.photos/seed/avatar7/200/200', '13800000007', 'user06@school.edu.cn', 2, '20221130', '艺术设计学院', '闲置衣物包包，尺码见图。', 'USER', 1, '2026-12-02 11:00:00'),
(8,  'user07',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '杂货铺老板', 'https://picsum.photos/seed/avatar8/200/200', '13800000008', 'user07@school.edu.cn', 1, '20230425', '机械工程学院', '各类杂物清仓，价格实惠。', 'USER', 0, '2026-11-28 09:00:00'),
(9,  'user08',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '考研上岸人', 'https://picsum.photos/seed/avatar9/200/200', '13800000009', 'user08@school.edu.cn', 1, '20210617', '外国语学院', '出考研资料，笔记齐全。', 'USER', 1, '2026-12-03 07:50:00'),
(10, 'user09',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '护肤达人',   'https://picsum.photos/seed/avatar10/200/200', '13800000010', 'user09@school.edu.cn', 2, '20230802', '医学院', '出闲置护肤品，保质期内。', 'USER', 1, '2026-12-02 22:10:00'),
(11, 'user10',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '绿植爱好者', 'https://picsum.photos/seed/avatar11/200/200', '13800000011', 'user10@school.edu.cn', 2, '20220919', '园林学院', '出宿舍绿植与花架。', 'USER', 1, '2026-11-29 16:40:00'),
(12, 'user11',  '$2a$10$QG075KEA424HViY7QMfCaOiH5VwgqK10ozZ1uFepev7pmkUWqHHam', '安静的买家', 'https://picsum.photos/seed/avatar12/200/200', '13800000012', 'user11@school.edu.cn', 1, '20231201', '数学与统计学院', '只逛不买，偶尔收藏。', 'USER', 1, '2026-12-01 19:30:00');

-- ---------------------------------------------------------------------
-- 分类（8 个）
-- ---------------------------------------------------------------------
INSERT INTO category (id, name, icon, sort, status) VALUES
(1, '数码电子', 'https://picsum.photos/seed/cat1/96/96', 1, 1),
(2, '图书教材', 'https://picsum.photos/seed/cat2/96/96', 2, 1),
(3, '生活用品', 'https://picsum.photos/seed/cat3/96/96', 3, 1),
(4, '服饰鞋包', 'https://picsum.photos/seed/cat4/96/96', 4, 1),
(5, '运动户外', 'https://picsum.photos/seed/cat5/96/96', 5, 1),
(6, '乐器文娱', 'https://picsum.photos/seed/cat6/96/96', 6, 1),
(7, '美妆护肤', 'https://picsum.photos/seed/cat7/96/96', 7, 1),
(8, '其他杂物', 'https://picsum.photos/seed/cat8/96/96', 8, 1);

-- ---------------------------------------------------------------------
-- 商品（32 件，覆盖：0 待审核 / 1 在售 / 2 已售出 / 3 已下架 / 4 审核驳回）
-- ---------------------------------------------------------------------
INSERT INTO product (id, seller_id, category_id, title, description, images, price, original_price, `condition`, location, status, view_count, favorite_count, create_time) VALUES
-- 数码电子
(1,  3, 1, '漫步者无线蓝牙耳机 半入耳', '自用半年，音质正常，续航不错，配件齐全，诚心出。', 'https://picsum.photos/seed/p1/600/600,https://picsum.photos/seed/p1b/600/600', 89.00, 199.00, 2, '东苑宿舍区', 1, 128, 12, '2026-11-20 10:00:00'),
(2,  3, 1, '机械键盘 87键 青轴 白光', '青轴手感清脆，无坏键，键帽干净，适合宿舍码字。', 'https://picsum.photos/seed/p2/600/600', 159.00, 299.00, 2, '东苑宿舍区', 1, 96, 8, '2026-11-22 14:30:00'),
(3,  4, 1, '24寸 IPS 显示器 1080P', '毕业带走不方便，显示器无坏点无划痕，送电源线。', 'https://picsum.photos/seed/p3/600/600,https://picsum.photos/seed/p3b/600/600', 380.00, 699.00, 3, '西苑宿舍区', 2, 210, 20, '2026-11-15 09:10:00'),
(4,  5, 1, '平板电脑 64G  WiFi版', '上网课记笔记用，贴膜带壳，功能完好，无磕碰。', 'https://picsum.photos/seed/p4/600/600', 799.00, 1299.00, 2, '南区食堂旁', 1, 74, 6, '2026-11-25 16:00:00'),
(5,  6, 1, '智能手表 心率监测', '新款待审核，包装未拆，支持运动模式。', 'https://picsum.photos/seed/p5/600/600', 269.00, 459.00, 1, '北区快递站', 0, 12, 1, '2026-12-03 09:20:00'),
(6,  7, 1, '20000mAh 充电宝 大容量', '已下架，容量衰减，仅作备用，介意勿拍。', 'https://picsum.photos/seed/p6/600/600', 35.00, 89.00, 4, '东区超市门口', 3, 45, 2, '2026-11-10 11:00:00'),
(7,  8, 1, '数据线打包出售（审核驳回）', '商品信息不完整，待补充后重新提交。', 'https://picsum.photos/seed/p7/600/600', 9.90, 19.90, 4, '东区超市门口', 4, 8, 0, '2026-11-28 13:40:00'),
-- 图书教材
(8,  3, 2, '数据结构（C语言版）附习题解答', '教材九成新，笔记不多，考研期末复习适用。', 'https://picsum.photos/seed/p8/600/600', 18.00, 42.00, 2, '计算机学院楼', 1, 156, 15, '2026-11-18 15:20:00'),
(9,  4, 2, '考研英语历年真题解析 2026版', '真题已做部分，答案解析完整，适合备考。', 'https://picsum.photos/seed/p9/600/600,https://picsum.photos/seed/p9b/600/600', 25.00, 58.00, 3, '图书馆自习室', 1, 88, 7, '2026-11-21 10:40:00'),
(10, 5, 2, '高等数学辅导讲义 上下册', '已售出，封面有折角，内页干净。', 'https://picsum.photos/seed/p10/600/600', 22.00, 55.00, 3, '南区教学楼', 2, 132, 11, '2026-11-12 08:30:00'),
(11, 6, 2, 'JavaScript 高级程序设计', '编程经典厚书，内容完好，适合前端入门进阶。', 'https://picsum.photos/seed/p11/600/600', 68.00, 129.00, 2, '计算机学院楼', 1, 67, 5, '2026-11-26 19:00:00'),
(12, 7, 2, '四六级词汇乱序版', '单词书，少量划线，便携版。', 'https://picsum.photos/seed/p12/600/600', 12.00, 32.00, 3, '外语学院楼', 1, 54, 3, '2026-11-19 12:10:00'),
-- 生活用品
(13, 3, 3, '宿舍护眼台灯 三档调光', 'LED 台灯，可折叠，插电使用，光线柔和。', 'https://picsum.photos/seed/p13/600/600', 29.00, 69.00, 2, '东苑宿舍区', 1, 91, 9, '2026-11-23 17:00:00'),
(14, 4, 3, '加厚收纳箱 大号 两个装', '整理箱无破损，搬家出，尺寸 50*35*30。', 'https://picsum.photos/seed/p14/600/600', 39.00, 79.00, 2, '西苑宿舍区', 1, 63, 4, '2026-11-24 09:50:00'),
(15, 5, 3, '316不锈钢保温杯 500ml', '已售出，杯身轻微使用痕迹，保温效果好。', 'https://picsum.photos/seed/p15/600/600', 25.00, 59.00, 3, '南区食堂', 2, 118, 10, '2026-11-14 13:20:00'),
(16, 6, 3, '落地晾衣架 可折叠', '阳台晾衣架，结实稳固，拆装方便。', 'https://picsum.photos/seed/p16/600/600', 45.00, 99.00, 2, '北区宿舍区', 1, 38, 2, '2026-11-27 15:00:00'),
(17, 8, 3, '桌面小风扇 USB供电', '已下架，风力一般，夏天备用。', 'https://picsum.photos/seed/p17/600/600', 15.00, 35.00, 4, '东区超市门口', 3, 29, 1, '2026-11-08 10:30:00'),
-- 服饰鞋包
(18, 3, 4, '双肩电脑包 15.6寸 黑色', '背包防水隔层多，无破损，通勤上学都能用。', 'https://picsum.photos/seed/p18/600/600', 59.00, 139.00, 2, '东苑宿舍区', 1, 82, 7, '2026-11-21 18:40:00'),
(19, 4, 4, '运动跑鞋 42码 白色', '穿过几次，鞋底磨损小，鞋面干净。', 'https://picsum.photos/seed/p19/600/600,https://picsum.photos/seed/p19b/600/600', 129.00, 269.00, 3, '南区田径场', 1, 70, 5, '2026-11-25 11:10:00'),
(20, 5, 4, '秋冬休闲外套 M码', '待审核，版型宽松，保暖防风。', 'https://picsum.photos/seed/p20/600/600', 88.00, 199.00, 2, '北区宿舍区', 0, 9, 0, '2026-12-03 10:05:00'),
(21, 7, 4, '宽松卫衣 男女同款 L', '棉质卫衣，印花完好，换季清衣柜。', 'https://picsum.photos/seed/p21/600/600', 39.00, 99.00, 3, '艺术学院楼', 1, 47, 3, '2026-11-20 16:20:00'),
-- 运动户外
(22, 3, 5, '碳素羽毛球拍 单拍', '轻量拍，拉线 24 磅，拍套齐全。', 'https://picsum.photos/seed/p22/600/600', 75.00, 168.00, 2, '南区羽毛球馆', 1, 99, 9, '2026-11-17 14:00:00'),
(23, 4, 5, '加厚瑜伽垫 防滑 紫色', '已售出，卷边正常，无异味。', 'https://picsum.photos/seed/p23/600/600', 32.00, 75.00, 3, '西苑宿舍区', 2, 86, 6, '2026-11-13 09:40:00'),
(24, 6, 5, '7号篮球 室外耐磨', '正规比赛用球，手感好，打气筒另算。', 'https://picsum.photos/seed/p24/600/600', 55.00, 120.00, 2, '北区篮球场', 1, 58, 4, '2026-11-26 17:30:00'),
-- 乐器文娱
(25, 3, 6, '民谣吉他 41寸 原木色', '自用吉他，音色饱满，附琴包与拨片，初学友好。', 'https://picsum.photos/seed/p25/600/600,https://picsum.photos/seed/p25b/600/600', 320.00, 699.00, 2, '音乐学院楼', 1, 143, 16, '2026-11-16 19:20:00'),
(26, 5, 6, '桌游狼人杀卡牌套装', '卡牌齐全，聚会娱乐，盒面略有磨损。', 'https://picsum.photos/seed/p26/600/600', 28.00, 60.00, 3, '南区活动室', 1, 33, 2, '2026-11-22 20:10:00'),
-- 美妆护肤
(27, 4, 7, '保湿护肤品套装 水乳精华', '正装拆封试用一次，适合干皮，保质期内。', 'https://picsum.photos/seed/p27/600/600', 118.00, 259.00, 2, '医学院楼', 1, 61, 5, '2026-11-24 13:50:00'),
(28, 6, 7, '哑光口红 豆沙色', '已下架，仅试色，外壳完好。', 'https://picsum.photos/seed/p28/600/600', 22.00, 89.00, 3, '北区宿舍区', 3, 21, 1, '2026-11-09 15:30:00'),
-- 其他杂物
(29, 3, 8, '简易木质书架 桌面收纳', '组装式书架，承重好，拆装方便，送螺丝刀。', 'https://picsum.photos/seed/p29/600/600', 42.00, 95.00, 2, '东苑宿舍区', 1, 39, 3, '2026-11-23 10:10:00'),
(30, 7, 8, '桌面收纳盒 杂物整理', '已售出，分格收纳，外观整洁。', 'https://picsum.photos/seed/p30/600/600', 16.00, 38.00, 3, '东区超市门口', 2, 44, 2, '2026-11-11 12:50:00'),
(31, 11, 8, '宿舍绿萝盆栽 带盆', '好养易活，净化空气，自提优先。', 'https://picsum.photos/seed/p31/600/600', 12.00, 25.00, 1, '南区绿植角', 1, 27, 2, '2026-11-27 09:00:00'),
(32, 8, 8, '闲置杂物打包（审核驳回）', '描述与实物不符，待重新编辑提交。', 'https://picsum.photos/seed/p32/600/600', 5.00, 10.00, 4, '东区超市门口', 4, 6, 0, '2026-11-29 18:00:00');

-- ---------------------------------------------------------------------
-- 收藏
-- ---------------------------------------------------------------------
INSERT INTO favorite (user_id, product_id, create_time) VALUES
(2, 1, '2026-11-21 09:00:00'),
(2, 8, '2026-11-22 10:00:00'),
(2, 25, '2026-11-23 11:00:00'),
(12, 3, '2026-11-20 15:00:00'),
(12, 18, '2026-11-25 16:00:00'),
(9, 9, '2026-11-26 08:30:00');

-- ---------------------------------------------------------------------
-- 商品留言（18 条）
-- ---------------------------------------------------------------------
INSERT INTO product_message (product_id, user_id, content, status, create_time) VALUES
(1,  2, '还在吗？最低多少出？', 1, '2026-11-21 09:20:00'),
(1,  3, '在的，诚心要可以小刀。', 1, '2026-11-21 09:35:00'),
(2,  12, '轴体声音大不大？宿舍用吵吗？', 1, '2026-11-22 14:00:00'),
(3,  2, '接口是 HDMI 还是 DP？', 1, '2026-11-16 10:00:00'),
(4,  9, '能插手机卡吗？', 1, '2026-11-25 17:00:00'),
(8,  2, '有课后答案吗？', 1, '2026-11-18 16:00:00'),
(8,  3, '有的，附录答案齐全。', 1, '2026-11-18 16:20:00'),
(9,  12, '解析是手写还是印刷？', 1, '2026-11-21 11:00:00'),
(11, 9, '书太厚了，有没有薄一点的入门书？', 1, '2026-11-26 20:00:00'),
(13, 2, '灯夹子还是底座的？', 1, '2026-11-23 18:00:00'),
(14, 12, '两个箱子一起 35 出吗？', 1, '2026-11-24 10:30:00'),
(18, 2, '能装下 15.6 寸游戏本吗？', 1, '2026-11-21 19:00:00'),
(19, 5, '鞋码正吗？我平时 42。', 1, '2026-11-25 12:00:00'),
(22, 12, '拉的多少磅？', 1, '2026-11-17 15:00:00'),
(25, 6, '吉他弦锈了吗？需要换弦吗？', 1, '2026-11-16 20:00:00'),
(25, 3, '弦状态还行，建议入手后换新弦手感更佳。', 1, '2026-11-16 20:30:00'),
(27, 10, '敏感肌能用吗？', 1, '2026-11-24 14:30:00'),
(29, 12, '书架有多高？', 1, '2026-11-23 11:00:00');

-- ---------------------------------------------------------------------
-- 私信
-- ---------------------------------------------------------------------
INSERT INTO private_message (from_id, to_id, content, is_read, create_time) VALUES
(2, 3, '你好，耳机还在吗？想面交。', 1, '2026-11-21 09:40:00'),
(3, 2, '在的，今天下午东苑宿舍区可以。', 1, '2026-11-21 09:50:00'),
(2, 3, '好的，那我下午过去找你。', 1, '2026-11-21 10:05:00'),
(2, 4, '显示器支持壁挂吗？', 0, '2026-11-16 10:20:00'),
(4, 2, '支持的，背面有壁挂孔位。', 0, '2026-11-16 10:40:00'),
(5, 3, '吉他可以试弹一下吗？', 1, '2026-11-17 09:00:00'),
(3, 5, '可以的，约个时间到音乐学院楼。', 1, '2026-11-17 09:30:00');

-- ---------------------------------------------------------------------
-- 订单（10 笔，覆盖：0 待付款 / 1 待确认收货 / 2 已完成 / 3 已取消）
-- ---------------------------------------------------------------------
INSERT INTO trade_order (id, order_no, buyer_id, seller_id, product_id, price, status, contact_name, contact_phone, remark, pay_time, finish_time, cancel_time, create_time) VALUES
(1, 'SH20261121001', 2, 3, 1,  89.00, 0, '小书虫', '13800000002', '面交，下午到东苑取。', NULL, NULL, NULL, '2026-11-21 10:10:00'),
(2, 'SH20261116002', 2, 4, 3,  380.00, 1, '小书虫', '13800000002', '麻烦送一下电源线。', '2026-11-16 11:00:00', NULL, NULL, '2026-11-16 10:30:00'),
(3, 'SH20261112003', 2, 5, 10, 22.00, 2, '小书虫', '13800000002', '', '2026-11-12 14:00:00', '2026-11-13 09:00:00', NULL, '2026-11-12 13:30:00'),
(4, 'SH20261114004', 2, 5, 15, 25.00, 2, '小书虫', '13800000002', '杯子要全新未拆的最好。', '2026-11-14 15:00:00', '2026-11-15 10:00:00', NULL, '2026-11-14 14:30:00'),
(5, 'SH20261113005', 2, 4, 23, 32.00, 3, '小书虫', '13800000002', '尺码不合适，取消订单。', NULL, NULL, '2026-11-13 16:00:00', '2026-11-13 15:00:00'),
(6, 'SH20261118006', 5, 3, 8,  18.00, 2, '运动少年', '13800000005', '教材课后答案麻烦带上。', '2026-11-18 17:00:00', '2026-11-19 09:30:00', NULL, '2026-11-18 16:40:00'),
(7, 'SH20261125007', 6, 4, 19, 129.00, 1, '音乐生小棠', '13800000006', '试穿后再确认。', '2026-11-25 13:00:00', NULL, NULL, '2026-11-25 12:30:00'),
(8, 'SH20261124008', 2, 4, 14, 39.00, 0, '小书虫', '13800000002', '两个收纳箱一起。', NULL, NULL, NULL, '2026-11-24 11:00:00'),
(9, 'SH20261126009', 7, 5, 11, 68.00, 2, '穿搭博主', '13800000007', '包个泡沫纸寄过来。', '2026-11-26 21:00:00', '2026-11-27 15:00:00', NULL, '2026-11-26 20:30:00'),
(10,'SH20261117010', 2, 3, 25, 320.00, 3, '小书虫', '13800000002', '预算不够，暂时不要了。', NULL, NULL, '2026-11-17 20:00:00', '2026-11-17 19:30:00');

-- ---------------------------------------------------------------------
-- 评价（10 条，关联已完成订单，1~5 星混合）
-- ---------------------------------------------------------------------
INSERT INTO review (order_id, reviewer_id, reviewee_id, score, content, create_time) VALUES
(3,  2, 5, 5, '书很新，交易很快，好评！', '2026-11-13 09:20:00'),
(3,  5, 2, 5, '买家爽快，面交顺利。', '2026-11-13 09:40:00'),
(4,  2, 5, 4, '杯子没问题，就是稍微有点压痕。', '2026-11-15 10:20:00'),
(6,  5, 3, 5, '教材答案齐全，卖家态度好。', '2026-11-19 10:00:00'),
(6,  3, 5, 5, '诚信买家，推荐。', '2026-11-19 10:30:00'),
(9,  7, 5, 4, '包装仔细，书完好，物流稍慢。', '2026-11-27 15:30:00'),
(9,  5, 7, 5, '沟通顺畅，谢谢惠顾。', '2026-11-27 16:00:00'),
(4,  5, 2, 4, '第二次交易，整体不错。', '2026-11-15 11:00:00'),
(2,  2, 4, 5, '显示器成色和描述一致，正在用。', '2026-11-17 09:00:00'),
(7,  6, 4, 4, '鞋子尺码合适，等确认收货。', '2026-11-26 09:00:00');

-- ---------------------------------------------------------------------
-- 举报（4 条：0 待处理 / 1 已处理 / 2 已驳回）
-- ---------------------------------------------------------------------
INSERT INTO report (id, reporter_id, product_id, reason, description, status, handle_note, admin_id, handle_time, create_time) VALUES
(1,  2, 6,  '虚假信息', '商品描述与实物差距较大，图片模糊。', 0, NULL, NULL, NULL, '2026-11-29 10:00:00'),
(2,  12, 8, '虚假信息', '怀疑盗版教材，页码对不上。', 1, '核实为正版，已恢复展示。', 1, '2026-11-30 09:00:00', '2026-11-28 14:00:00'),
(3,  9, 28, '违禁品', '疑似违规商品，提交平台核查。', 2, '经核查未发现违规，驳回举报。', 1, '2026-11-30 15:00:00', '2026-11-29 11:30:00'),
(4,  10, 27, '诈骗', '要求脱离平台转账，警惕诈骗。', 0, NULL, NULL, NULL, '2026-12-01 08:40:00');

-- ---------------------------------------------------------------------
-- 公告（5 条）
-- ---------------------------------------------------------------------
INSERT INTO notice (id, title, content, status, publisher_id, create_time) VALUES
(1, '平台上线公告', '欢迎使用校园二手交易平台！在这里可以发布闲置、淘到好物，交易请尽量选择校内面交，注意人身与财产安全。', 1, 1, '2026-11-10 09:00:00'),
(2, '交易安全提示', '请勿脱离平台进行私下转账，警惕高价代购、刷单返利等诈骗行为；如遇纠纷请及时联系管理员处理。', 1, 1, '2026-11-15 10:00:00'),
(3, '商品发布规范', '发布商品请填写真实标题、描述与实物图片，禁止发布违禁品、盗版教材及违规商品，违规内容将被下架并处理账号。', 1, 1, '2026-11-20 11:00:00'),
(4, '期末闲置专场活动', '期末毕业季来临，平台开设教材、数码、生活用品专场，欢迎积极发布与选购。', 1, 1, '2026-11-25 14:00:00'),
(5, '系统维护通知', '平台将于本周日凌晨进行例行维护，期间可能短暂无法访问，敬请谅解。', 0, 1, '2026-11-28 16:00:00');
