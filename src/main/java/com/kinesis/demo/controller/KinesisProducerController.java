package com.kinesis.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.kinesis.demo.service.KinesisProducerService;

import java.util.UUID;

@RestController
public class KinesisProducerController {

    private final KinesisProducerService producerService;

    public KinesisProducerController(KinesisProducerService producerService) {
        this.producerService = producerService;
    }

    // Endpoint: http://localhost:8080/send?message=YourTextHere
    @GetMapping("/send")
    public ResponseEntity<String> sendMessage(@RequestParam("message") String message) {
        // Generate a random partition key to distribute data across shards
        String partitionKey = UUID.randomUUID().toString();

        // Push message to the producer service
        producerService.sendData(message, partitionKey);

        return ResponseEntity.ok("Successfully sent message to Kinesis: " + message);
    }
}

