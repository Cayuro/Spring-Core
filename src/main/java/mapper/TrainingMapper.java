package mapper;

import dto.request.AddTrainingRequest;
import dto.response.TraineeTrainingResponse;
import dto.response.TrainerTrainingResponse;
import dto.response.TrainingTypeResponse;
import models.Training;
import models.TrainingType;
import org.springframework.stereotype.Component;
import services.NewTrainingRequest;

@Component
public class TrainingMapper {

    public NewTrainingRequest toNewTrainingRequest(
            AddTrainingRequest request,
            String trainingTypeName) {
                
        return new NewTrainingRequest(
                request.traineeUsername(),
                request.trainingName(),
                trainingTypeName,
                request.trainingDate(),
                request.trainingDuration()
        );
    }

    public TraineeTrainingResponse toTraineeTrainingResponse(Training training) {

        String trainerFullName = training.getTrainer().getUser().getFirstName()
            + " " + training.getTrainer().getUser().getLastName();
        return new TraineeTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType().getName(),
                training.getTrainingDuration(),
                trainerFullName
        );
    }

    public TrainerTrainingResponse toTrainerTrainingResponse(Training training) {

        String traineeFullName = training.getTrainee().getUser().getFirstName()
            + " " + training.getTrainee().getUser().getLastName();
        return new TrainerTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType().getName(),
                training.getTrainingDuration(),
                traineeFullName
        );
    }

    public TrainingTypeResponse toTrainingTypeResponse(TrainingType type) {
        return new TrainingTypeResponse(type.getId(), type.getName());
    }
}
