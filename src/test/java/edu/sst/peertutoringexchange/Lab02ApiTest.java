package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab02-api;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class Lab02ApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired TutorProfileRepository profiles;
    @Autowired TutoringOfferRepository offers;

    @BeforeEach
    void clearDatabase() {
        offers.deleteAll();
        profiles.deleteAll();
    }

    private long createProfile(String email) throws Exception {
        String body = """
                {"name":"Asha Rao","email":"%s","bio":"Teaches Java to beginners","tags":["java","JAVA","algorithms"]}
                """.formatted(email);
        String response = mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.tags.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("id").asLong();
    }

    private long createOffer(long ownerId) throws Exception {
        String body = """
                {"title":"Java collections practice","description":"Beginner exercises on lists and maps","tags":["collections"],"ownerId":%d}
                """.formatted(ownerId);
        String response = mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(ownerId))
                .andExpect(jsonPath("$.owner").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("id").asLong();
    }

    @Test
    void createListReadSearchAndFindOffersByOwner() throws Exception {
        long tutor = createProfile("asha@example.test");
        long offer = createOffer(tutor);
        long other = createProfile("other@example.test");
        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/profiles/{id}", tutor)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.test"));
        mvc.perform(get("/api/profiles/search").param("tag", "JaVa")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/profiles/search").param("tag", "jav")).andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/{id}", offer)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offer)).andExpect(jsonPath("$.ownerId").value(tutor));
        mvc.perform(get("/api/listings/search").param("tag", "CoLlEcTiOnS")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "collection")).andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", tutor)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(offer));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", other)).andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void putAndPatchProfilePreserveIdAndUnchangedFields() throws Exception {
        long id = createProfile("asha@example.test");
        mvc.perform(put("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Asha R","email":"ASHA@example.test","bio":"Teaches Python","tags":["python"]}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.tags[0]").value("python"));
        mvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"bio":"Teaches Python and Java"}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Asha R"))
                .andExpect(jsonPath("$.bio").value("Teaches Python and Java"))
                .andExpect(jsonPath("$.tags[0]").value("python"));
        mvc.perform(get("/api/profiles/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Teaches Python and Java"));
        mvc.perform(put("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Incomplete"}
                """)).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"bio":null}
                """)).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/profiles/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"bio":" "}
                """)).andExpect(status().isBadRequest());
    }

    @Test
    void putAndPatchOfferPreserveIdAndUnchangedFields() throws Exception {
        long first = createProfile("asha@example.test");
        long second = createProfile("new@example.test");
        long id = createOffer(first);
        mvc.perform(put("/api/listings/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Python basics","description":"Beginner Python practice","tags":["python"],"ownerId":%d}
                """.formatted(second))).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.ownerId").value(second));
        mvc.perform(patch("/api/listings/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Python loops"}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Python loops"))
                .andExpect(jsonPath("$.description").value("Beginner Python practice"))
                .andExpect(jsonPath("$.ownerId").value(second))
                .andExpect(jsonPath("$.tags[0]").value("python"));
        mvc.perform(get("/api/listings/by-owner/{id}", first)).andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mvc.perform(get("/api/listings/by-owner/{id}", second)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(patch("/api/listings/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"ownerId":null}
                """)).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/listings/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"ownerId":999999}
                """)).andExpect(status().isNotFound());
        mvc.perform(put("/api/listings/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Incomplete"}
                """)).andExpect(status().isBadRequest());
    }

    @Test
    void invalidInputMissingRecordsAndDuplicateEmails() throws Exception {
        long id = createProfile("asha@example.test");
        long second = createProfile("other@example.test");
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Another tutor","email":"ASHA@example.test","bio":"Java","tags":[]}
                """)).andExpect(status().isConflict());
        mvc.perform(patch("/api/profiles/{id}", second).contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"ASHA@example.test"}
                """)).andExpect(status().isConflict());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":" ","email":"invalid","bio":"Java","tags":[]}
                """)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/profiles/search").param("tag", " ")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Java","description":"Beginner Java","tags":[],"ownerId":999999}
                """)).andExpect(status().isNotFound());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Java","description":"Beginner Java","tags":[""],"ownerId":%d}
                """.formatted(id))).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/-1")).andExpect(status().isBadRequest());
    }
}
