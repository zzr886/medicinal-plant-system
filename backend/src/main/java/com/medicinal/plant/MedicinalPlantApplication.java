package com.medicinal.plant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.medicinal.plant.mapper")
public class MedicinalPlantApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicinalPlantApplication.class, args);
    }
}
