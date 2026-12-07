package config;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.SpringServletContainerInitializer;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Set;

public final class Application {
    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);
    private static final String DEFAULT_PORT = "8080";

    private Application() {
    }

    public static void main(String[] args) throws LifecycleException, IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", DEFAULT_PORT));
        String baseDir = Files.createTempDirectory("gym-crm-tomcat").toString();

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(baseDir);
        tomcat.setPort(port);
        tomcat.getConnector();

        Context context = tomcat.addContext("", baseDir);
        context.setParentClassLoader(Application.class.getClassLoader());
        // En un servidor externo Tomcat encuentra WebAppInitializer solo; aquí se lo damos a mano
        context.addServletContainerInitializer(new SpringServletContainerInitializer(),
                Set.<Class<?>>of(WebAppInitializer.class));

        tomcat.start();
        LOGGER.info("Gym CRM listening on http://localhost:{}", port);
        tomcat.getServer().await();
    }
}