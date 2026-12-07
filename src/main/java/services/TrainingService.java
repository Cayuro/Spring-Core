package services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dao.TrainingDao;
import models.Training;

import java.util.List;

@Service
public class TrainingService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TrainingService.class.getName());
    private TrainingDao trainingDao;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    public Training createTraining(Training training) {
        validateTraining(training);
        training.setTrainingId(trainingDao.nextId());
        trainingDao.create(training);
        LOGGER.debug("Training created: id={}", training.getTrainingId());
        return training;
    }

    public Training selectTraining(int trainingId) {
        Training selected = trainingDao.findById(trainingId)
            .orElseThrow(() -> {
                LOGGER.warn("Training {} not found", trainingId);
                throw new IllegalArgumentException("Training with ID: " + trainingId + " not found.");
            });
        
        LOGGER.debug("Training selected: id={}", trainingId);
        return selected;
    }

    public List<Training> selectAllTrainings() {
        LOGGER.debug("Selecting all the trainings.");
        return trainingDao.findAll();
    }

    private void validateTraining(Training training) {
        if(training == null) {
            LOGGER.warn("Training object is null");
            throw new IllegalArgumentException("Training musn't be null.");
        }
        if (training.getTrainingName() == null || training.getTrainingName().isBlank()) {
            LOGGER.warn("Training name is null or blank");
            throw new IllegalArgumentException("Training name cannot be null or blank.");
        }
        if (training.getTraineeId() <= 0) {
            LOGGER.warn("Invalid trainee ID: {}", training.getTraineeId());
            throw new IllegalArgumentException("Trainee ID must be a positive integer.");
        }
        if (training.getTrainerId() <= 0) {
            LOGGER.warn("Invalid trainer ID: {}", training.getTrainerId());
            throw new IllegalArgumentException("Trainer ID must be a positive integer.");
        }
        if (training.getTrainingType() == null) {
            LOGGER.warn("Training type is null");
            throw new IllegalArgumentException("Training type is required");
        }
        if (training.getTrainingDate() == null) {
            LOGGER.warn("Training date is null");
            throw new IllegalArgumentException("Training date is required.");
        }
        if (training.getTrainingDuration() <= 0) {
            LOGGER.warn("Invalid training duration: {}", training.getTrainingDuration());
            throw new IllegalArgumentException("Training duration must be a greater than zero.");
        }
                
    }
}
