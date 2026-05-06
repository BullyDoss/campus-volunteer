package com.campus.volunteer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("校园志愿时长管理系统 API")
                        .description("校园志愿者活动管理、报名、签到签退、时长统计接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Campus Volunteer Team")));
    }
}