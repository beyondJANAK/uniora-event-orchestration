package com.uniora.objectstorage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.uniora.shared_library", "com.uniora.objectstorage"})
public class ObjectStorageApplication {
    public static void main(String[] args) {
        SpringApplication.run(ObjectStorageApplication.class, args);
    }
}
