package com.hhh.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hhh.mall.entity.Product;

public interface ProductService extends IService<Product> {

    boolean updateProduct(Product product);
}