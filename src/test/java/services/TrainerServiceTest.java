package services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dao.TrainerDao;
import models.Trainer;
import models.TrainingType;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class TrainerServiceTest {
    @Mock private CredentialGenerator credentialGenerator;
    @Mock private TrainerDao trainerDao;
    @InjectMocks private TrainerService trainerService;


    private Trainer trainer(String first, String last){
        Trainer trainer = new Trainer();
        trainer.setFirstName(first);
        trainer.setLastName(last);
        return trainer;
    }

    
    @Test
    void createTrainer_generatesCredentialsAndSaves() {
        Trainer trainer = trainer("John", "Doe");
        when(trainerDao.nextId()).thenReturn(3);
        when(credentialGenerator.generateUniqueUserName("John", "Doe")).thenReturn("John.Doe1");
        when(credentialGenerator.generateRandomPassword()).thenReturn("password123");
        trainer.setSpecialization(TrainingType.YOGA); // specialization is required

        Trainer createdTrainer = trainerService.createTrainer(trainer);

        assertEquals(3, createdTrainer.getUserId());
        assertEquals("John.Doe1", createdTrainer.getUserName());
        assertEquals("password123", createdTrainer.getPassword());
        assertTrue(createdTrainer.isActive());

        verify(credentialGenerator).generateUniqueUserName("John", "Doe");
        verify(credentialGenerator).generateRandomPassword();
        verify(trainerDao).create(trainer);
    }

    @Test
    void createTrainer_invalidTrainer_doesNotGenerateCredentials() {
        Trainer trainer = trainer(" ", "Doe");
        
        assertThrows(
            IllegalArgumentException.class,
            () -> trainerService.createTrainer(trainer)
    );
    
    verifyNoInteractions(trainerDao, credentialGenerator);
}
    
    @Test
    void createTrainer_invalidName_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> trainerService.createTrainer(null));
        assertThrows(IllegalArgumentException.class, () -> trainerService.createTrainer(trainer(" ", "Lovelace")));
        assertThrows(IllegalArgumentException.class, () -> trainerService.createTrainer(trainer("Ada", null)));
        verifyNoInteractions(trainerDao);
    }
    

    @Test
    void updateTrainer_kerpsUserName() {
        Trainer oldTrainer = trainer("John", "Doe");
        oldTrainer.setUserId(1);
        oldTrainer.setUserName("John.Doe");
        oldTrainer.setPassword("oldPassword");

        Trainer updatedTrainer = trainer("Juan", "Doe");
        updatedTrainer.setUserId(1);
        updatedTrainer.setUserName("Juan.Doe"); // Attempt to change username
        updatedTrainer.setPassword("newPassword"); // change password
        updatedTrainer.setSpecialization(TrainingType.YOGA); // change specialization
        when(trainerDao.findById(1)).thenReturn(Optional.of(oldTrainer));
        
        Trainer result = trainerService.updateTrainer(updatedTrainer);

        assertEquals("Juan", result.getFirstName());
        assertEquals("John.Doe", result.getUserName());
        assertEquals("newPassword", result.getPassword());
        assertEquals(TrainingType.YOGA, result.getSpecialization());
        verify(trainerDao).update(updatedTrainer);
    }

    @Test
    void updateTrainer_kerpsUserNameAndPassword() {
        Trainer oldTrainer = trainer("John", "Doe");
        oldTrainer.setUserId(1);
        oldTrainer.setUserName("John.Doe");
        oldTrainer.setPassword("oldPassword");

        Trainer updatedTrainer = trainer("John", "Doe");
        updatedTrainer.setUserId(1);
        updatedTrainer.setSpecialization(TrainingType.YOGA);
        when(trainerDao.findById(1)).thenReturn(Optional.of(oldTrainer));
        
        Trainer result = trainerService.updateTrainer(updatedTrainer);

        assertEquals("John.Doe", result.getUserName());
        assertEquals("oldPassword", result.getPassword());
        assertEquals(TrainingType.YOGA, result.getSpecialization());
        verify(trainerDao).update(updatedTrainer);
    }

    @Test
    void updateTrainer_notFound_throws() {
        Trainer updatedTrainer = trainer("Morgan", "Lee");
        updatedTrainer.setUserId(9);
        updatedTrainer.setSpecialization(TrainingType.YOGA);
        when(trainerDao.findById(9)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> trainerService.updateTrainer(updatedTrainer)
        );
        assertEquals("Trainer with ID: 9 not found.", exception.getMessage());
        verify(trainerDao).findById(9);
        verify(trainerDao, never()).update(any());
    }


    @Test
    void selectTrainer_foundAndnotFound() {
        Trainer trainer = trainer("John", "Doe");
        trainer.setUserId(1);
        when(trainerDao.findById(1)).thenReturn(Optional.of(trainer));
        when(trainerDao.findById(2)).thenReturn(Optional.empty());

        assertEquals(trainer, trainerService.selectTrainer(1));

        assertThrows(IllegalArgumentException.class, () -> trainerService.selectTrainer(2));
    }

    @Test 
    void createTrainer_duplicateId_throwsException() {
        Trainer trainer = trainer("John", "Doe");
        trainer.setUserId(1);
        trainer.setSpecialization(TrainingType.YOGA);
        when(trainerDao.nextId()).thenReturn(1);
        doThrow(new IllegalArgumentException("Trainer with ID: 1 already exists.")).when(trainerDao).create(any(Trainer.class));

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> trainerService.createTrainer(trainer)
        );
        assertEquals("Trainer with ID: 1 already exists.", exception.getMessage());
        verify(trainerDao).create(trainer);
    }

    @Test 
    void selectAllTrainers_delegatesToDao() {
        List<Trainer> trainerList = List.of(trainer("John", "Doe"));        when(trainerDao.findAll()).thenReturn(trainerList);
        when(trainerDao.findAll()).thenReturn(trainerList);

        assertEquals(trainerList, trainerService.selectAllTrainers());
    }
}
