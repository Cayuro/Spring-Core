package controllers;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
public class SwaggerController {

    @GetMapping(value = "/openapi.yaml", produces = "application/yaml;charset=UTF-8")
    public String openApiSpec() throws IOException {
        return new ClassPathResource("openapi.yaml").getContentAsString(StandardCharsets.UTF_8);
    }

    @GetMapping(value = {"/swagger-ui", "/swagger-ui.html"}, produces = MediaType.TEXT_HTML_VALUE)
    public String swaggerUi() {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <title>Gym CRM - Swagger UI</title>
                  <link rel="stylesheet" href="https://unpkg.com/swagger-ui-dist@5/swagger-ui.css">
                </head>
                <body>
                  <div id="swagger-ui"></div>
                  <script src="https://unpkg.com/swagger-ui-dist@5/swagger-ui-bundle.js"></script>
                  <script>
                    window.onload = () => {
                      SwaggerUIBundle({
                        url: '/openapi.yaml',
                        dom_id: '#swagger-ui'
                      });
                    };
                  </script>
                </body>
                </html>
                """;
    }
}
