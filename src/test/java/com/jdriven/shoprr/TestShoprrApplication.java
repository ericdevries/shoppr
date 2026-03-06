package com.jdriven.shoprr;

import org.springframework.boot.SpringApplication;

public class TestShoprrApplication {

  static void main(String[] args) {
    SpringApplication.from(ShoprrApplication::main).with(TestcontainersConfiguration.class)
        .run(args);
  }

}
