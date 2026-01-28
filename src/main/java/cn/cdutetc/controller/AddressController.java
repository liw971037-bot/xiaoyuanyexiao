package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.AddressSaveDTO;
import cn.cdutetc.entity.Address;
import cn.cdutetc.service.AddressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址控制器
 */
@Api(tags = "地址接口")
@RestController
@RequestMapping("/api/address")
public class AddressController {
    
    @Autowired
    private AddressService addressService;
    
    @ApiOperation("获取地址列表")
    @GetMapping("/list")
    public Result<List<Address>> getAddressList(@RequestAttribute("userId") Long userId) {
        List<Address> list = addressService.getAddressList(userId);
        return Result.ok(list);
    }
    
    @ApiOperation("获取地址详情")
    @GetMapping("/{addressId}")
    public Result<Address> getAddressDetail(@PathVariable Long addressId) {
        Address address = addressService.getAddressDetail(addressId);
        return Result.ok(address);
    }
    
    @ApiOperation("保存地址")
    @PostMapping("/save")
    public Result<Long> saveAddress(@RequestAttribute("userId") Long userId,
                                    @RequestBody AddressSaveDTO addressDTO) {
        Long addressId = addressService.saveAddress(userId, addressDTO);
        return Result.ok(addressId);
    }
    
    @ApiOperation("删除地址")
    @DeleteMapping("/{addressId}")
    public Result<Void> deleteAddress(@PathVariable Long addressId) {
        addressService.deleteAddress(addressId);
        return Result.ok();
    }
    
    @ApiOperation("设置默认地址")
    @PutMapping("/{addressId}/default")
    public Result<Void> setDefaultAddress(@RequestAttribute("userId") Long userId,
                                          @PathVariable Long addressId) {
        addressService.setDefaultAddress(userId, addressId);
        return Result.ok();
    }
    
    @ApiOperation("获取默认地址")
    @GetMapping("/default")
    public Result<Address> getDefaultAddress(@RequestAttribute("userId") Long userId) {
        Address address = addressService.getDefaultAddress(userId);
        return Result.ok(address);
    }
}

