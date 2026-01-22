package com.demo.mapper;

import com.demo.entity.TrainSchedule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface TrainScheduleMapper {
    TrainSchedule selectById(Long scheduleId);
    List<TrainSchedule> selectByTrainId(Long trainId);
    int insert(TrainSchedule schedule);
    int update(TrainSchedule schedule);
    int delete(Long scheduleId);
}
