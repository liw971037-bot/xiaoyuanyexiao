package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.entity.User;
import cn.cdutetc.entity.Wallet;
import cn.cdutetc.entity.WalletFlow;
import cn.cdutetc.entity.WithdrawApply;
import cn.cdutetc.mapper.UserMapper;
import cn.cdutetc.mapper.WalletFlowMapper;
import cn.cdutetc.mapper.WalletMapper;
import cn.cdutetc.mapper.WithdrawApplyMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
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
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WalletMapper walletMapper;
    
    @Autowired
    private WalletFlowMapper walletFlowMapper;
    
    @ApiOperation("提交提现申请")
    @PostMapping("/apply")
    public Result<?> applyWithdraw(@RequestAttribute("userId") Long userId,
                                    @RequestBody Map<String, Object> params) {
        log.info("提交提现申请: userId={}, params={}", userId, params);
        
        // 验证提现金额
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        if (amount.compareTo(new BigDecimal("10")) < 0) {
            return Result.error("提现金额不能低于10元");
        }
        
        // 验证账户类型
        String accountTypeStr = params.get("accountType").toString();
        Integer accountType;
        switch (accountTypeStr) {
            case "微信":
                accountType = 2;
                break;
            case "支付宝":
                accountType = 1;
                break;
            case "银行卡":
                accountType = 3;
                break;
            default:
                return Result.error("账户类型不正确");
        }
        
        WithdrawApply apply = new WithdrawApply();
        apply.setUserId(userId);
        apply.setAmount(amount);
        apply.setAccountType(accountType);
        apply.setAccount(params.get("account").toString());
        apply.setRealName(params.get("realName").toString());
        apply.setStatus(0); // 待审核
        
        withdrawApplyMapper.insert(apply);
        
        log.info("提现申请提交成功: applyId={}", apply.getId());
        return Result.ok("提现申请提交成功");
    }
    
    @ApiOperation("获取提现记录")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getWithdrawList(@RequestAttribute("userId") Long userId) {
        log.info("获取提现记录: userId={}", userId);
        
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawApply::getUserId, userId);
        wrapper.orderByDesc(WithdrawApply::getCreateTime);
        
        List<WithdrawApply> list = withdrawApplyMapper.selectList(wrapper);
        
        // 转换为前端需要的格式
        List<Map<String, Object>> result = list.stream().map(apply -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", apply.getId());
            map.put("amount", apply.getAmount());
            map.put("account", apply.getAccount());
            map.put("accountType", getAccountTypeName(apply.getAccountType()));
            map.put("realName", apply.getRealName());
            map.put("status", apply.getStatus());
            map.put("statusText", getStatusText(apply.getStatus()));
            map.put("remark", apply.getRemark() != null ? apply.getRemark() : "");
            map.put("createTime", apply.getCreateTime());
            map.put("auditTime", apply.getAuditTime());
            return map;
        }).collect(java.util.stream.Collectors.toList());
        
        return Result.ok(result);
    }
    
    @ApiOperation("获取提现记录（管理员）")
    @GetMapping("/admin/list")
    public Result<Map<String, Object>> getWithdrawListForAdmin(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String riderName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("管理员获取提现记录: status={}, riderName={}, phone={}", status, riderName, phone);
        
        // 使用 MyBatis-Plus 分页
        Page<WithdrawApply> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(WithdrawApply::getStatus, status);
        }
        
        wrapper.orderByDesc(WithdrawApply::getCreateTime);
        
        IPage<WithdrawApply> result = withdrawApplyMapper.selectPage(pageParam, wrapper);
        
        // 转换为前端需要的格式
        List<Map<String, Object>> records = result.getRecords().stream().map(apply -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", apply.getId());
            map.put("amount", apply.getAmount());
            map.put("account", apply.getAccount());
            map.put("accountType", getAccountTypeName(apply.getAccountType()));
            map.put("realName", apply.getRealName());
            map.put("status", apply.getStatus());
            map.put("statusText", getStatusText(apply.getStatus()));
            map.put("remark", apply.getRemark() != null ? apply.getRemark() : "");
            map.put("createTime", apply.getCreateTime());
            map.put("auditTime", apply.getAuditTime());
            
            // 查询骑手信息
            User rider = userMapper.selectById(apply.getUserId());
            if (rider != null) {
                map.put("riderName", rider.getRealName() != null ? rider.getRealName() : rider.getNickname());
                map.put("phone", rider.getPhone());
            } else {
                map.put("riderName", "未知");
                map.put("phone", "-");
            }
            
            return map;
        }).collect(java.util.stream.Collectors.toList());
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", result.getTotal());
        
        return Result.ok(resultMap);
    }
    
    @ApiOperation("获取待审核提现数量（管理员）")
    @GetMapping("/admin/pending-count")
    public Result<Integer> getPendingCount() {
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawApply::getStatus, 0);
        Long count = withdrawApplyMapper.selectCount(wrapper);
        return Result.ok(count.intValue());
    }
    
    @ApiOperation("审核通过提现申请（管理员）")
    @PostMapping("/admin/approve")
    public Result<?> approveWithdraw(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        log.info("管理员审核通过提现申请: id={}", id);
        
        WithdrawApply apply = withdrawApplyMapper.selectById(id);
        if (apply == null) {
            return Result.error("提现申请不存在");
        }
        
        if (apply.getStatus() != 0) {
            return Result.error("该申请已审核");
        }
        
        // 更新提现申请状态
        apply.setStatus(1); // 已通过
        apply.setAuditTime(LocalDateTime.now());
        withdrawApplyMapper.updateById(apply);
        
        // 扣除骑手钱包余额
        Wallet wallet = walletMapper.selectByUserId(apply.getUserId());
        if (wallet != null) {
            wallet.setBalance(wallet.getBalance().subtract(apply.getAmount()));
            walletMapper.updateById(wallet);
            
            // 创建提现流水记录
            WalletFlow flow = new WalletFlow();
            flow.setUserId(apply.getUserId());
            flow.setType(2); // 2-提现
            flow.setAmount(apply.getAmount());
            flow.setStatus(1); // 1-已结算
            flow.setRemark("提现申请审核通过");
            walletFlowMapper.insert(flow);
        }
        
        log.info("提现申请审核通过: id={}, amount={}", id, apply.getAmount());
        return Result.ok("审核通过");
    }
    
    @ApiOperation("拒绝提现申请（管理员）")
    @PostMapping("/admin/reject")
    public Result<?> rejectWithdraw(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String remark = params.get("remark").toString();
        log.info("管理员拒绝提现申请: id={}, remark={}", id, remark);
        
        WithdrawApply apply = withdrawApplyMapper.selectById(id);
        if (apply == null) {
            return Result.error("提现申请不存在");
        }
        
        if (apply.getStatus() != 0) {
            return Result.error("该申请已审核");
        }
        
        // 更新提现申请状态
        apply.setStatus(2); // 已拒绝
        apply.setRemark(remark);
        apply.setAuditTime(LocalDateTime.now());
        withdrawApplyMapper.updateById(apply);
        
        log.info("提现申请已拒绝: id={}", id);
        return Result.ok("已拒绝");
    }
    
    /**
     * 获取账户类型名称
     */
    private String getAccountTypeName(Integer accountType) {
        if (accountType == null) return "未知";
        switch (accountType) {
            case 1: return "支付宝";
            case 2: return "微信";
            case 3: return "银行卡";
            default: return "未知";
        }
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            default: return "未知";
        }
    }
}

