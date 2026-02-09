package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.AdminLoginDTO;
import cn.cdutetc.service.AdminService;
import cn.cdutetc.vo.AdminLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员控制器
 */
@Api(tags = "管理员接口")
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @ApiOperation("管理员登录")
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@RequestBody AdminLoginDTO dto) {
        AdminLoginVO vo = adminService.login(dto);
        return Result.ok(vo);
    }
    
    @ApiOperation("获取统计概览")
    @GetMapping("/statistics/overview")
    public Result<?> getStatisticsOverview() {
        return Result.ok(adminService.getStatisticsOverview());
    }
    
    @ApiOperation("获取热门商家")
    @GetMapping("/statistics/top-merchants")
    public Result<?> getTopMerchants() {
        return Result.ok(adminService.getTopMerchants());
    }
    
    @ApiOperation("获取订单趋势")
    @GetMapping("/statistics/order-trend")
    public Result<?> getOrderTrend() {
        return Result.ok(adminService.getOrderTrend());
    }
    
    @ApiOperation("获取营收趋势")
    @GetMapping("/statistics/revenue-trend")
    public Result<?> getRevenueTrend() {
        return Result.ok(adminService.getRevenueTrend());
    }
    
    @ApiOperation("获取用户增长")
    @GetMapping("/statistics/user-growth")
    public Result<?> getUserGrowth() {
        return Result.ok(adminService.getUserGrowth());
    }
    
    @ApiOperation("获取订单状态分布")
    @GetMapping("/statistics/order-status")
    public Result<?> getOrderStatus() {
        return Result.ok(adminService.getOrderStatus());
    }
    
    @ApiOperation("获取用户列表")
    @GetMapping("/user/list")
    public Result<?> getUserList(@RequestParam(required = false) String name,
                                  @RequestParam(required = false) String phone,
                                  @RequestParam(required = false) Integer status,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(adminService.getUserList(name, phone, status, page, size));
    }
    
    @ApiOperation("获取用户详情")
    @GetMapping("/user/{userId}")
    public Result<?> getUserDetail(@PathVariable Long userId) {
        return Result.ok(adminService.getUserDetail(userId));
    }
    
    @ApiOperation("更新用户状态")
    @PostMapping("/user/status")
    public Result<?> updateUserStatus(@RequestBody Map<String, Object> params) {
        adminService.updateUserStatus(params);
        return Result.ok();
    }
    
    @ApiOperation("删除用户")
    @PostMapping("/user/delete")
    public Result<?> deleteUser(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.deleteUser(id);
        return Result.ok();
    }
    
    @ApiOperation("获取商家列表")
    @GetMapping("/merchant/list")
    public Result<?> getMerchantList(@RequestParam(required = false) String name,
                                      @RequestParam(required = false) String phone,
                                      @RequestParam(required = false) Integer status,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(adminService.getMerchantList(name, phone, status, page, size));
    }
    
    @ApiOperation("获取商家详情")
    @GetMapping("/merchant/{merchantId}")
    public Result<?> getMerchantDetail(@PathVariable Long merchantId) {
        return Result.ok(adminService.getMerchantDetail(merchantId));
    }
    
    @ApiOperation("禁用商家")
    @PostMapping("/merchant/disable")
    public Result<?> disableMerchant(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.disableMerchant(id);
        return Result.ok();
    }
    
    @ApiOperation("启用商家")
    @PostMapping("/merchant/enable")
    public Result<?> enableMerchant(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.enableMerchant(id);
        return Result.ok();
    }
    
    @ApiOperation("添加商家")
    @PostMapping("/merchant/add")
    public Result<?> addMerchant(@RequestBody Map<String, Object> params) {
        adminService.addMerchant(params);
        return Result.ok();
    }
    
    @ApiOperation("更新商家")
    @PostMapping("/merchant/update")
    public Result<?> updateMerchant(@RequestBody Map<String, Object> params) {
        adminService.updateMerchant(params);
        return Result.ok();
    }
    
    @ApiOperation("删除商家")
    @PostMapping("/merchant/delete")
    public Result<?> deleteMerchant(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.deleteMerchant(id);
        return Result.ok();
    }
    
    @ApiOperation("获取骑手列表")
    @GetMapping("/rider/list")
    public Result<?> getRiderList(@RequestParam(required = false) String name,
                                   @RequestParam(required = false) String phone,
                                   @RequestParam(required = false) Integer status,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        // 优化说明：改为查询role=2的用户
        return Result.ok(adminService.getRiderList(name, phone, status, page, size));
    }
    
    @ApiOperation("获取骑手详情")
    @GetMapping("/rider/{riderId}")
    public Result<?> getRiderDetail(@PathVariable Long riderId) {
        // 优化说明：riderId即为userId
        return Result.ok(adminService.getRiderDetail(riderId));
    }
    
    @ApiOperation("获取骑手提现记录")
    @GetMapping("/rider/{riderId}/withdraw")
    public Result<?> getRiderWithdrawList(@PathVariable Long riderId) {
        // 优化说明：riderId即为userId
        return Result.ok(adminService.getRiderWithdrawList(riderId));
    }
    
    @ApiOperation("更新骑手状态")
    @PostMapping("/rider/status")
    public Result<?> updateRiderStatus(@RequestBody Map<String, Object> params) {
        adminService.updateRiderStatus(params);
        return Result.ok();
    }
    
    @ApiOperation("审核骑手认证（通过）")
    @PostMapping("/rider/audit/approve")
    public Result<?> approveRiderCertification(@RequestBody Map<String, Object> params) {
        // 优化说明：参数改为userId
        Long userId = Long.valueOf(params.get("id").toString());
        adminService.approveRiderCertification(userId);
        return Result.ok();
    }
    
    @ApiOperation("审核骑手认证（拒绝）")
    @PostMapping("/rider/audit/reject")
    public Result<?> rejectRiderCertification(@RequestBody Map<String, Object> params) {
        // 优化说明：参数改为userId
        Long userId = Long.valueOf(params.get("id").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "审核不通过";
        adminService.rejectRiderCertification(userId, remark);
        return Result.ok();
    }
    
    @ApiOperation("添加骑手")
    @PostMapping("/rider/add")
    public Result<?> addRider(@RequestBody Map<String, Object> params) {
        adminService.addRider(params);
        return Result.ok();
    }
    
    @ApiOperation("更新骑手")
    @PostMapping("/rider/update")
    public Result<?> updateRider(@RequestBody Map<String, Object> params) {
        adminService.updateRider(params);
        return Result.ok();
    }
    
    @ApiOperation("删除骑手")
    @PostMapping("/rider/delete")
    public Result<?> deleteRider(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.deleteRider(id);
        return Result.ok();
    }
    
    @ApiOperation("获取提现申请列表")
    @GetMapping("/withdraw/list")
    public Result<?> getWithdrawList(@RequestParam(required = false) Integer status,
                                      @RequestParam(required = false) String riderName,
                                      @RequestParam(required = false) String phone,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(adminService.getWithdrawList(status, riderName, phone, page, size));
    }
    
    @ApiOperation("获取待审核提现数量")
    @GetMapping("/withdraw/pending-count")
    public Result<?> getPendingWithdrawCount() {
        return Result.ok(adminService.getPendingWithdrawCount());
    }
    
    @ApiOperation("通过提现申请")
    @PostMapping("/withdraw/approve")
    public Result<?> approveWithdraw(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.approveWithdraw(id);
        return Result.ok();
    }
    
    @ApiOperation("拒绝提现申请")
    @PostMapping("/withdraw/reject")
    public Result<?> rejectWithdraw(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String remark = params.get("remark").toString();
        adminService.rejectWithdraw(id, remark);
        return Result.ok();
    }
    
    @ApiOperation("获取订单列表")
    @GetMapping("/order/list")
    public Result<?> getOrderList(@RequestParam(required = false) Integer status,
                                   @RequestParam(required = false) String orderNo,
                                   @RequestParam(required = false) String userName,
                                   @RequestParam(required = false) String merchantName,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(adminService.getOrderList(status, orderNo, userName, merchantName, startDate, endDate, page, size));
    }
    
    @ApiOperation("获取订单详情")
    @GetMapping("/order/{orderId}")
    public Result<?> getOrderDetail(@PathVariable Long orderId) {
        return Result.ok(adminService.getOrderDetail(orderId));
    }
    
    @ApiOperation("删除订单")
    @PostMapping("/order/delete")
    public Result<?> deleteOrder(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.deleteOrder(id);
        return Result.ok();
    }
    
    @ApiOperation("获取基础设置（已废弃）")
    @GetMapping("/settings/basic")
    @Deprecated
    public Result<?> getBasicSettings() {
        // 基础设置功能已移除（system_config表已删除）
        // 保留接口避免前端报错，返回提示信息
        return Result.ok(adminService.getBasicSettings());
    }
    
    @ApiOperation("保存基础设置（已废弃）")
    @PostMapping("/settings/basic")
    @Deprecated
    public Result<?> saveBasicSettings(@RequestBody Map<String, Object> params) {
        // 基础设置功能已移除，不做任何操作
        adminService.saveBasicSettings(params);
        return Result.ok("基础设置功能已移除");
    }
    
    @ApiOperation("获取公告列表")
    @GetMapping("/notice/list")
    public Result<?> getNoticeList() {
        return Result.ok(adminService.getNoticeList());
    }
    
    @ApiOperation("添加公告")
    @PostMapping("/notice/add")
    public Result<?> addNotice(@RequestBody Map<String, Object> params) {
        adminService.addNotice(params);
        return Result.ok();
    }
    
    @ApiOperation("更新公告")
    @PostMapping("/notice/update")
    public Result<?> updateNotice(@RequestBody Map<String, Object> params) {
        adminService.updateNotice(params);
        return Result.ok();
    }
    
    @ApiOperation("删除公告")
    @PostMapping("/notice/delete")
    public Result<?> deleteNotice(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.deleteNotice(id);
        return Result.ok();
    }
    
    @ApiOperation("更新公告状态")
    @PostMapping("/notice/status")
    public Result<?> updateNoticeStatus(@RequestBody Map<String, Object> params) {
        adminService.updateNoticeStatus(params);
        return Result.ok();
    }
    
    @ApiOperation("获取轮播图列表")
    @GetMapping("/banner/list")
    public Result<?> getBannerList() {
        return Result.ok(adminService.getBannerList());
    }
    
    @ApiOperation("添加轮播图")
    @PostMapping("/banner/add")
    public Result<?> addBanner(@RequestBody Map<String, Object> params) {
        adminService.addBanner(params);
        return Result.ok();
    }
    
    @ApiOperation("更新轮播图")
    @PostMapping("/banner/update")
    public Result<?> updateBanner(@RequestBody Map<String, Object> params) {
        adminService.updateBanner(params);
        return Result.ok();
    }
    
    @ApiOperation("删除轮播图")
    @PostMapping("/banner/delete")
    public Result<?> deleteBanner(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        adminService.deleteBanner(id);
        return Result.ok();
    }
    
    @ApiOperation("更新轮播图状态")
    @PostMapping("/banner/status")
    public Result<?> updateBannerStatus(@RequestBody Map<String, Object> params) {
        adminService.updateBannerStatus(params);
        return Result.ok();
    }
    
    @ApiOperation("获取平台配置")
    @GetMapping("/platform/config")
    public Result<?> getPlatformConfig() {
        return Result.ok(adminService.getPlatformConfig());
    }
    
    @ApiOperation("更新平台配置")
    @PostMapping("/platform/config")
    public Result<?> updatePlatformConfig(@RequestBody Map<String, Object> params) {
        adminService.updatePlatformConfig(params);
        return Result.ok();
    }
}

