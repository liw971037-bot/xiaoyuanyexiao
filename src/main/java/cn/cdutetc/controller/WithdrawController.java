package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.entity.WithdrawApply;
import cn.cdutetc.mapper.WithdrawApplyMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 提现控制器
 */
@Slf4j
@Api(tags = "提现接口")
@RestController
@RequestMapping("/api/withdraw")
public class WithdrawController {
    
    @Autowired
    private WithdrawApplyMapper withdrawApplyMapper;
    
    @ApiOperation("提交提现申请")
    @PostMapping("/apply")
    public Result<?> applyWithdraw(@RequestAttribute("userId") Long userId,
                                    @RequestBody Map<String, Object> params) {
        log.info("提交提现申请: userId={}, params={}", userId, params);
        
        WithdrawApply apply = new WithdrawApply();
        apply.setUserId(userId);
        apply.setAmount(new BigDecimal(params.get("amount").toString()));
        apply.setAccountType(Integer.parseInt(params.get("accountType").toString()));
        apply.setAccount(params.get("account").toString());
        apply.setRealName(params.get("realName").toString());
        apply.setStatus(0); // 待审核
        
        withdrawApplyMapper.insert(apply);
        
        return Result.ok();
    }
    
    @ApiOperation("获取提现记录")
    @GetMapping("/list")
    public Result<List<WithdrawApply>> getWithdrawList(@RequestAttribute(value = "userId", required = false) Long userId,
                                                        @RequestParam(required = false) Long userId2) {
        // 支持两种方式传递userId：从token或从参数
        Long finalUserId = userId != null ? userId : userId2;
        
        log.info("获取提现记录: userId={}", finalUserId);
        
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        if (finalUserId != null) {
            wrapper.eq(WithdrawApply::getUserId, finalUserId);
        }
        wrapper.orderByDesc(WithdrawApply::getCreateTime);
        
        List<WithdrawApply> list = withdrawApplyMapper.selectList(wrapper);
        
        return Result.ok(list);
    }
}

