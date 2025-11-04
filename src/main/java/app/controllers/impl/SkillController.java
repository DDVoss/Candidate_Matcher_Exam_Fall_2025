package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.SkillDAO;
import app.dtos.SkillDTO;
import app.enums.Category;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class SkillController implements IController<SkillDTO, Integer> {

    private final SkillDAO dao;

    public SkillController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = SkillDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();

        // DTO
        SkillDTO skillDTO = dao.read(id);

        // Response
        if (skillDTO != null) {
            ctx.res().setStatus(200);
            ctx.json(skillDTO, SkillDTO.class);
        } else {
            ctx.res().setStatus(404);
            ctx.json("Skill not found");
        }
    }

    @Override
    public void readAll(Context ctx) {
        String categoryParam = ctx.queryParam("category");

        if (categoryParam != null && !categoryParam.isEmpty())  {
            getSkillsByCategory(ctx);
        } else {
            // Request
            List<SkillDTO> skillDTOList = dao.readAll();

            // Response
            if (skillDTOList != null && !skillDTOList.isEmpty()) {
                ctx.res().setStatus(200);
                ctx.json(skillDTOList, SkillDTO.class);
            } else {
                ctx.res().setStatus(404);
                ctx.json("No trips found");
            }
        }
    }

    @Override
    public void create(Context ctx) {
        // Request
        SkillDTO jsonRequest = ctx.bodyAsClass(SkillDTO.class);

        // DTO
        SkillDTO skillDTO = dao.create(jsonRequest);

        // Response
        ctx.res().setStatus(201);
        ctx.json(skillDTO, SkillDTO.class);
    }

    @Override
    public void update(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();

        // DTO
        SkillDTO skillDTO = dao.update(id, validateEntity(ctx));

        // Response
        if (skillDTO != null) {
            ctx.res().setStatus(200);
            ctx.json(skillDTO, SkillDTO.class);
        } else {
            ctx.res().setStatus(404);
            ctx.json("Trip not found");
        }
    }

    @Override
    public void delete(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);

        // Response
        ctx.res().setStatus(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        return dao.validatePrimaryKey(integer);
    }

    @Override
    public SkillDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(SkillDTO.class)
                .check(h -> h.getName() != null && !h.getName().isEmpty(), "Trip name must be set")
                .check(h -> h.getCategory() != null, "Trip category must be set")
                .check(h -> h.getDescription() != null && !h.getDescription().isEmpty(), "Trip description must be set")
                .get();
    }


    public void populate(Context ctx) {
        dao.populate();
        ctx.res().setStatus(200);
        ctx.json("Trip data populated");
    }

    public void assignGuideToTrip(Context ctx) {
        // Request
        int tripId = ctx.pathParamAsClass("tripId", Integer.class).check(this::validatePrimaryKey, "Not a valid trip id").get();
        int guideId = ctx.pathParamAsClass("guideId", Integer.class).get();

        // Assign guide to trip
        boolean success = dao.AssignGuideToTrip(tripId, guideId);

        // Response
        if (success) {
            ctx.res().setStatus(200);
            ctx.json("Guide assigned to trip successfully");
        } else {
            ctx.res().setStatus(404);
            ctx.json("Trip or Guide not found");
        }
    }

    public void getTotalPriceOfTrips(Context ctx) {
        double totalPrice = dao.findTotalPriceForTrips();

        if (totalPrice >= 0) {
            ctx.res().setStatus(200);
            ctx.json("Total price of all trips: " + totalPrice);
        } else {
            ctx.res().setStatus(500);
            ctx.json("Error calculating total price");
        }
    }

    public void getSkillsByCategory(Context ctx) {
        // Request
        String categoryParam = ctx.queryParam("category");

        try {
            Category category = Category.valueOf(categoryParam.toUpperCase());

            // DTO
            List<SkillDTO> trips = dao.findAllSkillByCategory(category);

            //Response
            if (trips != null && !trips.isEmpty()) {
                ctx.res().setStatus(200);
                ctx.json(trips, SkillDTO.class);
            } else {
                ctx.res().setStatus(404);
                ctx.json("No trips found for category: " + category);
            }
        } catch (IllegalArgumentException e) {
            ctx.res().setStatus(400);
            ctx.json("Invalid category: " + categoryParam);
        }
    }
}
