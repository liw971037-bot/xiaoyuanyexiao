package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.CartAddDTO;
import cn.cdutetc.dto.CartUpdateQuantityDTO;
import cn.cdutetc.service.CartService;
import cn.cdutetc.vo.CartVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@Api(tags = "购物车接口")
@RestController
@RequestMapping("/api/cart")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @ApiOperation("添加到购物车")
    @PostMapping("/add")
    public Result<Void> addCart(@RequestAttribute("userId") Long userId,
                                @RequestBody CartAddDTO cartAddDTO) {
        cartService.addCart(userId, cartAddDTO);
        return Result.ok();
    }
    
    @ApiOperation("获取购物车列表")
    @GetMapping("/list")
    public Result<List<CartVO>> getCartList(@RequestAttribute("userId") Long userId) {
        List<CartVO> list = cartService.getCartList(userId);
        return Result.ok(list);
    }
    
    @ApiOperation("更新购物车数量")
    @PutMapping("/{cartId}/quantity")
    public Result<Void> updateQuantity(@PathVariable Long cartId,
                                       @RequestBody CartUpdateQuantityDTO dto) {
        cartService.updateQuantity(cartId, dto.getQuantity());
        return Result.ok();
    }
    
    @ApiOperation("删除购物车")
    @DeleteMapping("/{cartId}")
    public Result<Void> deleteCart(@PathVariable Long cartId) {
        cartService.deleteCart(cartId);
        return Result.ok();
    }
    
    @ApiOperation("清空购物车")
    @DeleteMapping("/clear")
    public Result<Void> clearCart(@RequestAttribute("userId") Long userId) {
        cartService.clearCart(userId);
        return Result.ok();
    }
    
    @ApiOperation("获取购物车数量")
    @GetMapping("/count")
    public Result<Integer> getCartCount(@RequestAttribute("userId") Long userId) {
        Integer count = cartService.getCartCount(userId);
        return Result.ok(count);
    }
}

