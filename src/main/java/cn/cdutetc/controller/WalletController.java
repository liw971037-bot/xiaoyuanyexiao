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
            // 前端期望的字段名
            result.put("totalIncome", wallet.getTotalIncome() != null ? wallet.getTotalIncome() : 0);
            result.put("pendingAmount", wallet.getBalance() != null ? wallet.getBalance() : 0); // 待结算 = 余额
            result.put("settledAmount", wallet.getTotalIncome() != null && wallet.getBalance() != null 
                ? wallet.getTotalIncome().subtract(wallet.getBalance()) : 0); // 已结算 = 总收入 - 余额
            result.put("withdrawableAmount", wallet.getBalance() != null ? wallet.getBalance() : 0); // 可提现金额 = 余额
        } else {
            result.put("totalIncome", 0);
            result.put("pendingAmount", 0);
            result.put("settledAmount", 0);
            result.put("withdrawableAmount", 0);
        }
        
        log.info("钱包信息返回: {}", result);
        return Result.ok(result);
    }
    
    @ApiOperation("获取钱包流水")
    @GetMapping("/flow")
    public Result<List<Map<String, Object>>> getWalletFlow(@RequestAttribute("userId") Long userId,
                                                   @RequestParam(required = false) String startDate,
                                                   @RequestParam(required = false) String endDate) {
        log.info("获取钱包流水: userId={}, startDate={}, endDate={}", userId, startDate, endDate);
        
        LambdaQueryWrapper<WalletFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WalletFlow::getUserId, userId);
        
        // TODO: 添加日期范围过滤
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(WalletFlow::getCreateTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(WalletFlow::getCreateTime, endDate + " 23:59:59");
        }
        
        wrapper.orderByDesc(WalletFlow::getCreateTime);
        
        List<WalletFlow> flowList = walletFlowMapper.selectList(wrapper);
        
        // 转换为前端需要的格式
        List<Map<String, Object>> result = flowList.stream().map(flow -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", flow.getId());
            map.put("type", flow.getType());
            map.put("typeText", flow.getType() == 1 ? "配送收入" : "提现");
            map.put("amount", flow.getAmount());
            map.put("remark", flow.getRemark() != null ? flow.getRemark() : "");
            map.put("createTime", flow.getCreateTime());
            map.put("status", flow.getStatus());
            return map;
        }).collect(java.util.stream.Collectors.toList());
        
        return Result.ok(result);
    }
}

