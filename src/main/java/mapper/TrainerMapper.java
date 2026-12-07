package mapper;

import dto.request.TrainerRegistrationRequest;
import dto.request.UpdateTrainerRequest;
import dto.response.RegistrationResponse;
import dto.response.TraineeSummaryResponse;
import dto.response.TrainerProfileResponse;
import dto.response.TrainerSummaryResponse;
import models.Trainer;
import models.TrainingType;
import models.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrainerMapper {

    public Trainer toEntity(TrainerRegistrationRequest request) {
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(new TrainingType(request.specialization()));
        return trainer;
    }

    public Trainer toEntity(UpdateTrainerRequest request) {
        User user = new User();
        user.setUserName(request.username());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setActive(Boolean.TRUE.equals(request.isActive()));

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        if (request.specialization() != null) {
            trainer.setSpecialization(new TrainingType(request.specialization()));
        }
        return trainer;
    }

    public RegistrationResponse toRegistrationResponse(Trainer trainer) {
        return new RegistrationResponse(
                trainer.getUser().getUserName(),
                trainer.getUser().getPassword()
        );
    }

    public TrainerProfileResponse toProfileResponse(Trainer trainer) {
        List<TraineeSummaryResponse> trainees = trainer.getTrainees().stream()
                .map(trainee -> new TraineeSummaryResponse(
                        trainee.getUser().getUserName(),
                        trainee.getUser().getFirstName(),
                        trainee.getUser().getLastName()
                ))
                .toList();

        return new TrainerProfileResponse(
                trainer.getUser().getUserName(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getSpecialization().getName(),
                trainer.getUser().isActive(),
                trainees
        );
    }

    public TrainerSummaryResponse toSummaryResponse(Trainer trainer) {
        return new TrainerSummaryResponse(
                trainer.getUser().getUserName(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getSpecialization().getName()
        );
    }
}
