package mapper;

import dto.request.AddTrainingRequest;
import dto.response.TraineeTrainingResponse;
import dto.response.TrainerTrainingResponse;
import dto.response.TrainingTypeResponse;
import models.Trainee;
import models.Trainer;
import models.Training;
import models.TrainingType;
import models.User;
import org.springframework.stereotype.Component;
import services.NewTrainingRequest;

import java.util.Optional;

@Component
public class TrainingMapper {

    public NewTrainingRequest toNewTrainingRequest(AddTrainingRequest request, String trainingTypeName) {
        return new NewTrainingRequest(
                request.traineeUsername(),
                request.trainingName(),
                trainingTypeName,
                request.trainingDate(),
                request.trainingDuration()
        );
    }

    public TraineeTrainingResponse toTraineeTrainingResponse(Training training) {
        String trainerFullName = fullName(Optional.ofNullable(training)
                .map(Training::getTrainer)
                .map(Trainer::getUser));
        String trainingType = Optional.ofNullable(training)
                .map(Training::getTrainingType)
                .map(TrainingType::getName)
                .orElse(null);
        return new TraineeTrainingResponse(
                training != null ? training.getTrainingName() : null,
                training != null ? training.getTrainingDate() : null,
                trainingType,
                training != null ? training.getTrainingDuration() : 0,
                trainerFullName
        );
    }

    public TrainerTrainingResponse toTrainerTrainingResponse(Training training) {
        String traineeFullName = fullName(Optional.ofNullable(training)
                .map(Training::getTrainee)
                .map(Trainee::getUser));
        String trainingType = Optional.ofNullable(training)
                .map(Training::getTrainingType)
                .map(TrainingType::getName)
                .orElse(null);
        return new TrainerTrainingResponse(
                training != null ? training.getTrainingName() : null,
                training != null ? training.getTrainingDate() : null,
                trainingType,
                training != null ? training.getTrainingDuration() : 0,
                traineeFullName
        );
    }

    public TrainingTypeResponse toTrainingTypeResponse(TrainingType type) {
        return new TrainingTypeResponse(
                type != null ? type.getId() : null,
                type != null ? type.getName() : null
        );
    }

    private String fullName(Optional<User> user) {
        return user.map(u -> {
            String first = u.getFirstName() != null ? u.getFirstName() : "";
            String last = u.getLastName() != null ? u.getLastName() : "";
            return (first + " " + last).trim();
        }).orElse("");
    }
}
