package com.olivia.demotest2.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI(){
        return new OpenAPI()
                .info(new Info()
                        .title("同频")
                        .version("1.0")
                        .description("同频 接口文档"))
                .addSecurityItem(new SecurityRequirement().addList("TokenAuth")) // 绑定安全方案
                .components(new Components()
                        .addSecuritySchemes("TokenAuth",
                                new SecurityScheme()
                                        .name("token")  // 这里的 name 就是请求头的字段
                                        .type(SecurityScheme.Type.APIKEY) // 这里使用 APIKEY 类型
                                        .in(SecurityScheme.In.HEADER) // 让 Swagger 把 token 放到 Header
                        ));
    }

//    @Bean
//    public GroupedOpenApi userApi(){
//        return GroupedOpenApi.builder()
//                .group("UserAPI")
//                .pathsToMatch("/api/user/**")
//                .build();
//    }
//
//    @Bean
//    public GroupedOpenApi productApi(){
//        return GroupedOpenApi.builder()
//                .group("ProductAPI")
//                .pathsToMatch("/product/**")
//                .build();
//    }
}
