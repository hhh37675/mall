package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.Address;
import com.hhh.mall.mapper.AddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址管理控制器
 * 提供用户地址的增删改查功能
 */
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 查询用户的地址列表
     * @param userId 用户 ID，用于筛选该用户的地址
     * @return Result<List<Address>> 包含地址列表的返回结果
     */
    @GetMapping("/list")
    public Result<List<Address>> list(@RequestParam Long userId) {
        QueryWrapper<Address> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.orderByDesc("create_time");
        return Result.success(addressMapper.selectList(query));
    }

    /**
     * 新增或修改地址
     * @param address 地址信息对象
     * @return Result<String> 包含保存结果的返回信息
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody Address address) {
        if (address.getId() == null) {
            addressMapper.insert(address);
        } else {
            addressMapper.updateById(address);
        }
        return Result.success("保存成功");
    }

    /**
     * 删除地址
     * @param id 地址 ID
     * @return Result<String> 包含删除结果的返回信息
     */
    @GetMapping("/delete")
    public Result<String> delete(@RequestParam Long id) {
        addressMapper.deleteById(id);
        return Result.success("删除成功");
    }
}