package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.Shop;
import com.hhh.mall.mapper.ShopMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 店铺控制器
 * 提供店铺的创建、查询等功能
 */
@RestController
@RequestMapping("/shop")
@CrossOrigin
public class ShopController {

    @Autowired
    private ShopMapper shopMapper;

    /**
     * 创建店铺或重新提交审核
     * 检查用户是否已申请过店铺，根据审核状态进行不同处理
     * @param shop 店铺信息对象
     * @return Result<String> 包含申请结果的返回信息
     */
    @PostMapping("/create")
    public Result<String> createShop(@RequestBody Shop shop) {
        QueryWrapper<Shop> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", shop.getMerchantId());
        Shop existShop = shopMapper.selectOne(queryWrapper);

        if (existShop != null) {
            if (existShop.getStatus() == 0) return Result.error("您已有待审核的店铺申请，请耐心等待管理员审核");
            if (existShop.getStatus() == 1) return Result.error("您已经开通了店铺，无法重复开通");
            if (existShop.getStatus() == 2) {
                existShop.setShopName(shop.getShopName());
                existShop.setDescription(shop.getDescription());
                existShop.setStatus(0);
                shopMapper.updateById(existShop);
                return Result.success("已重新提交审核，请等待！");
            }
        }

        shop.setStatus(0);
        shop.setCreateTime(LocalDateTime.now());
        shopMapper.insert(shop);
        return Result.success("店铺入驻申请提交成功，请等待系统管理员审核！");
    }

    /**
     * 获取用户的店铺信息
     * @param userId 用户 ID
     * @return Result<Shop> 包含店铺信息的返回结果
     */
    @GetMapping("/my")
    public Result<Shop> getMyShop(@RequestParam Long userId) {
        QueryWrapper<Shop> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("merchant_id", userId);
        Shop shop = shopMapper.selectOne(queryWrapper);
        return Result.success(shop);
    }
}