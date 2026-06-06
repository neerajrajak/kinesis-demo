package com.kinesis.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KinesisDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(KinesisDemoApplication.class, args);
	}

}
