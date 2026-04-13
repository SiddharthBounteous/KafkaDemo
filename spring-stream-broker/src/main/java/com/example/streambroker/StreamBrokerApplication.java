package com.example.streambroker;

import com.example.streambroker.config.BrokerProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(BrokerProperties.class)
public class StreamBrokerApplication {

    public static void main(String[] args) {
        SpringApplication.run(StreamBrokerApplication.class, args);
    }
}
