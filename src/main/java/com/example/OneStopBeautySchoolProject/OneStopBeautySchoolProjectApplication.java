package com.example.OneStopBeautySchoolProject;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
@EnableEncryptableProperties
@org.springframework.scheduling.annotation.EnableScheduling
public class OneStopBeautySchoolProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(OneStopBeautySchoolProjectApplication.class, args);
	}
		
}
