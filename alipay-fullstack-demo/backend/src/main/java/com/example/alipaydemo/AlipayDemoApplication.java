package com.example.alipaydemo;

import com.example.alipaydemo.config.AlipayProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AlipayProperties.class)
public class AlipayDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlipayDemoApplication.class, args);
    }
}
