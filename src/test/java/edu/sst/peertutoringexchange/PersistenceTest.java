package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersistenceTest {
    @TempDir Path tempDir;

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(PeerTutoringExchangeApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + tempDir.resolve("lab02-db"),
                     "--spring.jpa.hibernate.ddl-auto=update");
    }

    @Test
    void dataAndOwnerRelationshipSurviveRestart() {
        Long tutorId;
        Long offerId;
        try (var context = start()) {
            var tutors = context.getBean(TutorProfileService.class);
            tutorId = tutors.create(new TutorProfileCreateRequest("Asha Rao", "asha@example.test",
                    "Teaches Java to beginners", List.of("java"))).id();
            var offers = context.getBean(TutoringOfferService.class);
            offerId = offers.create(new TutoringOfferCreateRequest("Java collections practice",
                    "Beginner exercises on lists and maps", List.of("collections"), tutorId)).id();
        }

        try (var context = start()) {
            var tutors = context.getBean(TutorProfileService.class);
            var offers = context.getBean(TutoringOfferService.class);
            assertEquals("Asha Rao", tutors.findById(tutorId).name());
            assertEquals(tutorId, offers.findById(offerId).ownerId());
            assertEquals(offerId, offers.findByOwnerId(tutorId, 0, 10).content().get(0).id());
            assertEquals(offerId, offers.searchByTag("COLLECTIONS", 0, 10).content().get(0).id());
        }
    }
}
