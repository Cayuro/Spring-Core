package config;

import facade.ApplicationFacade;
import models.Trainee;
import models.Trainer;
import models.Training;
import models.TrainingType;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationContextTest {

    @Test
    void loadsSeedDataIntoSeparateStorageBeans() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(ApplicationConfig.class)) {
            Map<?, ?> trainees = context.getBean("traineeStorage", Map.class);
            Map<?, ?> trainers = context.getBean("trainerStorage", Map.class);
            Map<?, ?> trainings = context.getBean("trainingStorage", Map.class);

            assertEquals(3, trainees.size());
            assertEquals(2, trainers.size());
            assertEquals(2, trainings.size());
            assertInstanceOf(Trainee.class, trainees.get(1));
            assertInstanceOf(Trainer.class, trainers.get(1));
            assertInstanceOf(Training.class, trainings.get(1));
            assertNotSame(trainees, trainers);
            assertNotSame(trainers, trainings);
        }
    }

    @Test
    void usernamesAreUniqueAcrossTraineesAndTrainers() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(ApplicationConfig.class)) {
            ApplicationFacade facade = context.getBean(ApplicationFacade.class);

            Trainee trainee = new Trainee();
            trainee.setFirstName("Alex");
            trainee.setLastName("Johnson");
            Trainer trainer = new Trainer();
            trainer.setFirstName("Alex");
            trainer.setLastName("Johnson");
            trainer.setSpecialization(TrainingType.YOGA); // specialization is required for trainer creation

            // seed data already has Alex.Johnson (trainee) and Alex.Johnson1 (trainer)
            assertEquals("Alex.Johnson2", facade.createTrainee(trainee).getUserName());
            assertEquals("Alex.Johnson3", facade.createTrainer(trainer).getUserName());
            assertEquals(10, trainee.getPassword().length());
        }
    }

    @Test
    void mainRunsWithoutErrors() {
        assertDoesNotThrow(() -> Application.main(new String[0]));
    }
}