package app.routes;

import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;
import app.controllers.impl.SkillController;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Routes {

    private final SkillRoutes skillRoutes = new SkillRoutes();
    private final CandidateRoutes candidateRoutes = new CandidateRoutes();
    private final SkillController skillController = new SkillController();

    public EndpointGroup getRoutes() {
        return () -> {
            get("/", ctx -> ctx.result("Welcome to the API"));
            post("/populate", skillController::populate, Role.ANYONE);
            path("/skills", skillRoutes.getRoutes());
            path("/candidates", candidateRoutes.getRoutes());
        };
    }
}
