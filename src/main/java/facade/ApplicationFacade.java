package facade;

import models.Trainee;
import models.Trainer;
import models.Training;
import services.TraineeService;
import services.TrainerService;
import services.TrainingService;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ApplicationFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public ApplicationFacade(TraineeService traineeService,
                             TrainerService trainerService,
                             TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    // Trainee methods CRUD
    public Trainee createTrainee(Trainee trainee) {
        return traineeService.createTrainee(trainee);
    }

    public Trainee updateTrainee(Trainee trainee) {
        return traineeService.updateTrainee(trainee);
    }

    public boolean deleteTrainee(int traineeId) {
        return traineeService.deleteTrainee(traineeId);
    }

    public Trainee selectTrainee(int traineeId) {
        return traineeService.selectTrainee(traineeId);
    }

    // Trainer methods CRU
    public Trainer createTrainer(Trainer trainer) {
        return trainerService.createTrainer(trainer);
    }

    public Trainer updateTrainer(Trainer trainer) {
        return trainerService.updateTrainer(trainer);
    }

    public Trainer selectTrainer(int trainerId) {
        return trainerService.selectTrainer(trainerId);
    }

    // Training methods CR
    public Training createTraining(Training training) {
        return trainingService.createTraining(training);
    }

    public Training selectTraining(int trainingId) {
        return trainingService.selectTraining(trainingId);
    }

    // Select all methods for Trainees, Trainers, and Trainings
    public List<Trainee> selectAllTrainees() {
        return traineeService.selectAllTrainees();
    }

    public List<Trainer> selectAllTrainers() {
        return trainerService.selectAllTrainers();
    }

    public List<Training> selectAllTrainings() {
        return trainingService.selectAllTrainings();
    }
}
