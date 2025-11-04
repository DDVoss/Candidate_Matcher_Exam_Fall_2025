import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import app.daos.impl.CandidateDAO;
import app.daos.impl.SkillDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import dk.bugelhartmann.UserDTO;
import io.javalin.Javalin;
import io.restassured.RestAssured;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)

public class CandidateApiTest {

    private Javalin app;
    private static EntityManagerFactory emf;
    private static SkillDAO skillDAO;
    private static CandidateDAO candidateDAO;
    private SkillDTO createdSub;
    private String authToken;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @BeforeAll
    void setUp()  {
        // Setup database
        HibernateConfig.setTest(true);
        emf = HibernateConfig.getEntityManagerFactoryForTest();
        skillDAO = SkillDAO.getInstance(emf);
        candidateDAO = CandidateDAO.getInstance(emf);

        // Start Javalin app
        app = ApplicationConfig.startServer(7070);
        RestAssured.baseURI = "http://localhost:7070";

        // Register user once and store token
        UserDTO userDTO = new UserDTO("testuser", "testpass");
        authToken = given()
                .contentType("application/json")
                .body(userDTO)
                .when()
                .post("/api/v1/auth/register")
                .then()
                .statusCode(201)
                .extract()
                .path("token");

    }
    @BeforeEach
    void setUpEachTest() {
        // Ensure EMF is open (recreate if needed)
        if (emf == null || !emf.isOpen()) {
            emf = HibernateConfig.getEntityManagerFactoryForTest();
            skillDAO = SkillDAO.getInstance(emf);
        }

        // Clear database before each test
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            em.createNativeQuery("TRUNCATE TABLE user_roles CASCADE").executeUpdate();
            em.createNativeQuery("TRUNCATE TABLE users CASCADE").executeUpdate();
            em.createNativeQuery("TRUNCATE TABLE roles RESTART IDENTITY CASCADE").executeUpdate();
            em.createNativeQuery("TRUNCATE TABLE candidate RESTART IDENTITY CASCADE").executeUpdate();
            em.createNativeQuery("TRUNCATE TABLE skill RESTART IDENTITY CASCADE").executeUpdate();
            em.getTransaction().commit();
        }

        // Populate demo data
        skillDAO.populate();

    }

    @Test
    void testReadById() {
        given()
                .when()
                .get("/api/v1/candidates/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1));

    }

    @Test
    void testReadAll() {
        given()
                .when()
                .get("/api/v1/candidates")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    void testCreateDomEntity() {
        CandidateDTO newDom = new CandidateDTO(null, "Test Dom", 78945632, "Test Background", null);

        given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + authToken)
                .body(newDom)
                .when()
                .post("/api/v1/candidates")
                .then()
                .statusCode(201)
                .body("name", equalTo("Test Dom"));
    }

    @Test
    void testUpdateDomEntity()  {
        CandidateDTO newDom = new CandidateDTO(null, "Test Dom", 78945632, "Test Background", null);

        int createdId = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + authToken)
                .body(newDom)
                .when()
                .post("/api/v1/candidates")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        CandidateDTO updatedDom = new CandidateDTO(null, "Test Dom - updated", 99887766, "Test Background - updated", null);

        given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + authToken)
                .body(updatedDom)
                .when()
                .put("/api/v1/candidates/" + createdId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Test Dom - updated"))
                .body("phone", equalTo(99887766))
                .body("educationBackground", equalTo("Test Background - updated"));
    }

    @Test
    void testAssignSkillToCandidate() {
        // Create a new candidate
        CandidateDTO newCandidate = new CandidateDTO(null, "Test Candidate", 12345678, "Bachelor in IT", null);

        int candidateId = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + authToken)
                .body(newCandidate)
                .when()
                .post("/api/v1/candidates")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Get an existing skill ID from the populated data (Java skill should have ID 1)
        int skillId = 1;

        // Assign the skill to the candidate
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .put("/api/v1/candidates/" + candidateId + "/skills/" + skillId)
                .then()
                .statusCode(200)
                .body(equalTo("Skill assigned to candidate successfully"));

        // Verify by getting the candidate
        given()
                .when()
                .get("/api/v1/candidates/" + candidateId)
                .then()
                .statusCode(200)
                .body("skills.size()", equalTo(1))
                .body("skills[0].id", equalTo(skillId));
    }


    @Test
    void testDeleteDomEntity() {
        CandidateDTO newDom = new CandidateDTO(null, "Test Dom", 78945632, "Test Background", null);

        int createdId = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + authToken)
                .body(newDom)
                .when()
                .post("/api/v1/candidates")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .delete("/api/v1/candidates/" + createdId)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/api/v1/candidates/" + createdId)
                .then()
                .statusCode(404);
    }


    @AfterAll
    void tearDown() {
        if (app != null) {
            ApplicationConfig.stopServer(app);
        }
        if (emf != null) {
            emf.close();
        }
    }
}