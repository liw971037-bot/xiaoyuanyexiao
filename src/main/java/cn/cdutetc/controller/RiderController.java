package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.RiderCertificationDTO;
import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.dto.WithdrawApplyDTO;
import cn.cdutetc.service.RiderService;
import cn.cdutetc.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 骑手控制器
 */
@Api(tags = "骑手接口")
@RestController
@RequestMapping("/api/rider")
public class RiderController {
    
    @Autowired
    private RiderService riderService;
    
    @ApiOperation("骑手登录")
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO loginDTO) {
        UserLoginVO loginVO = riderService.login(loginDTO);
        return Result.ok(loginVO);
    }
    
    @ApiOperation("获取骑手信息")
    @GetMapping("/info")
    public Result<UserInfoVO> getRiderInfo(@RequestAttribute("userId") Long riderId) {
        UserInfoVO userInfo = riderService.getRiderInfo(riderId);
        return Result.ok(userInfo);
    }
    
    @ApiOperation("更新骑手头像")
    @PostMapping("/update/avatar")
    public Result<Void> updateAvatar(@RequestAttribute("userId") Long riderId,
                                     @RequestBody Map<String, String> params) {
        String avatar = params.get("avatar");
        riderService.updateAvatar(riderId, avatar);
        return Result.ok();
    }
    
    @ApiOperation("骑手认证（上传身份证）")
    @PostMapping("/certification")
    public Result<Void> certification(@RequestAttribute("userId") Long riderId,
                                      @Valid @RequestBody RiderCertificationDTO certificationDTO) {
        riderService.certification(riderId, certificationDTO);
        return Result.ok();
    }
    
    @ApiOperation("获取待抢订单列表")
    @GetMapping("/order/grab-list")
    public Result<List<RiderGrabOrderVO>> getGrabOrderList() {
        List<RiderGrabOrderVO> list = riderService.getGrabOrderList();
        return Result.ok(list);
    }
    
    @ApiOperation("抢单")
    @PostMapping("/order/{orderId}/grab")
    public Result<Void> grabOrder(@RequestAttribute("userId") Long riderId,
                                   @PathVariable Long orderId) {
        riderService.grabOrder(riderId, orderId);
        return Result.ok();
    }
    
    @ApiOperation("获取待配送订单列表")
    @GetMapping("/order/delivery-list")
    public Result<List<OrderListVO>> getDeliveryOrderList(@RequestAttribute("userId") Long riderId) {
        List<OrderListVO> list = riderService.getDeliveryOrderList(riderId);
        return Result.ok(list);
    }
    
    @ApiOperation("获取已完成订单列表")
    @GetMapping("/order/completed-list")
    public Result<List<OrderListVO>> getCompletedOrderList(@RequestAttribute("userId") Long riderId) {
        List<OrderListVO> list = riderService.getCompletedOrderList(riderId);
        return Result.ok(list);
    }
    
    @ApiOperation("获取订单详情")
    @GetMapping("/order/{orderId}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable Long orderId) {
        OrderDetailVO order = riderService.getOrderDetail(orderId);
        return Result.ok(order);
    }
    
    @ApiOperation("标记已取餐")
    @PutMapping("/order/{orderId}/picked-up")
    public Result<Void> markPickedUp(@PathVariable Long orderId) {
        riderService.markPickedUp(orderId);
        return Result.ok();
    }
    
    @ApiOperation("确认送达")
    @PutMapping("/order/{orderId}/delivered")
    public Result<Void> markDelivered(@PathVariable Long orderId) {
        riderService.markDelivered(orderId);
        return Result.ok();
    }
    
    @ApiOperation("获取钱包信息")
    @GetMapping("/wallet")
    public Result<RiderWalletVO> getWallet(@RequestAttribute("userId") Long riderId) {
        RiderWalletVO wallet = riderService.getWallet(riderId);
        return Result.ok(wallet);
    }
    
    @ApiOperation("获取钱包流水")
    @GetMapping("/wallet/flow")
    public Result<List<WalletFlowVO>> getWalletFlow(
            @RequestAttribute("userId") Long riderId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<WalletFlowVO> list = riderService.getWalletFlow(riderId, startDate, endDate);
        return Result.ok(list);
    }
    
    @ApiOperation("申请提现")
    @PostMapping("/wallet/withdraw")
    public Result<Void> applyWithdraw(@RequestAttribute("userId") Long riderId,
                                      @RequestBody WithdrawApplyDTO withdrawDTO) {
        riderService.applyWithdraw(riderId, withdrawDTO);
        return Result.ok();
    }
    
    @ApiOperation("获取今日数据统计")
    @GetMapping("/stats/today")
    public Result<RiderTodayStatsVO> getTodayStats(@RequestAttribute("userId") Long riderId) {
        RiderTodayStatsVO stats = riderService.getTodayStats(riderId);
        return Result.ok(stats);
    }
    
    @ApiOperation("获取提现记录")
    @GetMapping("/withdraw/list")
    public Result<List<WithdrawRecordVO>> getWithdrawList(@RequestAttribute("userId") Long riderId) {
        List<WithdrawRecordVO> list = riderService.getWithdrawList(riderId);
        return Result.ok(list);
    }
}

