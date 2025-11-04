package app.routes;

import app.controllers.impl.CandidateController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class DomRoutes {
    private final CandidateController candidateController = new CandidateController();

    protected EndpointGroup getRoutes() {
        return () -> {
            get("/", candidateController::readAll, Role.ANYONE);
            get("/{id}", candidateController::read, Role.ANYONE);
            post("/", candidateController::create, Role.USER);
            put("/{id}", candidateController::update, Role.USER);
            delete("/{id}", candidateController::delete, Role.USER);
        };
    }
}
