package com.hhh.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hhh.mall.common.Result;
import com.hhh.mall.entity.Order;
import com.hhh.mall.entity.Product;
import com.hhh.mall.mapper.OrderMapper;
import com.hhh.mall.mapper.ProductMapper;
import com.hhh.mall.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 后台管理控制器
 * 提供管理员的统计数据和系统管理功能
 */
@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 获取后台统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> data = new HashMap<>();

        // ==================== 1. 基础总数统计 ====================
        long userCount = userMapper.selectCount(null);
        long productCount = productMapper.selectCount(null);
        long orderCount = orderMapper.selectCount(null);

        // 计算平台真实总销售额（仅统计已支付、已发货、已完成的订单，即 status >= 1）
        QueryWrapper<Order> paidOrderQuery = new QueryWrapper<>();
        paidOrderQuery.ge("status", 1);
        List<Order> allPaidOrders = orderMapper.selectList(paidOrderQuery);
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (Order order : allPaidOrders) {
            if (order.getTotalAmount() != null) {
                totalRevenue = totalRevenue.add(order.getTotalAmount());
            }
        }

        data.put("userCount", userCount);
        data.put("productCount", productCount);
        data.put("orderCount", orderCount);
        data.put("totalRevenue", totalRevenue);


        // ==================== 2. 近7天销售额趋势折线图数据 ====================
        List<String> dateList = new ArrayList<>();
        // 使用 LinkedHashMap 保证遍历顺序和插入顺序一致（按时间从前往后）
        Map<String, BigDecimal> dailySalesMap = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        // 初始化近7天的日期为 Key，默认销售额为 0
        for (int i = 6; i >= 0; i--) {
            String dateStr = today.minusDays(i).format(DateTimeFormatter.ofPattern("MM-dd"));
            dateList.add(dateStr);
            dailySalesMap.put(dateStr, BigDecimal.ZERO);
        }

        // 查询近7天的有效订单（状态大于等于1）
        LocalDateTime startDate = today.minusDays(6).atStartOfDay();
        QueryWrapper<Order> recentOrderQuery = new QueryWrapper<>();
        recentOrderQuery.ge("create_time", startDate).ge("status", 1);
        List<Order> recentOrders = orderMapper.selectList(recentOrderQuery);

        // 累加计算每天的销售总额
        for (Order order : recentOrders) {
            if (order.getCreateTime() != null) {
                String dateStr = order.getCreateTime().format(DateTimeFormatter.ofPattern("MM-dd"));
                // 只有落在近7天内的数据才累加
                if (dailySalesMap.containsKey(dateStr) && order.getTotalAmount() != null) {
                    dailySalesMap.put(dateStr, dailySalesMap.get(dateStr).add(order.getTotalAmount()));
                }
            }
        }

        // 提取 Map 中的数值作为折线图的 Y 轴数据
        List<BigDecimal> salesData = new ArrayList<>(dailySalesMap.values());
        data.put("dateList", dateList);
        data.put("salesData", salesData);


        // ==================== 3. 商品分类占比饼图数据 ====================
        // 使用 selectMaps 直接执行 SQL: SELECT category, COUNT(id) as count FROM product GROUP BY category
        QueryWrapper<Product> categoryQuery = new QueryWrapper<>();
        categoryQuery.select("category", "COUNT(id) as count").groupBy("category");
        List<Map<String, Object>> categoryCounts = productMapper.selectMaps(categoryQuery);

        List<Map<String, Object>> pieData = new ArrayList<>();
        for (Map<String, Object> map : categoryCounts) {
            String category = (String) map.get("category");
            if (category == null || category.trim().isEmpty()) {
                category = "未分类商品";
            }

            // 数据库 COUNT() 返回的类型通常是 Long，用 Number 统一接收转型
            Long count = ((Number) map.get("count")).longValue();

            Map<String, Object> pieItem = new HashMap<>();
            pieItem.put("name", category);
            pieItem.put("value", count);
            pieData.add(pieItem);
        }

        // 如果数据库没有商品，防止饼图完全没东西而报错
        if (pieData.isEmpty()) {
            pieData.add(Map.of("name", "暂无商品", "value", 0));
        }

        data.put("pieData", pieData);

        return Result.success(data);
    }
}