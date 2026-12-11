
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

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:testdb_tenant2;DB_CLOSE_DELAY=-1;MODE=PostgreSQL","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class TenantIsolationOpsPlatformTest {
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
    void opsAndPlatformRecordsAreOrgScoped() throws Exception {
        AuthInfo a1 = register("o1@ts.ai","Org A");
        AuthInfo a2 = register("o2@ts.ai","Org B");
        long s1 = createStudy(a1.token, a1.orgId, "TS-A-1");
        long s2 = createStudy(a2.token, a2.orgId, "TS-B-1");

        mvc.perform(post("/api/ops/tasks").header("Authorization","Bearer "+a1.token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("title","A task","status","OPEN","study", Map.of("id",s1))))).andExpect(status().isOk());
        mvc.perform(post("/api/ops/tasks").header("Authorization","Bearer "+a2.token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("title","B task","status","OPEN","study", Map.of("id",s2))))).andExpect(status().isOk());

        // cross-org create blocked
        mvc.perform(post("/api/ops/tasks").header("Authorization","Bearer "+a2.token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("title","Bad task","status","OPEN","study", Map.of("id",s1))))).andExpect(status().isForbidden());

        String listA = mvc.perform(get("/api/ops/tasks").header("Authorization","Bearer "+a1.token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode arrA = om.readTree(listA);
        boolean hasA=false, hasB=false;
        for(JsonNode n: arrA){ if("A task".equals(n.path("title").asText())) hasA=true; if("B task".equals(n.path("title").asText())) hasB=true; }
        org.junit.jupiter.api.Assertions.assertTrue(hasA); org.junit.jupiter.api.Assertions.assertFalse(hasB);

        // platform form isolation
        mvc.perform(post("/api/platform/edc/forms").header("Authorization","Bearer "+a1.token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("name","Form A","versionLabel","v1","status","DRAFT","study", Map.of("id",s1))))).andExpect(status().isOk());
        mvc.perform(post("/api/platform/edc/forms").header("Authorization","Bearer "+a2.token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("name","Form B","versionLabel","v1","status","DRAFT","study", Map.of("id",s2))))).andExpect(status().isOk());
        mvc.perform(post("/api/platform/edc/forms").header("Authorization","Bearer "+a2.token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("name","Bad Form","versionLabel","v1","status","DRAFT","study", Map.of("id",s1))))).andExpect(status().isForbidden());

        // org-scoped global ops records should not leak
        String wfRes = mvc.perform(post("/api/ops/workflows").header("Authorization","Bearer "+a1.token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(Map.of("name","OrgA WF","triggerType","QUERY_OPEN","actionType","NOTIFY","active",true)))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long wfId = om.readTree(wfRes).get("id").asLong();
        String wfListB = mvc.perform(get("/api/ops/workflows").header("Authorization","Bearer "+a2.token)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        boolean leaked=false; for(JsonNode n: om.readTree(wfListB)){ if(n.path("id").asLong()==wfId) leaked=true; }
        org.junit.jupiter.api.Assertions.assertFalse(leaked);
    }
}
