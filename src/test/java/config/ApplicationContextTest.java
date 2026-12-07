package config;

import dao.TrainingTypeDao;
import facade.ApplicationFacade;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import services.TraineeService;
import services.TrainerService;
import services.TrainingService;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** integration test: the real context run, connect H2. */
@SpringJUnitConfig(ApplicationConfig.class)
class ApplicationContextTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void infrastructureBeansExist() {
        assertNotNull(context.getBean(DataSource.class));
        assertNotNull(context.getBean(EntityManagerFactory.class));
        assertNotNull(context.getBean(PlatformTransactionManager.class));
    }

    @Test
    void facadeAndItsDependenciesAreWired() {
        assertNotNull(context.getBean(ApplicationFacade.class));
        assertNotNull(context.getBean(TraineeService.class));
        assertNotNull(context.getBean(TrainerService.class));
        assertNotNull(context.getBean(TrainingService.class));
    }

    @Test
    void servicesAreWrappedInTransactionalProxies() {
        assertTrue(AopUtils.isAopProxy(context.getBean(TraineeService.class)));
        assertTrue(AopUtils.isAopProxy(context.getBean(TrainerService.class)));
        assertTrue(AopUtils.isAopProxy(context.getBean(TrainingService.class)));
    }

    @Test
    void flywayMigrationsSeededTheTrainingTypes() {
        assertTrue(context.getBean(TrainingTypeDao.class).findByName("STRENGTH").isPresent());
    }
}
