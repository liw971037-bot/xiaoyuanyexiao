package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.service.UserService;
import cn.cdutetc.vo.UserInfoVO;
import cn.cdutetc.vo.UserLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户控制器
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
}

