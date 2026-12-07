package mapper;

import dto.request.TraineeRegistrationRequest;
import dto.request.UpdateTraineeRequest;
import dto.response.RegistrationResponse;
import dto.response.TraineeProfileResponse;
import dto.response.TraineeSummaryResponse;
import dto.response.TrainerSummaryResponse;
import models.Trainee;
import models.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TraineeMapper {

    public Trainee toEntity(TraineeRegistrationRequest request) {
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(request.dateOfBirth());
        trainee.setAddress(request.address());
        return trainee;
    }

    public Trainee toEntity(UpdateTraineeRequest request) {
        User user = new User();
        user.setUserName(request.username());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setActive(Boolean.TRUE.equals(request.isActive()));

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(request.dateOfBirth());
        trainee.setAddress(request.address());
        return trainee;
    }

    public RegistrationResponse toRegistrationResponse(Trainee trainee) {
        return new RegistrationResponse(
                trainee.getUser().getUserName(),
                trainee.getUser().getPassword()
        );
    }

    public TraineeProfileResponse toProfileResponse(Trainee trainee) {
        List<TrainerSummaryResponse> trainers = trainee.getTrainers().stream()
                .map(trainer -> new TrainerSummaryResponse(
                        trainer.getUser().getUserName(),
                        trainer.getUser().getFirstName(),
                        trainer.getUser().getLastName(),
                        trainer.getSpecialization().getName()
                ))
                .toList();

        return new TraineeProfileResponse(
                trainee.getUser().getUserName(),
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.getUser().isActive(),
                trainers
        );
    }

    public TraineeSummaryResponse toSummaryResponse(Trainee trainee) {
        return new TraineeSummaryResponse(
                trainee.getUser().getUserName(),
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName()
        );
    }
}
