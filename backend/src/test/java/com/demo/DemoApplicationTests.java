package com.demo;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.InfoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

@SpringBootTest
class DemoApplicationTests {
    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Test
    void testConnection() {
        InfoResponse info = null;
        try {
            info = elasticsearchClient.info();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("✅ Cluster name: " + info.clusterName());
        System.out.println("✅ ES version: " + info.version().number());
    }

}
