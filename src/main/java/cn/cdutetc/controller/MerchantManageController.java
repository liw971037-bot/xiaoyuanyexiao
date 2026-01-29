package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.MerchantLoginDTO;
import cn.cdutetc.service.MerchantManageService;
import cn.cdutetc.vo.MerchantLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 商家管理端控制器
 */
@Api(tags = "商家管理端接口")
@RestController
@RequestMapping("/api/merchant/manage")
public class MerchantManageController {
    
    @Autowired
    private MerchantManageService merchantManageService;
    
    @ApiOperation("商家登录")
    @PostMapping("/login")
    public Result<MerchantLoginVO> login(@RequestBody MerchantLoginDTO dto) {
        MerchantLoginVO vo = merchantManageService.login(dto);
        return Result.ok(vo);
    }
    
    @ApiOperation("获取首页统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = merchantManageService.getStats();
        return Result.ok(stats);
    }
    
    @ApiOperation("获取待处理订单")
    @GetMapping("/order/pending")
    public Result<?> getPendingOrders() {
        return Result.ok(merchantManageService.getPendingOrders());
    }
    
    @ApiOperation("接单")
    @PostMapping("/order/{orderId}/accept")
    public Result<?> acceptOrder(@PathVariable Long orderId) {
        merchantManageService.acceptOrder(orderId);
        return Result.ok();
    }
    
    @ApiOperation("拒单")
    @PostMapping("/order/{orderId}/reject")
    public Result<?> rejectOrder(@PathVariable Long orderId, @RequestBody(required = false) Map<String, String> params) {
        String reason = params != null ? params.get("reason") : null;
        merchantManageService.rejectOrder(orderId, reason);
        return Result.ok();
    }
    
    @ApiOperation("标记出餐")
    @PostMapping("/order/{orderId}/ready")
    public Result<?> markOrderReady(@PathVariable Long orderId) {
        merchantManageService.markOrderReady(orderId);
        return Result.ok();
    }
    
    @ApiOperation("获取分类列表")
    @GetMapping("/category/list")
    public Result<?> getCategoryList() {
        return Result.ok(merchantManageService.getCategoryList());
    }
    
    @ApiOperation("添加分类")
    @PostMapping("/category/add")
    public Result<?> addCategory(@RequestBody Map<String, Object> params) {
        merchantManageService.addCategory(params);
        return Result.ok();
    }
    
    @ApiOperation("更新分类")
    @PostMapping("/category/update")
    public Result<?> updateCategory(@RequestBody Map<String, Object> params) {
        merchantManageService.updateCategory(params);
        return Result.ok();
    }
    
    @ApiOperation("删除分类")
    @PostMapping("/category/delete")
    public Result<?> deleteCategory(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        merchantManageService.deleteCategory(id);
        return Result.ok();
    }
    
    @ApiOperation("更新分类状态")
    @PostMapping("/category/status")
    public Result<?> updateCategoryStatus(@RequestBody Map<String, Object> params) {
        merchantManageService.updateCategoryStatus(params);
        return Result.ok();
    }
    
    @ApiOperation("获取商品列表")
    @GetMapping("/goods/list")
    public Result<?> getGoodsList(@RequestParam(required = false) String name,
                                   @RequestParam(required = false) Long categoryId,
                                   @RequestParam(required = false) Integer status,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(merchantManageService.getGoodsList(name, categoryId, status, page, size));
    }
    
    @ApiOperation("添加商品")
    @PostMapping("/goods/add")
    public Result<?> addGoods(@RequestBody Map<String, Object> params) {
        merchantManageService.addGoods(params);
        return Result.ok();
    }
    
    @ApiOperation("更新商品")
    @PostMapping("/goods/update")
    public Result<?> updateGoods(@RequestBody Map<String, Object> params) {
        merchantManageService.updateGoods(params);
        return Result.ok();
    }
    
    @ApiOperation("删除商品")
    @PostMapping("/goods/delete")
    public Result<?> deleteGoods(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        merchantManageService.deleteGoods(id);
        return Result.ok();
    }
    
    @ApiOperation("更新商品状态")
    @PostMapping("/goods/status")
    public Result<?> updateGoodsStatus(@RequestBody Map<String, Object> params) {
        merchantManageService.updateGoodsStatus(params);
        return Result.ok();
    }
    
    @ApiOperation("获取订单列表")
    @GetMapping("/order/list")
    public Result<?> getOrderList(@RequestParam(required = false) Integer status,
                                   @RequestParam(required = false) String orderNo,
                                   @RequestParam(required = false) String userName,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(merchantManageService.getOrderList(status, orderNo, userName, startDate, endDate, page, size));
    }
    
    @ApiOperation("获取订单详情")
    @GetMapping("/order/{orderId}")
    public Result<?> getOrderDetail(@PathVariable Long orderId) {
        return Result.ok(merchantManageService.getOrderDetail(orderId));
    }
    
    @ApiOperation("获取店铺信息")
    @GetMapping("/shop/info")
    public Result<?> getShopInfo() {
        return Result.ok(merchantManageService.getShopInfo());
    }
    
    @ApiOperation("更新店铺信息")
    @PostMapping("/shop/update")
    public Result<?> updateShopInfo(@RequestBody Map<String, Object> params) {
        merchantManageService.updateShopInfo(params);
        return Result.ok();
    }
    
    @ApiOperation("获取统计概览")
    @GetMapping("/statistics/overview")
    public Result<?> getStatisticsOverview(@RequestParam(required = false) String dateType,
                                            @RequestParam(required = false) String startDate,
                                            @RequestParam(required = false) String endDate) {
        return Result.ok(merchantManageService.getStatisticsOverview(dateType, startDate, endDate));
    }
    
    @ApiOperation("获取营收趋势")
    @GetMapping("/statistics/revenue")
    public Result<?> getRevenueTrend(@RequestParam(required = false) String dateType,
                                      @RequestParam(required = false) String startDate,
                                      @RequestParam(required = false) String endDate) {
        return Result.ok(merchantManageService.getRevenueTrend(dateType, startDate, endDate));
    }
    
    @ApiOperation("获取热销商品")
    @GetMapping("/statistics/goods")
    public Result<?> getHotGoods(@RequestParam(required = false) String dateType,
                                  @RequestParam(required = false) String startDate,
                                  @RequestParam(required = false) String endDate) {
        return Result.ok(merchantManageService.getHotGoods(dateType, startDate, endDate));
    }
}

