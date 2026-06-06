package com.kinesis.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kinesis.KinesisClient;
import software.amazon.awssdk.services.kinesis.model.PutRecordRequest;

@Service
public class KinesisProducerService {

    private final KinesisClient kinesisClient;
    private final String streamName;

    public KinesisProducerService(KinesisClient kinesisClient, @Value("${aws.stream-name}") String streamName) {
        this.kinesisClient = kinesisClient;
        this.streamName = streamName;
    }

    public void sendData(String message, String partitionKey) {
        PutRecordRequest request = PutRecordRequest.builder()
                .streamName(streamName)
                .partitionKey(partitionKey)
                .data(SdkBytes.fromUtf8String(message))
                .build();

        kinesisClient.putRecord(request);
    }
}

