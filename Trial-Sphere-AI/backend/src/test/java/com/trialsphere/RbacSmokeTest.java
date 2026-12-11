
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

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:testdb3;DB_CLOSE_DELAY=-1;MODE=PostgreSQL","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class RbacSmokeTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper om;

    @Test
    void coordinatorCannotAccessAuditButAdminCan() throws Exception {
        String regCoord = om.writeValueAsString(Map.of("fullName","Coord","email","coord@ts.ai","password","Pass@123","organizationName","Org","roles", new String[]{"COORDINATOR"}));
        String coordRes = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(regCoord)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String coordToken = om.readTree(coordRes).get("token").asText();

        mvc.perform(get("/api/audit").header("Authorization","Bearer "+coordToken))
                .andExpect(status().isForbidden());

        String regAdmin = om.writeValueAsString(Map.of("fullName","Admin2","email","admin2@ts.ai","password","Pass@123","organizationName","Org","roles", new String[]{"ADMIN"}));
        String adminRes = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(regAdmin)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String adminToken = om.readTree(adminRes).get("token").asText();

        mvc.perform(get("/api/audit").header("Authorization","Bearer "+adminToken))
                .andExpect(status().isOk());
    }
}
