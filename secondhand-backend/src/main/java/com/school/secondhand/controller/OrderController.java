package com.school.secondhand.controller;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.common.result.Result;
import com.school.secondhand.dto.OrderCreateDTO;
import com.school.secondhand.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单模块控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Result<Map<String, Object>> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok(orderService.create(dto));
    }

    @GetMapping("/my/buy")
    public Result<PageResult<Map<String, Object>>> myBuy(@RequestParam(required = false) Integer status,
                                                         @RequestParam(defaultValue = "1") Long pageNum,
                                                         @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(orderService.myBuy(status, pageNum, pageSize));
    }

    @GetMapping("/my/sell")
    public Result<PageResult<Map<String, Object>>> mySell(@RequestParam(required = false) Integer status,
                                                          @RequestParam(defaultValue = "1") Long pageNum,
                                                          @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(orderService.mySell(status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(id));
    }

    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.pay(id);
        return Result.ok();
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return Result.ok();
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return Result.ok();
    }
}
