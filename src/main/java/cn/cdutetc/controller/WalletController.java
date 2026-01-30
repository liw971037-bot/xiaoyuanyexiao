package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.entity.Wallet;
import cn.cdutetc.entity.WalletFlow;
import cn.cdutetc.mapper.WalletFlowMapper;
import cn.cdutetc.mapper.WalletMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 钱包控制器
 */
@Slf4j
@Api(tags = "钱包接口")
@RestController
@RequestMapping("/api/wallet")
public class WalletController {
    
    @Autowired
    private WalletMapper walletMapper;
    
    @Autowired
    private WalletFlowMapper walletFlowMapper;
    
    @ApiOperation("获取钱包信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> getWalletInfo(@RequestAttribute("userId") Long userId) {
        log.info("获取钱包信息: userId={}", userId);
        
        Wallet wallet = walletMapper.selectByUserId(userId);
        
        Map<String, Object> result = new HashMap<>();
        if (wallet != null) {
            result.put("balance", wallet.getBalance());
            result.put("totalIncome", wallet.getTotalIncome());
            result.put("withdrawableAmount", wallet.getBalance()); // 可提现金额等于余额
        } else {
            result.put("balance", 0);
            result.put("totalIncome", 0);
            result.put("withdrawableAmount", 0);
        }
        
        return Result.ok(result);
    }
    
    @ApiOperation("获取钱包流水")
    @GetMapping("/flow")
    public Result<List<WalletFlow>> getWalletFlow(@RequestAttribute("userId") Long userId,
                                                   @RequestParam(required = false) String startDate,
                                                   @RequestParam(required = false) String endDate) {
        log.info("获取钱包流水: userId={}, startDate={}, endDate={}", userId, startDate, endDate);
        
        LambdaQueryWrapper<WalletFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WalletFlow::getUserId, userId);
        
        // TODO: 添加日期范围过滤
        
        wrapper.orderByDesc(WalletFlow::getCreateTime);
        
        List<WalletFlow> flowList = walletFlowMapper.selectList(wrapper);
        
        return Result.ok(flowList);
    }
}

