package org.example.sport_app;

import org.example.sport_app.DTO.Response.ExerciseDto;
import org.example.sport_app.Entity.Exercise;
import org.example.sport_app.Enum.Muscle;
import org.example.sport_app.Mapper.ExerciseMapper;
import org.mapstruct.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
@EnableScheduling
public class SportAppApplication {


    public static void main(String[] args) {
        SpringApplication.run(SportAppApplication.class, args);



    }


}
