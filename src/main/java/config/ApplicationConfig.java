package config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.io.ResourceLoader;

import models.Trainee;
import models.Trainer;
import models.Training;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@ComponentScan(basePackages = {"dao", "services", "facade"})
@PropertySource("classpath:application.properties")
public class ApplicationConfig {
    
    // resolve the placeholder ${} from application.properties
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public Map<Integer, Trainee> traineeStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public Map<Integer, Trainer> trainerStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public Map<Integer, Training> trainingStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public static StorageInitializer storageInitializer(
                            ResourceLoader resourceLoader,
                            @Value ("${storage.trainees}") String traineesFile,
                            @Value ("${storage.trainers}") String trainersFile,
                            @Value ("${storage.trainings}") String trainingsFile
                            ) {
        return new StorageInitializer(resourceLoader, traineesFile, trainersFile, trainingsFile);
    }
}