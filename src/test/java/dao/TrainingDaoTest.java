package dao;

import models.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class TrainingDaoTest {

    private Map<Integer, Training> storage;
    private TrainingDao trainingDao;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        trainingDao = new TrainingDao();
        trainingDao.setStorage(storage);
    }

    private Training training(int id) {
        Training t = new Training();
        t.setTrainingId(id);
        return t;
    }

    @Test
    void nextId_continuesAfterHighestSeededId() {
        storage.put(8, training(8));
        trainingDao.setStorage(storage);

        assertEquals(9, trainingDao.nextId());
    }

    @Test
    void create_thenFindByIdAndFindAll() {
        Training t = training(1);
        trainingDao.create(t);

        assertSame(t, trainingDao.findById(1).orElseThrow());
        assertEquals(1, trainingDao.findAll().size());
    }

    @Test
    void create_duplicateId_throws() {
        trainingDao.create(training(1));

        assertThrows(IllegalArgumentException.class, () -> trainingDao.create(training(1)));
    }

    @Test
    void findById_missing_isEmpty() {
        assertTrue(trainingDao.findById(99).isEmpty());
    }
}