package cn.cdutetc.service;

import cn.cdutetc.dto.CartAddDTO;
import cn.cdutetc.vo.CartVO;
import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {
    
    /**
     * 添加到购物车
     * @param userId 用户ID
     * @param cartAddDTO 购物车信息
     */
    void addCart(Long userId, CartAddDTO cartAddDTO);
    
    /**
     * 获取购物车列表
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartVO> getCartList(Long userId);
    
    /**
     * 更新购物车数量
     * @param cartId 购物车ID
     * @param quantity 数量
     */
    void updateQuantity(Long cartId, Integer quantity);
    
    /**
     * 删除购物车
     * @param cartId 购物车ID
     */
    void deleteCart(Long cartId);
    
    /**
     * 清空购物车
     * @param userId 用户ID
     */
    void clearCart(Long userId);
    
    /**
     * 获取购物车数量
     * @param userId 用户ID
     * @return 数量
     */
    Integer getCartCount(Long userId);
}

