package dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import models.Trainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Optional;

@Repository
public class TrainerDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(TrainerDao.class);
    private Map<Integer, Trainer> storage;
    private final AtomicInteger trainerCounter = new AtomicInteger(0);

    @Autowired
    public void setStorage(@Qualifier("trainerStorage") Map<Integer, Trainer> storage) {
        this.storage = storage;
        
        trainerCounter.set(storage.keySet().stream()
        .max(Integer::compareTo).orElse(0));
    }

    public void create(Trainer trainer) {
        // save the value in the storage if the key doesn't exist
        if(storage.putIfAbsent(trainer.getUserId(), trainer) != null) {
            LOGGER.warn("Trainer with ID: " + trainer.getUserId() + " already exists. Creation skipped.");
            throw new IllegalArgumentException("Trainer with ID: " + trainer.getUserId() + " already exists.");    
        }
        LOGGER.debug("Created Trainer with ID: {}", trainer.getUserId());
    }

    public void update(Trainer trainer) {
        if(!storage.containsKey(trainer.getUserId())) {
            LOGGER.warn("Trainer with ID: " + trainer.getUserId() + " not found. Update skipped.");
            throw new IllegalArgumentException("Trainer with ID: " + trainer.getUserId() + " not found.");
        }
        storage.put(trainer.getUserId(), trainer);
        LOGGER.debug("Updated trainer {} ", trainer.getUserId());
    }

    public Optional<Trainer> findById(int trainerId) {
        return Optional.ofNullable(storage.get(trainerId));
    }

    public List<Trainer> findAll() {
        return new ArrayList<>(storage.values());
    }

    public boolean existsByUserName(String userName) {
        return storage.values().stream()
        .anyMatch(trainer -> userName.equalsIgnoreCase((trainer.getUserName())));
    }

    public int nextId() {
        return trainerCounter.incrementAndGet();
    }
}
