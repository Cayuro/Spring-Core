package facade;

import dao.TrainingSearchCriteria;
import models.Trainee;
import models.Trainer;
import models.Training;
import models.TrainingType;
import org.springframework.beans.factory.annotation.Autowired;
import services.AuthenticationService;
import services.Credentials;
import services.NewTrainingRequest;
import services.TraineeService;
import services.TrainerService;
import services.TrainingService;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Las 18 operaciones del PDF. Salvo crear perfiles, todas reciben las Credentials de quien llama
 * y los servicios las autentican antes de ejecutar nada.
 */
@Component
public class ApplicationFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private AuthenticationService authenticationService;

    public ApplicationFacade(TraineeService traineeService,
                             TrainerService trainerService,
                             TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    @Autowired
    public void setAuthenticationService(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    // 1, 2: crear perfiles (sin autenticación)
    public Trainer createTrainer(Trainer trainer) {
        return trainerService.createTrainer(trainer);
    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.createTrainee(trainee);
    }

    // 3, 4: username y password
    public void authenticateTrainee(Credentials credentials) {
        traineeService.authenticate(credentials);
    }

    public void authenticateTrainer(Credentials credentials) {
        trainerService.authenticate(credentials);
    }

    // 5, 6: seleccionar por username
    public Trainer selectTrainer(Credentials credentials, String userName) {
        return trainerService.selectTrainerByUserName(credentials, userName);
    }

    public Trainee selectTrainee(Credentials credentials, String userName) {
        return traineeService.selectTraineeByUserName(credentials, userName);
    }

    // 7, 8: cambiar password
    public void changeTraineePassword(Credentials credentials, String newPassword) {
        traineeService.changePassword(credentials, newPassword);
    }

    public void changeTrainerPassword(Credentials credentials, String newPassword) {
        trainerService.changePassword(credentials, newPassword);
    }

    // 9, 10: actualizar perfil
    public Trainer updateTrainer(Credentials credentials, Trainer trainer) {
        return trainerService.updateTrainer(credentials, trainer);
    }

    public Trainee updateTrainee(Credentials credentials, Trainee trainee) {
        return traineeService.updateTrainee(credentials, trainee);
    }

    // 11, 12: activar / desactivar (alterna el estado)
    public boolean toggleTraineeActive(Credentials credentials) {
        return traineeService.toggleActive(credentials);
    }

    public boolean toggleTrainerActive(Credentials credentials) {
        return trainerService.toggleActive(credentials);
    }

    // 13: borrar trainee por username
    public void deleteTrainee(Credentials credentials, String userName) {
        traineeService.deleteTrainee(credentials, userName);
    }

    // 14, 15: trainings por criterios
    public List<Training> getTraineeTrainings(Credentials credentials, String userName,
                                              TrainingSearchCriteria criteria) {
        return traineeService.getTrainings(credentials, userName, criteria);
    }

    public List<Training> getTrainerTrainings(Credentials credentials, String userName,
                                              TrainingSearchCriteria criteria) {
        return trainerService.getTrainings(credentials, userName, criteria);
    }

    // 16: agregar training
    public Training addTraining(Credentials trainerCredentials, NewTrainingRequest request) {
        return trainingService.createTraining(trainerCredentials, request);
    }

    // 17, 18: trainers del trainee
    public List<Trainer> getUnassignedTrainers(Credentials credentials, String traineeUserName) {
        return traineeService.getUnassignedTrainers(credentials, traineeUserName);
    }

    public Set<Trainer> updateTraineeTrainers(Credentials credentials, String traineeUserName,
                                              Collection<String> trainerUserNames) {
        return traineeService.updateTrainersList(credentials, traineeUserName, trainerUserNames);
    }

    // Operaciones adicionales para REST (login/password sin rol, estado explícito y training types)
    public void login(Credentials credentials) {
        authenticationService.authenticateAny(credentials);
    }

    public void changePassword(Credentials credentials, String newPassword) {
        authenticationService.changePassword(credentials, newPassword);
    }

    public void setTraineeActive(Credentials credentials, String userName, boolean active) {
        traineeService.setActive(credentials, userName, active);
    }

    public void setTrainerActive(Credentials credentials, String userName, boolean active) {
        trainerService.setActive(credentials, userName, active);
    }

    public List<TrainingType> getTrainingTypes() {
        return trainingService.getAllTrainingTypes();
    }
}
