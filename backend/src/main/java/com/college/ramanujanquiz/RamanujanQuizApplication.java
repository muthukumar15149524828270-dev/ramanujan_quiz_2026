package com.college.ramanujanquiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RamanujanQuizApplication {
    public static void main(String[] args) {
        SpringApplication.run(RamanujanQuizApplication.class, args);
    }
}
