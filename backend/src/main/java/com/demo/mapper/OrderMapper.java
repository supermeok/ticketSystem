package com.demo.mapper;

import com.demo.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface OrderMapper {
    Order selectById(Long orderId);
    List<Order> selectByUserId(Long userId);
    int insert(Order order);
    int update(Order order);
    int delete(Long orderId);
}
