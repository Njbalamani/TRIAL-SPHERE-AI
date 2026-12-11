
package com.trialsphere;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:testdb2;DB_CLOSE_DELAY=-1;MODE=PostgreSQL","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class DashboardSmokeTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper om;

    @Test
    void dashboardRequiresAuthAndWorksWithToken() throws Exception {
        // register
        String reg = om.writeValueAsString(Map.of("fullName","Mgr","email","mgr@ts.ai","password","Pass@123","organizationName","Org","roles", new String[]{"STUDY_MANAGER"}));
        String res = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(reg)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = om.readTree(res).get("token").asText();

        mvc.perform(get("/api/dashboard/summary").header("Authorization","Bearer "+token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudies").exists());
    }
}
