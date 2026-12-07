package dao;

import config.ApplicationConfig;
import models.TrainingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Los tipos vienen de V2__insert_training_types.sql: aqui solo se leen. */
@SpringJUnitConfig(ApplicationConfig.class)
@Transactional
class TrainingTypeDaoTest {

    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @Test
    void findByName_returnsTheSeededType() {
        Optional<TrainingType> type = trainingTypeDao.findByName("STRENGTH");

        assertTrue(type.isPresent());
        assertEquals("STRENGTH", type.get().getName());
    }

    @Test
    void findByName_ignoresCase() {
        assertTrue(trainingTypeDao.findByName("yoga").isPresent());
    }

    @Test
    void findByName_unknownOrNull_returnsEmpty() {
        assertTrue(trainingTypeDao.findByName("PILATES").isEmpty());
        assertTrue(trainingTypeDao.findByName(null).isEmpty());
    }
}
