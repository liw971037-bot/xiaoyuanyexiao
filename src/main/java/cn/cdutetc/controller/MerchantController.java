package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.service.MerchantService;
import cn.cdutetc.vo.GoodsCategoryVO;
import cn.cdutetc.vo.MerchantVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家控制器
 */
@Api(tags = "商家接口")
@RestController
@RequestMapping("/api/merchant")
public class MerchantController {
    
    @Autowired
    private MerchantService merchantService;
    
    @ApiOperation("获取商家列表")
    @GetMapping("/list")
    public Result<List<MerchantVO>> getMerchantList(@RequestParam(required = false) Long categoryId) {
        List<MerchantVO> list = merchantService.getMerchantList(categoryId);
        return Result.ok(list);
    }
    
    @ApiOperation("获取商家详情")
    @GetMapping("/{merchantId}")
    public Result<MerchantVO> getMerchantDetail(@PathVariable Long merchantId) {
        MerchantVO merchant = merchantService.getMerchantDetail(merchantId);
        return Result.ok(merchant);
    }
    
    @ApiOperation("获取商品分类列表")
    @GetMapping("/{merchantId}/category")
    public Result<List<GoodsCategoryVO>> getCategoryList(@PathVariable Long merchantId) {
        List<GoodsCategoryVO> list = merchantService.getCategoryList(merchantId);
        return Result.ok(list);
    }
    
    @ApiOperation("搜索商家")
    @GetMapping("/search")
    public Result<List<MerchantVO>> searchMerchants(@RequestParam String keyword) {
        List<MerchantVO> list = merchantService.searchMerchants(keyword);
        return Result.ok(list);
    }
}

