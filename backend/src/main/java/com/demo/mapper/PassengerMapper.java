package com.demo.mapper;

import com.demo.entity.Passenger;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface PassengerMapper {
    Passenger selectById(Long id);
    List<Passenger> selectByUserId(Long userId);
    int insert(Passenger passenger);
    int update(Passenger passenger);
    int delete(Long id);
}
