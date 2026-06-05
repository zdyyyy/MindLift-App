package com.mindlift;

import com.mindlift.config.MindliftProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MindliftProperties.class)
public class MindLiftApplication {

    public static void main(String[] args) {
        SpringApplication.run(MindLiftApplication.class, args);
    }
}
