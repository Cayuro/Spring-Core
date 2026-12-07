package dao;

import models.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class TrainerDaoTest {

    private Map<Integer, Trainer> storage;
    private TrainerDao trainerDao;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        trainerDao = new TrainerDao();
        trainerDao.setStorage(storage);
    }

    private Trainer trainer(int id, String userName) {
        Trainer trainer = new Trainer();
        trainer.setUserId(id);
        trainer.setUserName(userName);
        return trainer;
    }

    @Test
    void nextId_continuesAfterHighestSeededId() {
        storage.put(4, trainer(4, "a.b"));
        trainerDao.setStorage(storage);

        assertEquals(5, trainerDao.nextId());
    }

    @Test
    void create_thenFindByIdAndFindAll() {
        Trainer t = trainer(1, "Morgan.Lee");
        trainerDao.create(t);

        assertSame(t, trainerDao.findById(1).orElseThrow());
        assertEquals(1, trainerDao.findAll().size());
    }

    @Test
    void create_duplicateId_throws() {
        trainerDao.create(trainer(1, "a.b"));

        assertThrows(IllegalArgumentException.class, () -> trainerDao.create(trainer(1, "c.d")));
    }

    @Test
    void update_existingReplaces_missingThrows() {
        trainerDao.create(trainer(1, "a.b"));
        Trainer updated = trainer(1, "a.b");
        trainerDao.update(updated);

        assertSame(updated, trainerDao.findById(1).orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> trainerDao.update(trainer(9, "x.y")));
    }

    @Test
    void findById_missing_isEmpty() {
        assertTrue(trainerDao.findById(99).isEmpty());
    }

    @Test
    void existsByUserName_ignoresCase() {
        trainerDao.create(trainer(1, "Morgan.Lee"));

        assertTrue(trainerDao.existsByUserName("MORGAN.LEE"));
        assertFalse(trainerDao.existsByUserName("Nobody.Here"));
    }
}