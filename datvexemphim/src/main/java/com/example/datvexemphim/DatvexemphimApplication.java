package com.example.datvexemphim;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Thêm dòng này

@SpringBootApplication
@EnableScheduling
public class DatvexemphimApplication {

	public static void main(String[] args) {
		// --- DÒNG TEST ---
		System.out.println("--------------------------------------------------");
		System.out.println("MA BAM MOI: " + new BCryptPasswordEncoder().encode("123456"));
		System.out.println("hello world");
		// -----------------

		SpringApplication.run(DatvexemphimApplication.class, args);
	}
}