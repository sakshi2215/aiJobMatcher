package com.sakshi.aijobmatcher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AijobmatcherApplication {

	public static void main(String[] args) {
		SpringApplication.run(AijobmatcherApplication.class, args);
	}

}
