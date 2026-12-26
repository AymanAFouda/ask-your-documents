package com.aymanfouda.askyourdocuments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AskYourDocumentsApplication {

	public static void main(String[] args) {
		SpringApplication.run(AskYourDocumentsApplication.class, args);
	}
	
}