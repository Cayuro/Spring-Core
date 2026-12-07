package services;

import dao.TrainingDao;
import models.Training;
import models.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock private TrainingDao trainingDao;
    @InjectMocks private TrainingService service;

    private Training valid() {
        Training training = new Training();
        training.setTraineeId(1);
        training.setTrainerId(2);
        training.setTrainingName("Strength Basics");
        training.setTrainingType(TrainingType.STRENGTH);
        training.setTrainingDate(LocalDate.of(2026, 1, 15));
        training.setTrainingDuration(60);
        return training;
    }

    @Test
    void createTraining_assignsIdAndPersists() {
        Training input = valid();
        when(trainingDao.nextId()).thenReturn(7);

        Training result = service.createTraining(input);

        assertEquals(7, result.getTrainingId());
        verify(trainingDao).create(input);
    }

    @Test
    void createTraining_invalidFields_throwAndDoNotPersist() {
        List<Consumer<Training>> breakers = List.of(
                t -> t.setTrainingName(" "),
                t -> t.setTraineeId(0),
                t -> t.setTrainerId(0),
                t -> t.setTrainingType(null),
                t -> t.setTrainingDate(null),
                t -> t.setTrainingDuration(0));

        for (Consumer<Training> breaker : breakers) {
            Training t = valid();
            breaker.accept(t);
            assertThrows(IllegalArgumentException.class, () -> service.createTraining(t));
        }
        assertThrows(IllegalArgumentException.class, () -> service.createTraining(null));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void selectTraining_foundAndNotFound() {
        Training t = valid();
        when(trainingDao.findById(1)).thenReturn(Optional.of(t));
        when(trainingDao.findById(2)).thenReturn(Optional.empty());

        assertSame(t, service.selectTraining(1));
        assertThrows(IllegalArgumentException.class, () -> service.selectTraining(2));
    }

    @Test
    void selectAllTrainings_delegatesToDao() {
        List<Training> all = List.of(valid());
        when(trainingDao.findAll()).thenReturn(all);

        assertEquals(all, service.selectAllTrainings());
    }
}