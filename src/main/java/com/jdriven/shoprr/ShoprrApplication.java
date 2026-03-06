package com.jdriven.shoprr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ShoprrApplication {

  static void main(String[] args) {
    SpringApplication.run(ShoprrApplication.class, args);
  }

}



