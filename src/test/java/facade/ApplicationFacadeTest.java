package facade;

import models.Trainee;
import models.Trainer;
import models.Training;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import services.TraineeService;
import services.TrainerService;
import services.TrainingService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationFacadeTest {

    @Mock private TraineeService traineeService;
    @Mock private TrainerService trainerService;
    @Mock private TrainingService trainingService;
    @InjectMocks private ApplicationFacade facade;

    @Test
    void traineeOperations_delegateToService() {
        Trainee trainee = new Trainee();
        when(traineeService.createTrainee(trainee)).thenReturn(trainee);
        when(traineeService.updateTrainee(trainee)).thenReturn(trainee);
        when(traineeService.deleteTrainee(1)).thenReturn(true);
        when(traineeService.selectTrainee(1)).thenReturn(trainee);
        when(traineeService.selectAllTrainees()).thenReturn(List.of(trainee));

        assertSame(trainee, facade.createTrainee(trainee));
        assertSame(trainee, facade.updateTrainee(trainee));
        assertTrue(facade.deleteTrainee(1));
        assertSame(trainee, facade.selectTrainee(1));
        assertEquals(1, facade.selectAllTrainees().size());
    }

    @Test
    void trainerOperations_delegateToService() {
        Trainer trainer = new Trainer();
        when(trainerService.createTrainer(trainer)).thenReturn(trainer);
        when(trainerService.updateTrainer(trainer)).thenReturn(trainer);
        when(trainerService.selectTrainer(1)).thenReturn(trainer);
        when(trainerService.selectAllTrainers()).thenReturn(List.of(trainer));

        assertSame(trainer, facade.createTrainer(trainer));
        assertSame(trainer, facade.updateTrainer(trainer));
        assertSame(trainer, facade.selectTrainer(1));
        assertEquals(1, facade.selectAllTrainers().size());
    }

    @Test
    void trainingOperations_delegateToService() {
        Training training = new Training();
        when(trainingService.createTraining(training)).thenReturn(training);
        when(trainingService.selectTraining(1)).thenReturn(training);
        when(trainingService.selectAllTrainings()).thenReturn(List.of(training));

        assertSame(training, facade.createTraining(training));
        assertSame(training, facade.selectTraining(1));
        assertEquals(1, facade.selectAllTrainings().size());
    }
}