package com.example.notification_email_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class NotificationEmailServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationEmailServiceApplication.class, args);
	}

}
