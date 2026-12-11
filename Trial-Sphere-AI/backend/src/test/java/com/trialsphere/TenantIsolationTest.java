
package com.trialsphere;

import com.fasterxml.jackson.databind.JsonNode;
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

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:testdb_tenant;DB_CLOSE_DELAY=-1;MODE=PostgreSQL","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class TenantIsolationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    static class AuthInfo { String token; long orgId; AuthInfo(String t,long o){token=t;orgId=o;} }
    AuthInfo register(String email, String org) throws Exception {
        String reg = om.writeValueAsString(Map.of("fullName","User "+org,"email",email,"password","Pass@123","organizationName",org,"roles", new String[]{"STUDY_MANAGER"}));
        String res = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(reg)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode n = om.readTree(res);
        return new AuthInfo(n.get("token").asText(), n.get("organizationId").asLong());
    }
    long createStudy(String token, long orgId, String code) throws Exception {
        String body = om.writeValueAsString(Map.of("code",code,"title","Study "+code,"phase","II","status","PLANNED","targetEnrollment",50,"organization", Map.of("id",orgId)));
        String res = mvc.perform(post("/api/studies").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return om.readTree(res).get("id").asLong();
    }

    @Test
    void userCannotReadOtherOrganizationStudy() throws Exception {
        AuthInfo a1 = register("t1@ts.ai","Org One");
        AuthInfo a2 = register("t2@ts.ai","Org Two");
        long s1 = createStudy(a1.token, a1.orgId, "TS-ISO-1");
        long s2 = createStudy(a2.token, a2.orgId, "TS-ISO-2");

        mvc.perform(get("/api/studies/"+s1).header("Authorization","Bearer "+a2.token))
                .andExpect(status().isForbidden());

        String list = mvc.perform(get("/api/studies").header("Authorization","Bearer "+a2.token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode arr = om.readTree(list);
        boolean containsS1 = false; boolean containsS2 = false;
        for (JsonNode n: arr) { if (n.get("id").asLong()==s1) containsS1=true; if (n.get("id").asLong()==s2) containsS2=true; }
        org.junit.jupiter.api.Assertions.assertFalse(containsS1);
        org.junit.jupiter.api.Assertions.assertTrue(containsS2);
    }
}
