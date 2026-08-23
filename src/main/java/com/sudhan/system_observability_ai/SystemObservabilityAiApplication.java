package com.sudhan.system_observability_ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Enables background periodic tasks
public class SystemObservabilityAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(SystemObservabilityAiApplication.class, args);
	}

}
