package com.demo.service;

import com.demo.document.TrainDocument;
import com.demo.entity.Train;
import com.demo.mapper.TrainMapper;
import com.demo.repository.TrainElasticsearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据同步服务 - 将MySQL中的车次数据同步到Elasticsearch
 */
@Service
public class DataSyncService implements CommandLineRunner {

    @Autowired
    private TrainMapper trainMapper;

    @Autowired
    private TrainElasticsearchRepository trainElasticsearchRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    /**
     * 应用启动时自动执行数据同步
     */
    @Override
    public void run(String... args) throws Exception {
        System.out.println("开始同步车次数据到Elasticsearch...");
        rebuildIndex();
        System.out.println("车次数据同步完成！");
    }

    /**
     * 重建索引 - 删除旧索引，创建新索引，并同步数据
     */
    public void rebuildIndex() {
        try {
            // 获取索引操作对象
            IndexOperations indexOps = elasticsearchOperations.indexOps(TrainDocument.class);

            // 删除旧索引（如果存在）
            if (indexOps.exists()) {
                indexOps.delete();
                System.out.println("已删除旧的 trains 索引");
            }

            // 创建新索引
            indexOps.create();
            System.out.println("已创建新的 trains 索引");

            // 创建映射
            indexOps.putMapping(indexOps.createMapping());
            System.out.println("已创建索引映射");

            // 同步数据
            syncTrainData();
        } catch (Exception e) {
            System.err.println("重建索引失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 同步所有车次数据到Elasticsearch
     */
    public void syncTrainData() {
        try {
            // 从MySQL获取所有车次数据
            List<Train> trains = trainMapper.selectAll();

            if (trains == null || trains.isEmpty()) {
                System.out.println("没有车次数据需要同步");
                return;
            }

            // 转换为TrainDocument并保存到Elasticsearch
            List<TrainDocument> trainDocuments = trains.stream()
                    .map(TrainDocument::fromTrain)
                    .collect(Collectors.toList());

            trainElasticsearchRepository.saveAll(trainDocuments);

            System.out.println("成功同步 " + trainDocuments.size() + " 条车次数据到Elasticsearch");
        } catch (Exception e) {
            System.err.println("同步车次数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 同步单个车次数据到Elasticsearch
     */
    public void syncSingleTrain(Long trainId) {
        try {
            Train train = trainMapper.selectById(trainId);
            if (train != null) {
                TrainDocument trainDoc = TrainDocument.fromTrain(train);
                trainElasticsearchRepository.save(trainDoc);
                System.out.println("成功同步车次 " + train.getTrainNumber() + " 到Elasticsearch");
            }
        } catch (Exception e) {
            System.err.println("同步单个车次数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 从Elasticsearch删除车次数据
     */
    public void deleteTrainFromEs(Long trainId) {
        try {
            trainElasticsearchRepository.deleteById(trainId);
            System.out.println("成功从Elasticsearch删除车次 ID: " + trainId);
        } catch (Exception e) {
            System.err.println("从Elasticsearch删除车次失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 清空Elasticsearch中的所有车次数据
     */
    public void clearAllTrainData() {
        try {
            trainElasticsearchRepository.deleteAll();
            System.out.println("已清空Elasticsearch中的所有车次数据");
        } catch (Exception e) {
            System.err.println("清空Elasticsearch数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
