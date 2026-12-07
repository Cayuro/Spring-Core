package services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dao.TrainerDao;
import models.Trainer;

import java.util.List;

@Service
public class TrainerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TrainerService.class.getName());
    private TrainerDao trainerDao;
    private CredentialGenerator credentialGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setCredentialGenerator(CredentialGenerator credential) {
        this.credentialGenerator = credential;
    }

    public Trainer createTrainer(Trainer trainer) {
        validateTrainer(trainer);
        trainer.setActive(true);
        trainer.setUserId(trainerDao.nextId());
        trainer.setUserName(credentialGenerator.generateUniqueUserName(trainer.getFirstName(), trainer.getLastName()));
        trainer.setPassword(credentialGenerator.generateRandomPassword());        trainerDao.create(trainer);
        LOGGER.debug("Trainer created: id= {}, username= {}", trainer.getUserId(), trainer.getUserName());
        return trainer;
    }

    public Trainer updateTrainer(Trainer trainer) {
        validateTrainer(trainer);
        Trainer oldTrainer = trainerDao.findById(trainer.getUserId())
            .orElseThrow(() -> {
                LOGGER.warn("Trainer  {} not found, cannot update null", trainer.getUserId());
                return new IllegalArgumentException("Trainer with ID: " + trainer.getUserId() + " not found.");
            });
        // The trainer Username doesn't change
        trainer.setUserName(oldTrainer.getUserName());
        
        if (trainer.getPassword() == null || trainer.getPassword().isBlank()) {
            trainer.setPassword(oldTrainer.getPassword());
        }

        trainerDao.update(trainer);
        LOGGER.debug("Trainer updated: id= {} ", trainer.getUserId());
        return trainer;
        }

    public Trainer selectTrainer(int trainerId) {
        Trainer trainer = trainerDao.findById(trainerId)
            .orElseThrow(() -> {
                LOGGER.warn("Trainer  {} not found", trainerId);
                throw new IllegalArgumentException("Trainer with ID: " + trainerId + " not found.");
            });
        
        LOGGER.debug("Trainer selected: id={}", trainerId);
        return trainer;
    }

    public List<Trainer> selectAllTrainers() {
        LOGGER.debug("Selecting all the trainers.");
        return trainerDao.findAll();
    }

    private void validateTrainer(Trainer trainer) {
        if (trainer == null) {
            throw new IllegalArgumentException("Trainer cannot be null");
        }
        if (trainer.getLastName() == null || trainer.getLastName().isBlank() || trainer.getFirstName() == null || trainer.getFirstName().isBlank()) {
            throw new IllegalArgumentException("Last name and first name are required");
        }
        if (trainer.getSpecialization() == null) {
        throw new IllegalArgumentException("Specialization is required");
        }
    }
}
