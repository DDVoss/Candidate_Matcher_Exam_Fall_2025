package app.routes;

import app.controllers.impl.SkillController;
import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class SkillRoutes {

    private final SkillController skillController = new SkillController();

    protected EndpointGroup getRoutes() {

        return () -> {
            // Specialized Endpoints
            //get("/guide/totalprice", skillController::getTotalPriceOfTrips, Role.ANYONE);
            //put("/assign/{tripId}/guide/{guideId}", skillController::assignGuideToTrip, Role.USER);

            // CRUD Endpoints
            get("/", skillController::readAll, Role.ANYONE);
            post("/", skillController::create, Role.USER);

            // Read, Update, Delete by ID
            get("/{id}", skillController::read, Role.ANYONE);
            put("/{id}", skillController::update, Role.USER);
            delete("/{id}", skillController::delete, Role.USER);
        };
    }
}
