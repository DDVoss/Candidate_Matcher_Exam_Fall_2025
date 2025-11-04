package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.CandidateDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.enums.Category;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class CandidateController implements IController<CandidateDTO, Integer> {

    private final CandidateDAO dao;

    public CandidateController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = CandidateDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).get();

        // DTO
        CandidateDTO candidateDTO = dao.read(id);

        // Response
        if (candidateDTO != null) {
            ctx.res().setStatus(200);
            ctx.json(candidateDTO, CandidateDTO.class);
        } else {
            ctx.res().setStatus(404);
            ctx.json("Candidate not found");
        }
    }

    @Override
    public void readAll(Context ctx) {
        String categoryParam = ctx.queryParam("category");

        if (categoryParam != null && !categoryParam.isEmpty()) {
            getCandidatesBySkillCategory(ctx);
        } else {
            List<CandidateDTO> candidateDTOList = dao.readAll();

            if (candidateDTOList != null && !candidateDTOList.isEmpty()) {
                ctx.res().setStatus(200);
                ctx.json(candidateDTOList, CandidateDTO.class);
            } else {
                ctx.res().setStatus(404);
                ctx.json("No candidates found");
            }
        }
    }


    @Override
    public void create(Context ctx) {
        // Request
        CandidateDTO jsonRequest = ctx.bodyAsClass(CandidateDTO.class);

        // DTO
        CandidateDTO candidateDTO = dao.create(jsonRequest);

        // Response
        ctx.res().setStatus(201);
        ctx.json(candidateDTO, CandidateDTO.class);
    }

    @Override
    public void update(Context ctx) {
        // Request
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();

        // DTO
        CandidateDTO candidateDTO = dao.update(id, validateEntity(ctx));

        // Response
        if (candidateDTO != null) {
            ctx.res().setStatus(200);
            ctx.json(candidateDTO, CandidateDTO.class);
        } else {
            ctx.res().setStatus(404);
            ctx.json("Candidate not found");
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
    public CandidateDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(CandidateDTO.class)
                .check(g -> g.getName() != null && !g.getName().isEmpty(), "Guide name must not be empty")
                .check(g -> g.getPhone() >= 0, "Phone number must not be null or negative")
                .check(g -> g.getEducationBackground() != null && !g.getEducationBackground().isEmpty(), "Education background must not be empty")
                .get();
    }

    public void assignSkillToCandidate(Context ctx) {
        // Request
        int skillId = ctx.pathParamAsClass("skillId", Integer.class).check(this::validatePrimaryKey, "Not a valid trip id").get();
        int candidateId = ctx.pathParamAsClass("candidateId", Integer.class).get();

        // Assign guide to trip
        boolean success = dao.AssignSkillToCandidate(candidateId, skillId);

        // Response
        if (success) {
            ctx.res().setStatus(200);
            ctx.json("Skill assigned to candidate successfully");
        } else {
            ctx.res().setStatus(404);
            ctx.json("Skill or candidate not found");
        }
    }

    public void getCandidatesBySkillCategory(Context ctx) {
        String categoryParam = ctx.queryParam("category");

        try {
            Category category = Category.valueOf(categoryParam.toUpperCase());

            List<CandidateDTO> candidates = dao.findCandidatesBySkillCategory(category);

            if (candidates != null && !candidates.isEmpty()) {
                ctx.res().setStatus(200);
                ctx.json(candidates, CandidateDTO.class);
            } else {
                ctx.res().setStatus(404);
                ctx.json("No candidates found for category: " + category);
            }
        } catch (IllegalArgumentException e) {
            ctx.res().setStatus(400);
            ctx.json("Invalid category: " + categoryParam);
        }
    }

}
