package com.demo.mapper;

import com.demo.entity.Train;
import com.demo.dto.TicketQueryRequest;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface TrainMapper {
    Train selectById(Long trainId);
    Train selectByTrainNumber(String trainNumber);
    List<Train> selectAll();
    List<Train> selectByQuery(TicketQueryRequest request);
    int insert(Train train);
    int update(Train train);
    int delete(Long trainId);
}
