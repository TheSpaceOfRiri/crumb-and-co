package com.crumbandco;

import com.crumbandco.config.BusinessProperties;
import com.crumbandco.config.LlmProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({BusinessProperties.class, LlmProperties.class})
public class CrumbCoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrumbCoApplication.class, args);
    }
}
