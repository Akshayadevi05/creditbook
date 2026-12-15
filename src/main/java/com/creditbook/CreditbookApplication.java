package com.creditbook;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@EnableScheduling
public class CreditbookApplication {
	public static void main(String[] args) {
		SpringApplication.run(CreditbookApplication.class, args);
	}
}