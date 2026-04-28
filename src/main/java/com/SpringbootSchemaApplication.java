package com;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.nio.charset.Charset;

@SpringBootApplication
@MapperScan(basePackages = {"com.dao"})
@EnableScheduling
public class SpringbootSchemaApplication extends SpringBootServletInitializer{

	public static void main(String[] args) {
		if (!"UTF-8".equalsIgnoreCase(Charset.defaultCharset().name())) {
			System.setProperty("file.encoding", "UTF-8");
		}
		SpringApplication.run(SpringbootSchemaApplication.class, args);
	}
	
	@Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder applicationBuilder) {
        return applicationBuilder.sources(SpringbootSchemaApplication.class);
    }
}
