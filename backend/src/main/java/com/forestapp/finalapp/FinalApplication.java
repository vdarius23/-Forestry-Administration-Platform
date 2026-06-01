package com.forestapp.finalapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
    scanBasePackages = {
      "com.forestapp.config",
      "com.forestapp.controller",
      "com.forestapp.dto",
      "com.forestapp.entity",
      "com.forestapp.enums",
      "com.forestapp.exception",
      "com.forestapp.mapper",
      "com.forestapp.repository",
      "com.forestapp.security",
      "com.forestapp.service",
      "com.forestapp.assignment3",
      "com.forestapp.finalapp"
    })
@EntityScan(basePackages = {"com.forestapp.entity"})
@EnableJpaRepositories(basePackages = {"com.forestapp.repository"})
public class FinalApplication {

  public static void main(String[] args) {
    SpringApplication.run(FinalApplication.class, args);
  }
}
