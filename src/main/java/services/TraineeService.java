package services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dao.TraineeDao;
import models.Trainee;

import java.util.List;

@Service
public class TraineeService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TraineeService.class.getName());
    private TraineeDao traineeDao;
    private CredentialGenerator credentialGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }
    @Autowired 
    public void setCredentialGenerator(CredentialGenerator credentialGenerator) {
        this.credentialGenerator = credentialGenerator;
    }

    public Trainee createTrainee(Trainee trainee) {
        validateTrainee(trainee);
        trainee.setUserId(traineeDao.nextId());
        trainee.setUserName(credentialGenerator.generateUniqueUserName(trainee.getFirstName(), trainee.getLastName()));
        trainee.setPassword(credentialGenerator.generateRandomPassword());
        trainee.setActive(true);
        traineeDao.createTrainee(trainee);
        LOGGER.debug("Trainee created: id= {} and username= {}", trainee.getUserId(), trainee.getUserName());
        return trainee;
    }

    public Trainee updateTrainee(Trainee trainee) {
        validateTrainee(trainee);
        Trainee oldTrainee = traineeDao.findById(trainee.getUserId())
            .orElseThrow(() -> { 
                LOGGER.warn("Is not possible to update, there is no trainee with the id= {} ", trainee.getUserId());
                throw new IllegalArgumentException("Trainee with ID: " + trainee.getUserId() + " not found.");    
            });
        // the username doesn't change when updating the trainee, so we keep the old username
        trainee.setUserName(oldTrainee.getUserName());
        if(trainee.getPassword() == null || trainee.getPassword().isBlank()) {
            trainee.setPassword(oldTrainee.getPassword());
        }
        traineeDao.updateTrainee(trainee);
        LOGGER.debug("Trainee updated: id= {} and username= {}", trainee.getUserId(), trainee.getUserName());
        return trainee;
    }

    public boolean deleteTrainee(int traineeId) {
        boolean deleted = traineeDao.deleteTrainee(traineeId);
        if(deleted) {
            LOGGER.debug("Trainee deleted: {}", traineeId);
        } else {
            LOGGER.warn("Trainee with ID: {} not found. Deletion skipped.", traineeId);
        }
        return deleted;
    }

    public Trainee selectTrainee(int traineeId) {
        Trainee trainee = traineeDao.findById(traineeId)
        .orElseThrow(() -> {
            LOGGER.warn("Trainee with ID: {} not found.", traineeId);
            return new IllegalArgumentException("Trainee with ID: " + traineeId + " not found.");
            }); 

        LOGGER.debug("Trainee selected: {}", traineeId);
        return trainee;
    }

    public List<Trainee> selectAllTrainees() {
        LOGGER.debug("Selecting all trainees");
        return traineeDao.findAll();
    }

    private void validateTrainee(Trainee trainee) {
        if (trainee == null) {
            throw new IllegalArgumentException("Trainee cannot be null");
        }
        if (trainee.getLastName() == null || trainee.getLastName().isBlank() || trainee.getFirstName() == null || trainee.getFirstName().isBlank()) {
            throw new IllegalArgumentException("Last name and first name are required");
        }    
    }
}
