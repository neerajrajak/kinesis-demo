package com.kinesis.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.kinesis.KinesisClient;
import software.amazon.awssdk.services.kinesis.model.CreateStreamRequest;
import software.amazon.awssdk.services.kinesis.model.DescribeStreamRequest;

@Component
public class StreamInitializer {

    private final KinesisClient kinesisClient;
    private final String streamName;

    public StreamInitializer(KinesisClient kinesisClient, @Value("${aws.stream-name}") String streamName) {
        this.kinesisClient = kinesisClient;
        this.streamName = streamName;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initStream() {
        try {
            kinesisClient.describeStream(DescribeStreamRequest.builder().streamName(streamName).build());
        } catch (Exception e) {
            // Stream doesn't exist, create it with 1 shard
            kinesisClient.createStream(CreateStreamRequest.builder()
                    .streamName(streamName)
                    .shardCount(1)
                    .build());
            System.out.println("Created Kinesis stream: " + streamName);
        }
    }
}
