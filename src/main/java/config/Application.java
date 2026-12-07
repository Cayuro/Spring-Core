package config;

import dao.TrainingSearchCriteria;
import facade.ApplicationFacade;
import models.Trainee;
import models.Trainer;
import models.TrainingType;
import models.User;
import services.Credentials;
import services.NewTrainingRequest;
import services.TraineeService;
import services.TrainerService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

public final class Application {
    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);

    private Application() {
    }

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(ApplicationConfig.class)) {
            TrainerService trainerService = context.getBean(TrainerService.class);
            TraineeService traineeService = context.getBean(TraineeService.class);
            if (!trainerService.selectAllTrainers().isEmpty() || !traineeService.selectAllTrainees().isEmpty()) {
                LOGGER.info("Database already contains users (trainers={}, trainees={}). Skipping demo seed.",
                        trainerService.selectAllTrainers().size(), traineeService.selectAllTrainees().size());
                return;
            }

            ApplicationFacade facade = context.getBean(ApplicationFacade.class);

            Trainer trainer = facade.createTrainer(newTrainer("Morgan", "Lee", "STRENGTH"));
            Trainee trainee = facade.createTrainee(newTrainee("Alex", "Johnson"));
            LOGGER.info("Demo users -> trainer={}, trainee={}",
                    trainer.getUser().getUserName(), trainee.getUser().getUserName());

            Credentials trainerCredentials =
                    new Credentials(trainer.getUser().getUserName(), trainer.getUser().getPassword());
            Credentials traineeCredentials =
                    new Credentials(trainee.getUser().getUserName(), trainee.getUser().getPassword());

            facade.addTraining(trainerCredentials, new NewTrainingRequest(
                    trainee.getUser().getUserName(), "Strength Basics", "STRENGTH", LocalDate.now(), 60));
            int total = facade.getTraineeTrainings(traineeCredentials, trainee.getUser().getUserName(),
                    new TrainingSearchCriteria(null, null, null, null)).size();
            LOGGER.info("Trainings of {}: {}", trainee.getUser().getUserName(), total);
        }
    }

    private static Trainee newTrainee(String firstName, String lastName) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        return trainee;
    }

    private static Trainer newTrainer(String firstName, String lastName, String specialization) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(new TrainingType(specialization));
        return trainer;
    }
}
