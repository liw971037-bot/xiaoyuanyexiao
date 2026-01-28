package cn.cdutetc.service;

import cn.cdutetc.dto.AddressSaveDTO;
import cn.cdutetc.entity.Address;
import java.util.List;

/**
 * 地址服务接口
 */
public interface AddressService {
    
    /**
     * 获取地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> getAddressList(Long userId);
    
    /**
     * 获取地址详情
     * @param addressId 地址ID
     * @return 地址详情
     */
    Address getAddressDetail(Long addressId);
    
    /**
     * 保存地址（新增或编辑）
     * @param userId 用户ID
     * @param addressDTO 地址信息
     * @return 地址ID
     */
    Long saveAddress(Long userId, AddressSaveDTO addressDTO);
    
    /**
     * 删除地址
     * @param addressId 地址ID
     */
    void deleteAddress(Long addressId);
    
    /**
     * 设置默认地址
     * @param userId 用户ID
     * @param addressId 地址ID
     */
    void setDefaultAddress(Long userId, Long addressId);
    
    /**
     * 获取默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    Address getDefaultAddress(Long userId);
}

