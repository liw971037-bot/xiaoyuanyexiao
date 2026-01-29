package cn.cdutetc.service.impl;

import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.dto.CartAddDTO;
import cn.cdutetc.entity.Cart;
import cn.cdutetc.entity.Goods;
import cn.cdutetc.entity.Merchant;
import cn.cdutetc.mapper.CartMapper;
import cn.cdutetc.mapper.GoodsMapper;
import cn.cdutetc.mapper.MerchantMapper;
import cn.cdutetc.service.CartService;
import cn.cdutetc.vo.CartVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现
 */
@Service
public class CartServiceImpl implements CartService {
    
    @Autowired
    private CartMapper cartMapper;
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private MerchantMapper merchantMapper;
    
    @Override
    public void addCart(Long userId, CartAddDTO cartAddDTO) {
        // 查询商品信息
        Goods goods = goodsMapper.selectById(cartAddDTO.getGoodsId());
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        
        if (goods.getStatus() != 1) {
            throw new BusinessException("商品已下架");
        }
        
        // 检查库存
        if (goods.getStock() < cartAddDTO.getQuantity()) {
            throw new BusinessException("库存不足");
        }
        
        // 查询购物车中是否已存在该商品
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.eq(Cart::getGoodsId, cartAddDTO.getGoodsId());
        Cart existCart = cartMapper.selectOne(wrapper);
        
        if (existCart != null) {
            // 如果已存在，更新数量
            existCart.setQuantity(existCart.getQuantity() + cartAddDTO.getQuantity());
            cartMapper.updateById(existCart);
        } else {
            // 如果不存在，新增
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setGoodsId(cartAddDTO.getGoodsId());
            cart.setMerchantId(goods.getMerchantId());
            cart.setQuantity(cartAddDTO.getQuantity());
            
            try {
                cartMapper.insert(cart);
            } catch (org.springframework.dao.DuplicateKeyException e) {
                // 捕获唯一索引冲突异常，说明并发情况下已经插入了，直接更新数量
                existCart = cartMapper.selectOne(wrapper);
                if (existCart != null) {
                    existCart.setQuantity(existCart.getQuantity() + cartAddDTO.getQuantity());
                    cartMapper.updateById(existCart);
                }
            }
        }
    }
    
    @Override
    public List<CartVO> getCartList(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.orderByDesc(Cart::getCreateTime);
        
        List<Cart> carts = cartMapper.selectList(wrapper);
        
        return carts.stream().map(cart -> {
            CartVO vo = new CartVO();
            vo.setId(cart.getId());
            vo.setGoodsId(cart.getGoodsId());
            vo.setQuantity(cart.getQuantity());
            vo.setMerchantId(cart.getMerchantId());
            
            // 查询商品信息
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods != null) {
                vo.setGoodsName(goods.getName());
                vo.setGoodsImage(goods.getImage());
                vo.setGoodsPrice(goods.getPrice());
            }
            
            // 查询商家信息
            Merchant merchant = merchantMapper.selectById(cart.getMerchantId());
            if (merchant != null) {
                vo.setMerchantName(merchant.getName());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public void updateQuantity(Long cartId, Integer quantity) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BusinessException("购物车不存在");
        }
        
        // 检查库存
        Goods goods = goodsMapper.selectById(cart.getGoodsId());
        if (goods != null && goods.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }
        
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
    }
    
    @Override
    public void deleteCart(Long cartId) {
        cartMapper.deleteById(cartId);
    }
    
    @Override
    public void clearCart(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        cartMapper.delete(wrapper);
    }
    
    @Override
    public Integer getCartCount(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        return cartMapper.selectCount(wrapper).intValue();
    }
}

