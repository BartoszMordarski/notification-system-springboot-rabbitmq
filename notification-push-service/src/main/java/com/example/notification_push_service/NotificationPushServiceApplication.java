package com.example.notification_push_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class NotificationPushServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationPushServiceApplication.class, args);
	}

}
