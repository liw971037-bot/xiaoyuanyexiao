package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.service.UserService;
import cn.cdutetc.vo.UserInfoVO;
import cn.cdutetc.vo.UserLoginVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 * 优化说明：添加骑手相关接口
 */
@Api(tags = "用户接口")
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO loginDTO) {
        UserLoginVO loginVO = userService.login(loginDTO);
        return Result.ok(loginVO);
    }
    
    @ApiOperation("获取用户信息")
    @GetMapping("/info")
    public Result<UserInfoVO> getUserInfo(@RequestAttribute("userId") Long userId) {
        UserInfoVO userInfo = userService.getUserInfo(userId);
        return Result.ok(userInfo);
    }
    
    @ApiOperation("更新用户信息")
    @PostMapping("/update")
    public Result<UserInfoVO> updateUserInfo(@RequestAttribute("userId") Long userId,
                                              @RequestBody Map<String, Object> params) {
        UserInfoVO userInfo = userService.updateUserInfo(userId, params);
        return Result.ok(userInfo);
    }
    
    // ========== 骑手相关接口 ==========
    
    @ApiOperation("骑手认证申请")
    @PostMapping("/rider/apply")
    public Result<?> applyRiderCertification(@RequestAttribute("userId") Long userId,
                                              @RequestBody Map<String, Object> params) {
        userService.applyRiderCertification(userId, params);
        return Result.ok();
    }
    
    @ApiOperation("获取骑手信息")
    @GetMapping("/rider/info")
    public Result<UserInfoVO> getRiderInfo(@RequestAttribute("userId") Long userId) {
        UserInfoVO riderInfo = userService.getRiderInfo(userId);
        return Result.ok(riderInfo);
    }
    
    @ApiOperation("查询骑手列表")
    @GetMapping("/rider/list")
    public Result<IPage<UserInfoVO>> getRiderList(@RequestParam(required = false) Integer status,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size) {
        IPage<UserInfoVO> riderList = userService.getRiderList(status, page, size);
        return Result.ok(riderList);
    }
    
    @ApiOperation("获取骑手今日统计")
    @GetMapping("/rider/stats/today")
    public Result<Map<String, Object>> getRiderTodayStats(@RequestAttribute("userId") Long userId) {
        // TODO: 实现骑手今日统计
        Map<String, Object> stats = new HashMap<>();
        stats.put("orderCount", 0);
        stats.put("income", "0.00");
        stats.put("distance", "0.0");
        return Result.ok(stats);
    }
    
    @ApiOperation("获取骑手详情（管理员）")
    @GetMapping("/rider/detail/{userId}")
    public Result<UserInfoVO> getRiderDetail(@PathVariable Long userId) {
        UserInfoVO riderInfo = userService.getUserInfo(userId);
        return Result.ok(riderInfo);
    }
    
    @ApiOperation("审核骑手认证（管理员）")
    @PostMapping("/rider/audit")
    public Result<?> auditRiderCertification(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Integer auditStatus = Integer.valueOf(params.get("auditStatus").toString());
        String remark = params.containsKey("remark") ? params.get("remark").toString() : "";
        
        if (auditStatus == 1) {
            // 审核通过
            userService.auditRiderCertification(userId, 1, "审核通过");
        } else {
            // 审核拒绝
            userService.auditRiderCertification(userId, 2, remark);
        }
        return Result.ok();
    }
}

