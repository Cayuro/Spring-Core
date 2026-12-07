package config;

import facade.ApplicationFacade;
import models.Trainee;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public final class Application {
    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class.getName());
    private Application() {
    }

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(ApplicationConfig.class)) {
            ApplicationFacade applicationFacade = context.getBean(ApplicationFacade.class);
        
            // Usage of the application to see
            Trainee trainee = new Trainee();
            trainee.setFirstName("Alex");
            trainee.setLastName("Johnson");
            Trainee createdTrainee = applicationFacade.createTrainee(trainee);        
            LOGGER.info("Demo trainee -> username={}", createdTrainee.getUserName());
        }
    }
}
