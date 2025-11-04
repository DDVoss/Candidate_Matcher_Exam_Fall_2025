package app.routes;

import app.security.enums.Role;
import io.javalin.apibuilder.EndpointGroup;
import app.controllers.impl.SkillController;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Routes {

    private final SubRoutes subRoutes = new SubRoutes();
    private final DomRoutes domRoutes = new DomRoutes();
    private final SkillController skillController = new SkillController();

    public EndpointGroup getRoutes() {
        return () -> {
            get("/", ctx -> ctx.result("Welcome to the API"));
            post("/populate", skillController::populate, Role.ANYONE);
            path("/trip", subRoutes.getRoutes());
            path("/guide", domRoutes.getRoutes());
        };
    }
}
