package com.decliquiz.decliquiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DecliquizApplication {

	public static void main(String[] args) {
		SpringApplication.run(DecliquizApplication.class, args);
	}

}
