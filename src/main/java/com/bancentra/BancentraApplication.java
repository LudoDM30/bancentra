package com.bancentra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BancentraApplication {

	public static void main(String[] args) {
		SpringApplication.run(BancentraApplication.class, args);
	}

}
