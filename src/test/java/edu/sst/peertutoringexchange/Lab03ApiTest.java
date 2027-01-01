package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab03-api;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class Lab03ApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @MockitoSpyBean TutorProfileRepository profiles;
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
        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(2));
        mvc.perform(get("/api/profiles/{id}", tutor)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.test"));
        mvc.perform(get("/api/profiles/search").param("tag", "JaVa")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
        mvc.perform(get("/api/profiles/search").param("tag", "jav")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/listings/{id}", offer)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offer)).andExpect(jsonPath("$.ownerId").value(tutor));
        mvc.perform(get("/api/listings/search").param("tag", "CoLlEcTiOnS")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "collection")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
        mvc.perform(get("/api/listings/by-owner/{ownerId}", tutor)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(offer));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", other)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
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
                .andExpect(jsonPath("$.content").isEmpty());
        mvc.perform(get("/api/listings/by-owner/{id}", second)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id));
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
                {"name":"Another tutor","email":"ASHA@example.test","bio":"Java basics","tags":[]}
                """)).andExpect(status().isConflict());
        mvc.perform(patch("/api/profiles/{id}", second).contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"ASHA@example.test"}
                """)).andExpect(status().isConflict());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":" ","email":"invalid","bio":"Java basics","tags":[]}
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

    @Test
    void allFiveCollectionsPageAfterFilteringAndSortById() throws Exception {
        long tutor = createProfile("asha@example.test");
        long other = createProfile("other@example.test");
        long first = createOffer(tutor);
        createOffer(other);
        long last = createOffer(tutor);
        checkPage("/api/profiles", null, tutor, other, 2);
        checkPage("/api/profiles/search", "  JaVa  ", tutor, other, 2);
        checkPage("/api/listings", null, first, null, 3);
        checkPage("/api/listings/search", "COLLECTIONS", first, null, 3);
        checkPage("/api/listings/by-owner/" + tutor, null, first, last, 2);

        mvc.perform(get("/api/profiles")).andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(10));
        mvc.perform(get("/api/listings/search").param("tag", "missing").param("page", "4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0)).andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true)).andExpect(jsonPath("$.last").value(true));
    }

    private void checkPage(String path, String tag, long first, Long second, int count) throws Exception {
        var request = get(path).param("size", "1");
        if (tag != null) request.param("tag", tag);
        mvc.perform(request).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(first))
                .andExpect(jsonPath("$.size").value(1)).andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.totalElements").value(count)).andExpect(jsonPath("$.totalPages").value(count))
                .andExpect(jsonPath("$.first").value(true)).andExpect(jsonPath("$.last").value(false));
        if (second != null) {
            mvc.perform(request.param("page", "1")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(second))
                    .andExpect(jsonPath("$.first").value(false)).andExpect(jsonPath("$.last").value(true));
        }
        for (int page : new int[]{99, Integer.MAX_VALUE}) {
            var outside = get(path).param("page", String.valueOf(page)).param("size", "2");
            if (tag != null) outside.param("tag", tag);
            mvc.perform(outside).andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty())
                    .andExpect(jsonPath("$.page").value(page)).andExpect(jsonPath("$.totalElements").value(count))
                    .andExpect(jsonPath("$.totalPages").value((count + 1) / 2))
                    .andExpect(jsonPath("$.first").value(false)).andExpect(jsonPath("$.last").value(true));
        }
    }

    @Test
    void invalidWritesReturnFieldErrorsAndPreserveData() throws Exception {
        long tutor = createProfile("asha@example.test");
        long offer = createOffer(tutor);
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":" a ","email":"bad","bio":" abc ","tags":["  "]}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists()).andExpect(jsonPath("$.errors.bio").exists())
                .andExpect(jsonPath("$.errors['tags[0]']").exists());
        mvc.perform(put("/api/listings/{id}", offer).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"New title","description":"Short","ownerId":0,"tags":[]}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.ownerId").exists());
        mvc.perform(patch("/api/profiles/{id}", tutor).contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"New name","bio":" abc "}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.bio").exists());
        mvc.perform(patch("/api/listings/{id}", offer).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"New title","ownerId":999999}
                """)).andExpect(status().isNotFound()).andExpect(jsonPath("$.errors").isEmpty());
        mvc.perform(get("/api/profiles/{id}", tutor)).andExpect(jsonPath("$.name").value("Asha Rao"));
        mvc.perform(get("/api/listings/{id}", offer)).andExpect(jsonPath("$.title").value("Java collections practice"));
        mvc.perform(patch("/api/listings/{id}", offer).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags[0]").value("collections"));
        mvc.perform(patch("/api/profiles/{id}", tutor).contentType(MediaType.APPLICATION_JSON)
                .content("{\"tags\":[],\"name\":\"  Al  \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags").isEmpty()).andExpect(jsonPath("$.name").value("Al"));
    }

    @Test
    void malformedInputAndInvalidParametersHaveStructuredErrors() throws Exception {
        mvc.perform(get("/api/profiles/0")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.id").exists());
        mvc.perform(get("/api/listings/by-owner/-1")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ownerId").exists());
        mvc.perform(get("/api/listings").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.page").exists())
                .andExpect(jsonPath("$.errors.size").exists());
        mvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.tag").exists());
        mvc.perform(get("/api/listings/search").param("tag", "x".repeat(41))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());
        mvc.perform(get("/api/profiles").param("size", "bad")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.size").exists());
        for (String body : new String[]{"{", "{} {}", "{\"tags\":[3]}", "{\"ownerId\":1.5}", "{\"title\":null}"}) {
            mvc.perform(patch("/api/listings/1").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.path").value("/api/listings/1")).andExpect(jsonPath("$.errors").isMap());
        }
        mvc.perform(delete("/api/profiles/1")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("bad"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void blankPagingIsInvalidOnEveryCollectionRoute() throws Exception {
        long id = createProfile("asha@example.test");
        for (String path : new String[]{"/api/profiles", "/api/profiles/search",
                "/api/listings", "/api/listings/search", "/api/listings/by-owner/" + id}) {
            for (String key : new String[]{"page", "size"}) {
                for (String value : new String[]{"", "  "}) {
                    mvc.perform(get(path).param("tag", "java").param(key, value))
                            .andExpect(status().isBadRequest())
                            .andExpect(jsonPath("$.errors." + key).isString());
                }
            }
        }
    }

    @Test
    void validatesBoundariesAfterTrimmingAndRejectsInvalidArrays() throws Exception {
        String name = "a".repeat(100);
        String bio = "b".repeat(1000);
        String tag = "c".repeat(40);
        String body = mapper.writeValueAsString(java.util.Map.of(
                "name", " " + name + " ", "bio", " " + bio + " ", "email", " asha@example.test ",
                "tags", java.util.Collections.nCopies(10, " " + tag + " ")));
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.bio").value(bio)).andExpect(jsonPath("$.tags[0]").value(tag));
        long id = createProfile("other@example.test");
        long offer = createOffer(id);
        for (var fields : java.util.List.of(
                java.util.Map.of("title", name + "a"),
                java.util.Map.of("description", bio + "b"),
                java.util.Map.of("tags", java.util.List.of(tag + "c")),
                java.util.Map.of("tags", java.util.Collections.nCopies(11, "java")))) {
            mvc.perform(patch("/api/listings/{id}", offer).contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(fields)))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/listings/{id}", offer)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.tags[0]").value("collections"));
        mvc.perform(get("/api/profiles").param("size", "100")).andExpect(status().isOk());
        mvc.perform(get("/api/profiles").param("page", "2147483647"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void unexpectedFailureReturnsSafeError() throws Exception {
        doThrow(new IllegalStateException("private database details")).when(profiles).findById(1L);
        mvc.perform(get("/api/profiles/1")).andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {"status":500,"message":"Internal server error","path":"/api/profiles/1","errors":{}}
                        """, true));
    }
}
