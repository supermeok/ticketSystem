package com.demo.service;

import com.demo.document.TrainDocument;
import com.demo.dto.TicketQueryRequest;
import com.demo.entity.Train;
import com.demo.mapper.TrainMapper;
import com.demo.repository.TrainElasticsearchRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class TrainService {

    @Autowired
    private TrainMapper trainMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TrainElasticsearchRepository trainElasticsearchRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    private static final String TRAIN_CACHE_PREFIX = "train:query:";
    private static final long CACHE_EXPIRE_SECONDS = 30; // 30秒缓存

    private final ObjectMapper objectMapper;

    public TrainService() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * 查询车票 - 使用Elasticsearch + Redis缓存（30秒）
     */
    public List<Train> searchTickets(TicketQueryRequest request) {
        String cacheKey = generateCacheKey(request);

        // 尝试从Redis获取缓存
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            System.out.println("从Redis缓存获取数据: " + cacheKey);
            return (List<Train>) cached;
        }

        // 从Elasticsearch查询
        System.out.println("从Elasticsearch查询数据: " + cacheKey);
        List<Train> trains = searchFromElasticsearch(request);

        // 存入Redis缓存，30秒过期
        redisTemplate.opsForValue().set(cacheKey, trains, CACHE_EXPIRE_SECONDS, TimeUnit.SECONDS);

        return trains;
    }

    /**
     * 使用Elasticsearch进行车票查询
     */
    private List<Train> searchFromElasticsearch(TicketQueryRequest request) {
        // 构建查询条件
        Criteria criteria = new Criteria();

        // 出发站条件
        if (request.getDepartureStation() != null && !request.getDepartureStation().isEmpty()) {
            criteria = criteria.and(new Criteria("departureStation").matches(request.getDepartureStation()));
        }

        // 到达站条件
        if (request.getArrivalStation() != null && !request.getArrivalStation().isEmpty()) {
            criteria = criteria.and(new Criteria("arrivalStation").matches(request.getArrivalStation()));
        }

        // 车次类型条件
        if (request.getTrainType() != null && !request.getTrainType().isEmpty()) {
            criteria = criteria.and(new Criteria("trainType").is(request.getTrainType()));
        }

        // 出发日期条件（当天的00:00:00到23:59:59）
        if (request.getDepartureDate() != null) {
            LocalDate date = request.getDepartureDate().toLocalDate();
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
            criteria = criteria.and(new Criteria("departureTime").between(startOfDay, endOfDay));
        }

        // 构建查询
        CriteriaQuery query = new CriteriaQuery(criteria);

        // 执行查询
        SearchHits<TrainDocument> searchHits = elasticsearchOperations.search(query, TrainDocument.class);

        // 转换为Train实体列表
        return searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(TrainDocument::toTrain)
                .collect(Collectors.toList());
    }

    /**
     * 生成缓存key
     */
    private String generateCacheKey(TicketQueryRequest request) {
        StringBuilder key = new StringBuilder(TRAIN_CACHE_PREFIX);
        if (request.getDepartureStation() != null) {
            key.append("from:").append(request.getDepartureStation()).append(":");
        }
        if (request.getArrivalStation() != null) {
            key.append("to:").append(request.getArrivalStation()).append(":");
        }
        if (request.getDepartureDate() != null) {
            key.append("date:").append(request.getDepartureDate()).append(":");
        }
        if (request.getTrainType() != null) {
            key.append("type:").append(request.getTrainType());
        }
        return key.toString();
    }

    public Train getTrainById(Long trainId) {
        return trainMapper.selectById(trainId);
    }

    public Train getTrainByNumber(String trainNumber) {
        return trainMapper.selectByTrainNumber(trainNumber);
    }

    public List<Train> getAllTrains() {
        return trainMapper.selectAll();
    }

    public Train createTrain(Train train) {
        // 保存到MySQL
        trainMapper.insert(train);

        // 同步到Elasticsearch
        try {
            TrainDocument trainDoc = TrainDocument.fromTrain(train);
            trainElasticsearchRepository.save(trainDoc);
            System.out.println("车次已同步到Elasticsearch: " + train.getTrainNumber());
        } catch (Exception e) {
            System.err.println("同步到Elasticsearch失败: " + e.getMessage());
        }

        return train;
    }

    public Train updateTrain(Train train) {
        // 更新MySQL
        trainMapper.update(train);
        Train updatedTrain = trainMapper.selectById(train.getTrainId());

        // 同步到Elasticsearch
        try {
            TrainDocument trainDoc = TrainDocument.fromTrain(updatedTrain);
            trainElasticsearchRepository.save(trainDoc);
            System.out.println("车次更新已同步到Elasticsearch: " + updatedTrain.getTrainNumber());
        } catch (Exception e) {
            System.err.println("同步到Elasticsearch失败: " + e.getMessage());
        }

        return updatedTrain;
    }

    public void deleteTrain(Long trainId) {
        // 从MySQL删除
        trainMapper.delete(trainId);

        // 从Elasticsearch删除
        try {
            trainElasticsearchRepository.deleteById(trainId);
            System.out.println("车次已从Elasticsearch删除，ID: " + trainId);
        } catch (Exception e) {
            System.err.println("从Elasticsearch删除失败: " + e.getMessage());
        }
    }
}
