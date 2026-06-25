package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.Shop;
import com.hhh.mall.entity.User;
import com.hhh.mall.mapper.ShopMapper;
import com.hhh.mall.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台店铺管理控制器
 * 提供管理员对店铺入驻申请的审核功能
 */
@RestController
@RequestMapping("/admin/shop")
@CrossOrigin
public class AdminShopController {

    @Autowired
    private ShopMapper shopMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取所有待审核的店铺列表，并附带商家详细信息
     * @return Result<List<Map<String, Object>>> 包含待审核店铺及其商家信息的返回结果
     *         每个店铺包含：id、shopName、description、createTime、merchantUid、merchantNickname、merchantPhone、merchantAvatar
     */
    @GetMapping("/pending")
    public Result<List<Map<String, Object>>> getPendingShops() {
        QueryWrapper<Shop> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 0);
        List<Shop> shops = shopMapper.selectList(queryWrapper);

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Shop shop : shops) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", shop.getId());
            map.put("shopName", shop.getShopName());
            map.put("description", shop.getDescription());
            map.put("createTime", shop.getCreateTime());

            // 根据商家 ID 查询用户信息
            User merchant = userMapper.selectById(shop.getMerchantId());
            if (merchant != null) {
                map.put("merchantUid", merchant.getUid());
                map.put("merchantNickname", merchant.getNickname());
                map.put("merchantPhone", merchant.getPhone());
                map.put("merchantAvatar", merchant.getAvatar());
            } else {
                map.put("merchantUid", "未知");
                map.put("merchantNickname", "账号异常/已注销");
                map.put("merchantPhone", "无");
            }
            resultList.add(map);
        }
        return Result.success(resultList);
    }

    /**
     * 审核通过店铺入驻申请
     * @param id 店铺 ID
     * @return Result<String> 包含审核结果的返回信息
     */
    @PostMapping("/approve/{id}")
    public Result<String> approveShop(@PathVariable Long id) {
        Shop shop = shopMapper.selectById(id);
        if (shop == null) return Result.error("店铺不存在");
        shop.setStatus(1);
        shopMapper.updateById(shop);
        return Result.success("审核已通过，该店铺已可以正常营业");
    }

    /**
     * 驳回店铺入驻申请
     * @param id 店铺 ID
     * @return Result<String> 包含审核结果的返回信息
     */
    @PostMapping("/reject/{id}")
    public Result<String> rejectShop(@PathVariable Long id) {
        Shop shop = shopMapper.selectById(id);
        if (shop == null) return Result.error("店铺不存在");
        shop.setStatus(2);
        shopMapper.updateById(shop);
        return Result.success("已驳回该店铺的入驻申请");
    }
}