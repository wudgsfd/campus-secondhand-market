package com.school.secondhand.service;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.OrderCreateDTO;

import java.util.Map;

/**
 * 订单模块
 */
public interface OrderService {

    /** 创建订单 */
    Map<String, Object> create(OrderCreateDTO dto);

    /** 我买入的订单 */
    PageResult<Map<String, Object>> myBuy(Integer status, Long pageNum, Long pageSize);

    /** 我卖出的订单 */
    PageResult<Map<String, Object>> mySell(Integer status, Long pageNum, Long pageSize);

    /** 订单详情 */
    Map<String, Object> detail(Long id);

    /** 模拟付款：待付款 -> 待确认收货 */
    void pay(Long id);

    /** 确认收货：待确认收货 -> 已完成，商品置已售出 */
    void confirm(Long id);

    /** 取消订单：-> 已取消，商品恢复在售（若未被占用） */
    void cancel(Long id);
}
