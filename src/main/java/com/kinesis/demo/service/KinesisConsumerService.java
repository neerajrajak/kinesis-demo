package com.kinesis.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.kinesis.KinesisClient;
import software.amazon.awssdk.services.kinesis.model.*;
import software.amazon.awssdk.services.kinesis.model.Record;

import java.util.List;

@Service
public class KinesisConsumerService {

    private final KinesisClient kinesisClient;
    private final String streamName;
    private String shardIterator;

    public KinesisConsumerService(KinesisClient kinesisClient, @Value("${aws.stream-name}") String streamName) {
        this.kinesisClient = kinesisClient;
        this.streamName = streamName;
    }

    @Scheduled(fixedDelay = 2000) // Poll every 2 seconds
    public void consumeData() {
        try {
            if (shardIterator == null) {
                // Get Shards
                ListShardsResponse shardsResponse = kinesisClient.listShards(ListShardsRequest.builder().streamName(streamName).build());
                if (shardsResponse.shards().isEmpty()) return;

                String shardId = shardsResponse.shards().get(0).shardId();

                // Get Shard Iterator
                GetShardIteratorResponse iteratorResponse = kinesisClient.getShardIterator(GetShardIteratorRequest.builder()
                        .streamName(streamName)
                        .shardId(shardId)
                        .shardIteratorType(ShardIteratorType.TRIM_HORIZON)
                        .build());
                shardIterator = iteratorResponse.shardIterator();
            }

            // Fetch Records
            GetRecordsResponse recordsResponse = kinesisClient.getRecords(GetRecordsRequest.builder().shardIterator(shardIterator).build());
            for (Record record : recordsResponse.records()) {
                System.out.println("Received message: " + record.data().asUtf8String());
            }

            // Move pointer forward
            shardIterator = recordsResponse.nextShardIterator();
        } catch (Exception e) {
            System.err.println("[Consumer Error] Something went wrong in polling thread: " + e.getMessage());
            e.printStackTrace();
            shardIterator = null; // Reset iterator on failure to force a fresh lookup next loop
        }
    }
}

