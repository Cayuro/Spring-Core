package config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import facade.ApplicationFacade;

@SpringJUnitWebConfig(classes = { ApplicationConfig.class, WebConfig.class })
class WebConfigTest {
    @Autowired 
    private WebApplicationContext context;

    @Test 
    void mvcInfraAndFacadeAreWired() {
        assertNotNull(context.getBean(RequestMappingHandlerMapping.class));
        assertNotNull(context.getBean("requestMappingHandlerAdapter"));
        assertNotNull(context.getBean("handlerExceptionResolver"));
        assertNotNull(context.getBean(ApplicationFacade.class));
    }


    @Test 
    void urlNotFound() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(get("/non-existent"))
                .andExpect(status().isNotFound());
    }


}
