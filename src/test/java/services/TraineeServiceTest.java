package services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import dao.TraineeDao;
import models.Trainee;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith (MockitoExtension.class)
class TraineeServiceTest {
    @Mock private TraineeDao traineeDao;
    @Mock private CredentialGenerator credentialGenerator;
    @InjectMocks private TraineeService traineeService;

    private Trainee trainee(String first, String last){
        Trainee trainee = new Trainee();
        trainee.setFirstName(first);
        trainee.setLastName(last);
        return trainee;
    }

    @Test
    void createTrainee_generatesCredentialsAndSaves() {
        Trainee trainee = trainee("John", "Doe");
        when(traineeDao.nextId()).thenReturn(1);
        when(credentialGenerator.generateUniqueUserName("John", "Doe")).thenReturn("John.Doe");
        when(credentialGenerator.generateRandomPassword()).thenReturn("password123");

        Trainee createdTrainee = traineeService.createTrainee(trainee);

        assertEquals(1, createdTrainee.getUserId());
        assertEquals("John.Doe", createdTrainee.getUserName());
        assertEquals("password123", createdTrainee.getPassword());
        assertTrue(createdTrainee.isActive());
        verify(traineeDao).createTrainee(trainee);
    }

    @Test
    void createTrainee_invalidName_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> traineeService.createTrainee(null));
        assertThrows(IllegalArgumentException.class, () -> traineeService.createTrainee(trainee(" ", "Lovelace")));
        assertThrows(IllegalArgumentException.class, () -> traineeService.createTrainee(trainee("Ada", null)));
        verifyNoInteractions(traineeDao);
    }

    @Test
    void updateTrainee_keepsUserName() {
        Trainee oldTrainee = trainee("John", "Doe");
        oldTrainee.setUserId(1);
        oldTrainee.setUserName("John.Doe");
        oldTrainee.setPassword("oldPassword");

        Trainee updatedTrainee = trainee("John", "Doe");
        updatedTrainee.setUserId(1);
        updatedTrainee.setUserName("Juan.Doe"); // Attempt to change username
        
        when(traineeDao.findById(1)).thenReturn(java.util.Optional.of(oldTrainee));
        
        Trainee result = traineeService.updateTrainee(updatedTrainee);

        assertEquals("John.Doe", result.getUserName());
        assertEquals("oldPassword", result.getPassword());
        verify(traineeDao).updateTrainee(updatedTrainee);
    }
    
    @Test
    void updateTrainee_keepsUserNameAndPassword() {
        Trainee oldTrainee = trainee("John", "Doe");
        oldTrainee.setUserId(1);
        oldTrainee.setUserName("John.Doe");
        oldTrainee.setPassword("oldPassword");

        Trainee updatedTrainee = trainee("John", "Doe");
        updatedTrainee.setUserId(1);
        
        when(traineeDao.findById(1)).thenReturn(java.util.Optional.of(oldTrainee));
        
        Trainee result = traineeService.updateTrainee(updatedTrainee);

        assertEquals("John.Doe", result.getUserName());
        assertEquals("oldPassword", result.getPassword());
        verify(traineeDao).updateTrainee(updatedTrainee);
    }

    @Test
    void deleteTrainee_returnDaoResult() {
        when(traineeDao.deleteTrainee(1)).thenReturn(true);
        when(traineeDao.deleteTrainee(2)).thenReturn(false);

        assertTrue(traineeService.deleteTrainee(1));
        assertFalse(traineeService.deleteTrainee(2));
    }

    @Test
    void selectTrainee_foundAndnotFound() {
        Trainee trainee = trainee("John", "Doe");
        trainee.setUserId(1);
        when(traineeDao.findById(1)).thenReturn(java.util.Optional.of(trainee));
        when(traineeDao.findById(2)).thenReturn(java.util.Optional.empty());

        assertEquals(trainee, traineeService.selectTrainee(1));

        assertThrows(IllegalArgumentException.class, () -> traineeService.selectTrainee(2));
    }

    @Test 
    void createTrainee_duplicateId_throwsException() {
        Trainee trainee = trainee("John", "Doe");
        trainee.setUserId(1);
        when(traineeDao.nextId()).thenReturn(1);
        doThrow(new IllegalArgumentException("Trainee with ID: 1 already exists.")).when(traineeDao).createTrainee(any(Trainee.class));

        assertThrows(IllegalArgumentException.class, () -> traineeService.createTrainee(trainee));
    }

    @Test 
    void selectAllTrainees_delegatesToDao() {
        List<Trainee> traineeList = List.of(trainee("John", "Doe"));        when(traineeDao.findAll()).thenReturn(traineeList);
        when(traineeDao.findAll()).thenReturn(traineeList);

        assertEquals(traineeList, traineeService.selectAllTrainees());
    }
}