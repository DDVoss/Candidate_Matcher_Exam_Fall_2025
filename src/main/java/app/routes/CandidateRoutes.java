package app.routes;

import app.controllers.impl.CandidateController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class CandidateRoutes {
    private final CandidateController candidateController = new CandidateController();

    protected EndpointGroup getRoutes() {
        return () -> {
            // Specialized Endpoints
            put("/{candidateId}/skills/{skillId}", candidateController::assignSkillToCandidate, Role.USER);

            // CRUD endpoints
            get("/", candidateController::readAll, Role.ANYONE);
            post("/", candidateController::create, Role.USER);

            // Read, Update, Delete by ID
            get("/{id}", candidateController::read, Role.ANYONE);
            put("/{id}", candidateController::update, Role.USER);
            delete("/{id}", candidateController::delete, Role.USER);
        };
    }
}
