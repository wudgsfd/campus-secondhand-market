package com.school.secondhand.common.constant;

/**
 * 系统通用常量与状态字典（前后端统一，禁止自创状态值）
 */
public final class CommonConstant {

    private CommonConstant() {
    }

    /** 角色 */
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    /** 用户状态：1 正常 / 0 封禁 */
    public static final int USER_STATUS_NORMAL = 1;
    public static final int USER_STATUS_BANNED = 0;

    /** 商品状态：0 待审核 / 1 在售 / 2 已售出 / 3 已下架 / 4 审核驳回 */
    public static final int PRODUCT_PENDING = 0;
    public static final int PRODUCT_ON_SALE = 1;
    public static final int PRODUCT_SOLD = 2;
    public static final int PRODUCT_OFF_SHELF = 3;
    public static final int PRODUCT_REJECTED = 4;

    /** 订单状态：0 待付款 / 1 待确认收货 / 2 已完成 / 3 已取消 / 4 已关闭 */
    public static final int ORDER_UNPAID = 0;
    public static final int ORDER_UNCONFIRMED = 1;
    public static final int ORDER_FINISHED = 2;
    public static final int ORDER_CANCELED = 3;
    public static final int ORDER_CLOSED = 4;

    /** 举报状态：0 待处理 / 1 已处理 / 2 已驳回 */
    public static final int REPORT_PENDING = 0;
    public static final int REPORT_HANDLED = 1;
    public static final int REPORT_REJECTED = 2;

    /** 分类/公告状态：1 启用/发布 / 0 停用/下架 */
    public static final int STATUS_ENABLED = 1;
    public static final int STATUS_DISABLED = 0;
}
