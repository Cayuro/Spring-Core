package dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import models.Trainee;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Optional;

@Repository
public class TraineeDao {
    private static final Logger LOGGER= LoggerFactory.getLogger(TraineeDao.class);
    private Map<Integer, Trainee> storage;
    private final AtomicInteger traineeCounter = new AtomicInteger(0);

    @Autowired
    public void setStorage(@Qualifier("traineeStorage") Map<Integer, Trainee> storage) {
        this.storage = storage;
        // Initialize the storage with default trainees so we take the biggest ID from the existing trainees
        traineeCounter.set(storage.keySet().stream().max(Integer::compareTo).orElse(0));
    }

    public void createTrainee(Trainee trainee) {
        if(storage.putIfAbsent(trainee.getUserId(), trainee) != null) {
            LOGGER.warn("Trainee with ID: {} already exists. Creation skipped.", trainee.getUserId());
            throw new IllegalArgumentException("Trainee with ID: " + trainee.getUserId() + " already exists.");
        }
        traineeCounter.accumulateAndGet(trainee.getUserId(), Math::max);
        LOGGER.debug("Created Trainee with ID: {}", trainee.getUserId());
    }

    public void updateTrainee(Trainee trainee) {
        if(storage.replace(trainee.getUserId(), trainee) == null) {
            LOGGER.warn("Trainee with ID: {} does not exist. Update skipped.", trainee.getUserId());
            throw new IllegalArgumentException("Trainee with ID: " + trainee.getUserId() + " does not exist.");
        }
        LOGGER.debug("Updated Trainee with ID: {}", trainee.getUserId());
    }

    public boolean deleteTrainee(int traineeId) {
        boolean removed = storage.remove(traineeId) != null;
        LOGGER.debug("Deleted Trainee with ID: {}", traineeId);
        return removed;
    }

    public Optional<Trainee> findById(int traineeId){
        LOGGER.debug("Finding Trainee with ID: {}", traineeId);
        return Optional.ofNullable(storage.get(traineeId));
    }

    public List<Trainee> findAll() {
        return new ArrayList<>(storage.values());
    }

    public boolean existsById(int traineeId) {
        return storage.containsKey(traineeId);
    }
    public boolean existsByUserName(String userName) {
        return storage.values().stream().anyMatch(trainee -> trainee.getUserName().equalsIgnoreCase(userName));
    }

    public int nextId() {
        return traineeCounter.incrementAndGet();
    }
}