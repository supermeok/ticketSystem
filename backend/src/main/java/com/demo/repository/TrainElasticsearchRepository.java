package com.demo.repository;

import com.demo.document.TrainDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Elasticsearch车次Repository
 */
@Repository
public interface TrainElasticsearchRepository extends ElasticsearchRepository<TrainDocument, Long> {

    /**
     * 根据出发站和到达站查询
     */
    List<TrainDocument> findByDepartureStationAndArrivalStation(String departureStation, String arrivalStation);

    /**
     * 根据出发站、到达站和车次类型查询
     */
    List<TrainDocument> findByDepartureStationAndArrivalStationAndTrainType(
            String departureStation, String arrivalStation, String trainType);

    /**
     * 根据出发站、到达站和出发时间范围查询
     */
    List<TrainDocument> findByDepartureStationAndArrivalStationAndDepartureTimeBetween(
            String departureStation, String arrivalStation, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据车次类型查询
     */
    List<TrainDocument> findByTrainType(String trainType);
}
