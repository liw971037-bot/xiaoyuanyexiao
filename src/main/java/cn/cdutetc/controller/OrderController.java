package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.OrderCreateDTO;
import cn.cdutetc.service.OrderService;
import cn.cdutetc.vo.OrderDetailVO;
import cn.cdutetc.vo.OrderListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单控制器
 */
@Api(tags = "订单接口")
@RestController
@RequestMapping("/api/order")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @ApiOperation("创建订单")
    @PostMapping("/create")
    public Result<Long> createOrder(@RequestAttribute("userId") Long userId,
                                    @RequestBody OrderCreateDTO orderDTO) {
        Long orderId = orderService.createOrder(userId, orderDTO);
        return Result.ok(orderId);
    }
    
    @ApiOperation("获取订单列表")
    @GetMapping("/list")
    public Result<List<OrderListVO>> getOrderList(@RequestAttribute("userId") Long userId,
                                                   @RequestParam(required = false) Integer status) {
        List<OrderListVO> list = orderService.getOrderList(userId, status);
        return Result.ok(list);
    }
    
    @ApiOperation("获取订单详情")
    @GetMapping("/{orderId}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable Long orderId) {
        OrderDetailVO order = orderService.getOrderDetail(orderId);
        return Result.ok(order);
    }
    
    @ApiOperation("取消订单")
    @PutMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return Result.ok();
    }
    
    @ApiOperation("获取订单统计")
    @GetMapping("/stats")
    public Result<OrderService.OrderStatsVO> getOrderStats(@RequestAttribute("userId") Long userId) {
        OrderService.OrderStatsVO stats = orderService.getOrderStats(userId);
        return Result.ok(stats);
    }
    
    // ========== 骑手订单接口 ==========
    
    @ApiOperation("获取待抢订单列表")
    @GetMapping("/rider/grab-list")
    public Result<List<OrderDetailVO>> getGrabOrderList() {
        List<OrderDetailVO> list = orderService.getGrabOrderList();
        return Result.ok(list);
    }
    
    @ApiOperation("获取待配送订单列表")
    @GetMapping("/rider/delivery-list")
    public Result<List<OrderDetailVO>> getDeliveryOrderList(@RequestAttribute("userId") Long riderId) {
        List<OrderDetailVO> list = orderService.getRiderDeliveryOrderList(riderId);
        return Result.ok(list);
    }
    
    @ApiOperation("获取已完成订单列表")
    @GetMapping("/rider/completed-list")
    public Result<List<OrderDetailVO>> getCompletedOrderList(@RequestAttribute("userId") Long riderId) {
        List<OrderDetailVO> list = orderService.getRiderCompletedOrderList(riderId);
        return Result.ok(list);
    }
    
    @ApiOperation("抢单")
    @PostMapping("/rider/grab/{orderId}")
    public Result<Void> grabOrder(@RequestAttribute("userId") Long riderId,
                                   @PathVariable Long orderId) {
        orderService.grabOrder(riderId, orderId);
        return Result.ok();
    }
    
    @ApiOperation("获取订单详情")
    @GetMapping("/detail/{orderId}")
    public Result<OrderDetailVO> getOrderDetailForRider(@PathVariable Long orderId) {
        OrderDetailVO order = orderService.getOrderDetail(orderId);
        return Result.ok(order);
    }
    
    @ApiOperation("标记已取餐")
    @PutMapping("/rider/picked-up/{orderId}")
    public Result<Void> markPickedUp(@PathVariable Long orderId) {
        orderService.markPickedUp(orderId);
        return Result.ok();
    }
    
    @ApiOperation("确认送达")
    @PutMapping("/rider/delivered/{orderId}")
    public Result<Void> markDelivered(@PathVariable Long orderId) {
        orderService.markDelivered(orderId);
        return Result.ok();
    }
}

