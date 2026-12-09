package com.example.Hiring.Project;

import com.example.Hiring.Project.config.CvProperties;
import com.example.Hiring.Project.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableConfigurationProperties({JwtProperties.class, CvProperties.class})
public class HiringProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(HiringProjectApplication.class, args);
	}

}
