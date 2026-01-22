package com.demo.mapper;

import com.demo.entity.Station;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface StationMapper {
    Station selectById(Long stationId);
    List<Station> selectAll();
    int insert(Station station);
    int update(Station station);
    int delete(Long stationId);
}
