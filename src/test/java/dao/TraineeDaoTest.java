package dao;

import models.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class TraineeDaoTest {

    private Map<Integer, Trainee> storage;
    private TraineeDao traineeDao;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        traineeDao = new TraineeDao();
        traineeDao.setStorage(storage);
    }

    private Trainee trainee(int id, String userName) {
        Trainee t = new Trainee();
        t.setUserId(id);
        t.setUserName(userName);
        return t;
    }

    @Test
    void nextId_emptyStorage_startsAtOne() {
        assertEquals(1, traineeDao.nextId());
    }

    @Test
    void nextId_continuesAfterHighestSeededId() {
        storage.put(5, trainee(5, "a.b"));
        traineeDao.setStorage(storage);

        assertEquals(6, traineeDao.nextId());
    }

    @Test
    void create_thenFindById() {
        Trainee t = trainee(1, "Ada.Lovelace");
        traineeDao.createTrainee(t);

        assertSame(t, traineeDao.findById(1).orElseThrow());
        assertTrue(traineeDao.existsById(1));
        assertEquals(1, traineeDao.findAll().size());
    }

    @Test
    void create_duplicateId_throws() {
        traineeDao.createTrainee(trainee(1, "a.b"));

        assertThrows(IllegalArgumentException.class, () -> traineeDao.createTrainee(trainee(1, "c.d")));
    }

    @Test
    void update_existing_replaces() {
        traineeDao.createTrainee(trainee(1, "a.b"));
        Trainee updated = trainee(1, "a.b");
        updated.setAddress("New address");

        traineeDao.updateTrainee(updated);

        assertEquals("New address", traineeDao.findById(1).orElseThrow().getAddress());
    }

    @Test
    void update_missing_throws() {
        assertThrows(IllegalArgumentException.class, () -> traineeDao.updateTrainee(trainee(9, "x.y")));
    }

    @Test
    void delete_returnsWhetherSomethingWasRemoved() {
        traineeDao.createTrainee(trainee(1, "a.b"));

        assertTrue(traineeDao.deleteTrainee(1));
        assertFalse(traineeDao.deleteTrainee(1));
        assertTrue(traineeDao.findById(1).isEmpty());
    }

    @Test
    void existsByUserName_ignoresCase() {
        traineeDao.createTrainee(trainee(1, "Ada.Lovelace"));

        assertTrue(traineeDao.existsByUserName("ada.lovelace"));
        assertFalse(traineeDao.existsByUserName("Other.Person"));
    }
}