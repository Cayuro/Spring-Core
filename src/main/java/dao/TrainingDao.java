package dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import models.Training;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TrainingDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(TrainingDao.class.getName());
    private Map<Integer, Training> storage;
    private final AtomicInteger trainingCounter = new AtomicInteger(0);

    @Autowired
    public void setStorage(@Qualifier("trainingStorage") Map<Integer, Training> storage) {
        this.storage = storage;

        trainingCounter.set(storage.keySet().stream()
        .max(Integer::compareTo).orElse(0));
    }

    public void create(Training training) {
        if(storage.putIfAbsent(training.getTrainingId(), training) != null) {
            LOGGER.warn("Training with ID: {} already exists. Creation skipped.", training.getTrainingId());
            throw new IllegalArgumentException("Training with ID: " + training.getTrainingId() + " already exists.");
        }
        storage.put(training.getTrainingId(), training);
        LOGGER.debug("Created training {}", training.getTrainingId());
    
    }

    public Optional<Training> findById(int trainingId) {
        return Optional.ofNullable(storage.get(trainingId));
    }

    public List<Training> findAll() {
        return new ArrayList<>(storage.values());
    }
    
    public int nextId() {
        return trainingCounter.incrementAndGet();
    }
}
