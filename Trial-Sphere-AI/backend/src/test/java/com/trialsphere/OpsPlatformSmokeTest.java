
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

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:testdb_ops;DB_CLOSE_DELAY=-1;MODE=PostgreSQL","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class OpsPlatformSmokeTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    String token() throws Exception {
        String body = om.writeValueAsString(Map.of("email","admin@trialsphere.ai","password","Admin@123"));
        String res = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return om.readTree(res).get("token").asText();
    }

    @Test
    void opsAndPlatformEndpointsWork() throws Exception {
        String t = token();
        mvc.perform(get("/api/ops/summary").header("Authorization","Bearer "+t)).andExpect(status().isOk()).andExpect(jsonPath("$.studies").exists());
        mvc.perform(get("/api/ops/tasks").header("Authorization","Bearer "+t)).andExpect(status().isOk());
        mvc.perform(post("/api/ops/tasks").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("title","Smoke task","status","OPEN","priority","HIGH"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").exists());

        mvc.perform(get("/api/platform/edc/forms").header("Authorization","Bearer "+t)).andExpect(status().isOk());
        String formRes = mvc.perform(post("/api/platform/edc/forms").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("name","Smoke Form","versionLabel","v1","status","DRAFT"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").exists()).andReturn().getResponse().getContentAsString();
        long formId = om.readTree(formRes).get("id").asLong();
        mvc.perform(post("/api/platform/edc/fields").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("form", Map.of("id", formId), "label","Participant Age","fieldKey","age","fieldType","NUMBER","requiredField",true,"sortOrder",1))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").exists());
        mvc.perform(post("/api/platform/edc/submissions").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("form", Map.of("id", formId), "status","SUBMITTED","dataJson","{}"))))
                .andExpect(status().isBadRequest());
        String subRes = mvc.perform(post("/api/platform/edc/submissions").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("form", Map.of("id", formId), "status","SUBMITTED","dataJson","{\"age\":30}"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").exists()).andReturn().getResponse().getContentAsString();
        long subId = om.readTree(subRes).get("id").asLong();
        mvc.perform(post("/api/platform/edc/submissions/"+subId+"/review").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("status","REVIEWED","note","Looks good","reviewer","qa@trialsphere.ai"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REVIEWED"));
        mvc.perform(post("/api/platform/edc/submissions/"+subId+"/lock").header("Authorization","Bearer "+t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("LOCKED"));
        mvc.perform(post("/api/platform/edc/submissions").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("id", subId, "form", Map.of("id", formId), "status","SUBMITTED","dataJson","{\"age\":31}"))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/platform/edc/forms/"+formId+"/publish").header("Authorization","Bearer "+t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PUBLISHED"));
        mvc.perform(get("/api/platform/tmf/completeness").header("Authorization","Bearer "+t)).andExpect(status().isOk()).andExpect(jsonPath("$.completenessPercent").exists());
        mvc.perform(get("/api/platform/network").header("Authorization","Bearer "+t)).andExpect(status().isOk()).andExpect(jsonPath("$.nodes").exists());
        mvc.perform(get("/api/reports/studies.csv").header("Authorization","Bearer "+t)).andExpect(status().isOk());
    }
}
