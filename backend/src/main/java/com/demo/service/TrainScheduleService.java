package com.demo.service;

import com.demo.entity.TrainSchedule;
import com.demo.mapper.TrainScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainScheduleService {

    @Autowired
    private TrainScheduleMapper trainScheduleMapper;

    public TrainSchedule getById(Long scheduleId) {
        return trainScheduleMapper.selectById(scheduleId);
    }

    public List<TrainSchedule> getByTrainId(Long trainId) {
        return trainScheduleMapper.selectByTrainId(trainId);
    }

    public TrainSchedule createSchedule(TrainSchedule schedule) {
        trainScheduleMapper.insert(schedule);
        return schedule;
    }

    public TrainSchedule updateSchedule(TrainSchedule schedule) {
        trainScheduleMapper.update(schedule);
        return trainScheduleMapper.selectById(schedule.getScheduleId());
    }

    public void deleteSchedule(Long scheduleId) {
        trainScheduleMapper.delete(scheduleId);
    }
}
