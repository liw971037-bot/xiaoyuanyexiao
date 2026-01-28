package cn.cdutetc.service.impl;

import cn.cdutetc.dto.AddressSaveDTO;
import cn.cdutetc.entity.Address;
import cn.cdutetc.mapper.AddressMapper;
import cn.cdutetc.service.AddressService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 地址服务实现
 */
@Service
public class AddressServiceImpl implements AddressService {
    
    @Autowired
    private AddressMapper addressMapper;
    
    @Override
    public List<Address> getAddressList(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.orderByDesc(Address::getIsDefault);
        wrapper.orderByDesc(Address::getCreateTime);
        return addressMapper.selectList(wrapper);
    }
    
    @Override
    public Address getAddressDetail(Long addressId) {
        return addressMapper.selectById(addressId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveAddress(Long userId, AddressSaveDTO addressDTO) {
        Address address = new Address();
        BeanUtils.copyProperties(addressDTO, address);
        address.setUserId(userId);
        
        // 如果设置为默认地址，先取消其他默认地址
        if (addressDTO.getIsDefault() != null && addressDTO.getIsDefault() == 1) {
            LambdaUpdateWrapper<Address> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Address::getUserId, userId);
            updateWrapper.set(Address::getIsDefault, 0);
            addressMapper.update(null, updateWrapper);
        }
        
        if (addressDTO.getId() != null) {
            // 编辑
            addressMapper.updateById(address);
            return address.getId();
        } else {
            // 新增
            addressMapper.insert(address);
            return address.getId();
        }
    }
    
    @Override
    public void deleteAddress(Long addressId) {
        addressMapper.deleteById(addressId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        // 先取消所有默认地址
        LambdaUpdateWrapper<Address> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Address::getUserId, userId);
        updateWrapper.set(Address::getIsDefault, 0);
        addressMapper.update(null, updateWrapper);
        
        // 设置新的默认地址
        Address address = addressMapper.selectById(addressId);
        if (address != null) {
            address.setIsDefault(1);
            addressMapper.updateById(address);
        }
    }
    
    @Override
    public Address getDefaultAddress(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.eq(Address::getIsDefault, 1);
        wrapper.last("LIMIT 1");
        return addressMapper.selectOne(wrapper);
    }
}

