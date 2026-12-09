package com.axsos.faheem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FaheemApplication {

	public static void main(String[] args) {
		SpringApplication.run(FaheemApplication.class, args);
	}

}
