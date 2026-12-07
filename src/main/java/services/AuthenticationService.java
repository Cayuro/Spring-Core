package services;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dao.TraineeDao;
import dao.TrainerDao;
import models.Trainee;
import models.Trainer;
import models.User;

@Service
public class AuthenticationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationService.class);
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Transactional(readOnly = true)
    public void authenticateTrainee(Credentials credentials) {
        LOGGER.debug("Authenticating trainee {}", credentials);
        Optional<User> user = credentials == null
                ? Optional.empty()
                : traineeDao.findByUserName(credentials.userName()).map(Trainee::getUser);
        check("trainee", credentials, user);
    }

    @Transactional(readOnly = true)
    public void authenticateTrainer(Credentials credentials) {
        LOGGER.debug("Authenticating trainer {}", credentials);
        Optional<User> user = credentials == null
                ? Optional.empty()
                : trainerDao.findByUserName(credentials.userName()).map(Trainer::getUser);
        check("trainer", credentials, user);
    }

    private void check(String role, Credentials credentials, Optional<User> user) {
        boolean valid = credentials != null && credentials.password() != null
                && user.map(u -> credentials.password().equals(u.getPassword())).orElse(false);
        if (!valid) {
            // El mensaje no revela si falló el usuario o el password
            LOGGER.warn("Authentication failed for {} {}", role, credentials);
            throw new SecurityException("Invalid username or password");
        }
        LOGGER.debug("Authenticated {} {}", role, credentials);
    }
}
