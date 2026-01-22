package com.demo.controller;

import com.demo.common.Result;
import com.demo.dto.TicketQueryRequest;
import com.demo.entity.Train;
import com.demo.entity.TrainSchedule;
import com.demo.service.TrainScheduleService;
import com.demo.service.TrainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketQueryController {

    @Autowired
    private TrainService trainService;

    @Autowired
    private TrainScheduleService trainScheduleService;

    /**
     * 查询车票 - 带Redis缓存（30秒）
     */
    @PostMapping("/query")
    public Result<List<Train>> searchTickets(@RequestBody TicketQueryRequest request) {
        try {
            List<Train> trains = trainService.searchTickets(request);
            return Result.success(trains);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取列车时刻表
     */
    @GetMapping("/schedule")
    public Result<List<TrainSchedule>> getTrainSchedule(@RequestParam Long trainId) {
        try {
            List<TrainSchedule> schedule = trainScheduleService.getByTrainId(trainId);
            return Result.success(schedule);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
