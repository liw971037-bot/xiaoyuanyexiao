package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.service.GoodsService;
import cn.cdutetc.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@Api(tags = "商品接口")
@RestController
@RequestMapping("/api/goods")
public class GoodsController {
    
    @Autowired
    private GoodsService goodsService;
    
    @ApiOperation("获取商品列表")
    @GetMapping("/list")
    public Result<List<GoodsVO>> getGoodsList(
            @RequestParam Long merchantId,
            @RequestParam(required = false) Long categoryId) {
        List<GoodsVO> list = goodsService.getGoodsList(merchantId, categoryId);
        return Result.ok(list);
    }
    
    @ApiOperation("获取商品详情")
    @GetMapping("/{goodsId}")
    public Result<GoodsVO> getGoodsDetail(@PathVariable Long goodsId) {
        GoodsVO goods = goodsService.getGoodsDetail(goodsId);
        return Result.ok(goods);
    }
    
    @ApiOperation("搜索商品")
    @GetMapping("/search")
    public Result<List<GoodsVO>> searchGoods(@RequestParam String keyword) {
        List<GoodsVO> list = goodsService.searchGoods(keyword);
        return Result.ok(list);
    }
}

