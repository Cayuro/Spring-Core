package config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ApplicationMainTest {

    @Test
    void mainRunsAgainstTheTestDatabaseWithoutErrors() {
        assertDoesNotThrow(() -> Application.main(new String[0]));
    }
}
