package config;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import models.Trainee;
import models.Trainer;
import models.Training;
import models.TrainingType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;


public class StorageInitializer implements BeanPostProcessor {
    private static final Logger LOGGER = LoggerFactory.getLogger(StorageInitializer.class.getName());

    private final ResourceLoader resourceLoader;
    private final String traineesFile;
    private final String trainersFile;
    private final String trainingsFile;
    
    public StorageInitializer(ResourceLoader resourceLoader,
        String traineesFile,
        String trainersFile,
        String trainingsFile) {
            this.traineesFile = traineesFile;
            this.trainersFile = trainersFile;
            this.trainingsFile = trainingsFile;
            this.resourceLoader = resourceLoader;
        }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        switch (beanName) {
            case "traineeStorage":
                loadTrainees(castStorage(bean));
                break;
            case "trainerStorage":
                loadTrainers(castStorage(bean));
                break;
            case "trainingStorage":
                loadTrainings(castStorage(bean));
                break;
            default:
                break;
        }
        return bean;
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Object> castStorage(Object bean) {
        return (Map<Integer, Object>) bean;
    }

    private void loadTrainees(Map<Integer, Object> storage) {
        readLines(traineesFile, fields -> {
            Trainee trainee = new Trainee();
            trainee.setUserId(Integer.parseInt(fields[0]));
            trainee.setFirstName(fields[1]);
            trainee.setLastName(fields[2]);
            trainee.setUserName(fields[3]);
            trainee.setPassword(fields[4]);
            trainee.setActive(Boolean.parseBoolean(fields[5]));
            trainee.setDateOfBirth(LocalDate.parse(fields[6]));
            trainee.setAddress(fields[7]);
            storage.put(trainee.getUserId(), trainee);
        });
        LOGGER.info("Loaded Trainees");
    }

    private void loadTrainers(Map<Integer, Object> storage) {
        readLines(trainersFile, fields -> {
            Trainer trainer = new Trainer();
            trainer.setUserId(Integer.parseInt(fields[0]));
            trainer.setFirstName(fields[1]);
            trainer.setLastName(fields[2]);
            trainer.setUserName(fields[3]);
            trainer.setPassword(fields[4]);
            trainer.setActive(Boolean.parseBoolean(fields[5]));
            trainer.setSpecialization(TrainingType.valueOf(fields[6]));
            storage.put(trainer.getUserId(), trainer);
        });
        LOGGER.info("Loaded Trainers");
    }

    private void loadTrainings(Map<Integer, Object> storage) {
        readLines(trainingsFile, fields -> {
            Training training = new Training();
            training.setTrainingId(Integer.parseInt(fields[0]));
            training.setTraineeId(Integer.parseInt(fields[1]));
            training.setTrainerId(Integer.parseInt(fields[2]));
            training.setTrainingName(fields[3]);
            training.setTrainingType(TrainingType.valueOf(fields[4]));
            training.setTrainingDate(LocalDate.parse(fields[5]));
            training.setTrainingDuration(Integer.parseInt(fields[6]));
            storage.put(training.getTrainingId(), training);
        });
        LOGGER.info("Loaded Trainings");
    }

    private void readLines(String location, LineConsumer consumer) {
        Resource resource = resourceLoader.getResource(location);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty() && !line.trim().startsWith("#")) {
                    consumer.accept(line.split("\\|", -1));
                }
            }
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Could not load storage data from " + location, exception);
        }
    }

    @FunctionalInterface
    private interface LineConsumer {
        void accept(String[] fields);
    }
}
