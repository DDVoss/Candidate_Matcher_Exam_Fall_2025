package app.daos.impl;

import app.config.HibernateConfig;
import app.daos.IDAO;
import app.dtos.SkillDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.enums.Category;
import app.security.entities.Role;
import app.security.entities.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class SkillDAO implements IDAO<SkillDTO, Integer>  {

    private static SkillDAO instance;
    private static EntityManagerFactory emf;

    public static SkillDAO getInstance(EntityManagerFactory _emf) {
        emf = _emf;
        if (instance == null) {
            instance = new SkillDAO();
        }
        return instance;
    }


    @Override
    public SkillDTO read(Integer id) {
       try (EntityManager em = emf.createEntityManager()) {
           Skill skill = em.find(Skill.class, id);
           if (skill != null) {
               return new SkillDTO(skill);
           } else {
               return null;
           }
       }
    }

    @Override
    public List<SkillDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<SkillDTO> query = em.createQuery("SELECT new app.dtos.SkillDTO(t) FROM Skill t", SkillDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public SkillDTO create(SkillDTO skillDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill skill = new Skill(skillDTO);

            // Handle Dom assignment
//            if (skillDTO.getCandidate() != null && skillDTO.getCandidate().getId() != null) {
//                Candidate candidate = em.find(Candidate.class, skillDTO.getCandidate().getId());
//                if (candidate != null) {
//                    skill.setCandidate(candidate);
//                } else {
//                    throw new IllegalArgumentException("Guide with id " + skillDTO.getCandidate().getId() + " not found");
//                }
//            }

            em.persist(skill);
            em.getTransaction().commit();
            return new SkillDTO(skill);
        }
    }

    @Override
    public SkillDTO update(Integer integer, SkillDTO skillDTO) {
        try (EntityManager em = emf.createEntityManager())  {
            em.getTransaction().begin();
            Skill skill = em.find(Skill.class, integer);
            skill.setName(skillDTO.getName());
            skill.setCategory(skillDTO.getCategory());
            skill.setDescription(skillDTO.getDescription());
            Skill mergedSkill = em.merge(skill);
            em.getTransaction().commit();
            return mergedSkill != null ? new SkillDTO(mergedSkill) : null;
        }
    }

    @Override
    public void delete(Integer integer) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill skill = em.find(Skill.class, integer);
            if (skill != null) {
                em.remove(skill);
            }
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        try (EntityManager em = emf.createEntityManager())  {
            Skill skill = em.find(Skill.class, integer);
            return skill != null;
        }
    }

//    public boolean AssignGuideToTrip(Integer tripId, Integer guideId)   {
//        try (EntityManager em = emf.createEntityManager()) {
//            em.getTransaction().begin();
//
//            Skill skill = em.find(Skill.class, tripId);
//            Candidate candidate = em.find(Candidate.class, guideId);
//
//            if (skill == null || candidate == null) {
//                em.getTransaction().commit();
//                return false;
//            }
//
//            skill.assignCandidate(candidate);
//            em.merge(skill);
//            em.getTransaction().commit();
//            return true;
//        }
//    }

    public List<SkillDTO> findAllSkillByCategory(Category category)  {
        try (EntityManager em = emf.createEntityManager())  {
            TypedQuery <SkillDTO> query = em.createQuery(
                    "SELECT new app.dtos.SkillDTO(t) FROM Skill t WHERE t.category = :category", SkillDTO.class);
            query.setParameter("category", category);
            return query.getResultList();
        }
    }


    public void populate() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            // Create Roles and Users
            Role adminRole = new Role("ADMIN");
            User adminUser = new User("admin", "test");
            adminUser.addRole(adminRole);

            // Create and persist skills first
            Skill java = new Skill("Java", Category.PROG_LANG, "General-purpose programming language");
            Skill htmlCss = new Skill("HTML/CSS", Category.FRONTEND, "Front-end and UI-related technologies");
            Skill junit = new Skill("JUnit", Category.TESTING, "Tools and frameworks for testing and QA");
            Skill react = new Skill("React", Category.FRAMEWORK, "Application frameworks and libraries");
            Skill python = new Skill("Python", Category.PROG_LANG, "General-purpose programming language");

            em.persist(java);
            em.persist(htmlCss);
            em.persist(junit);
            em.persist(react);
            em.persist(python);

            // Create Candidates
            Candidate daniel = new Candidate("Daniel", 10121314, "Higher Computer Science");
            Candidate thomas = new Candidate("Thomas", 12131415, "Software Engineering");

            // Assign skills (now both can share Java!)
            daniel.addSkill(java);
            daniel.addSkill(htmlCss);
            daniel.addSkill(junit);

            thomas.addSkill(java);  // Same Java instance
            thomas.addSkill(react);
            thomas.addSkill(python);

            // Persist candidates
            em.persist(adminRole);
            em.persist(adminUser);
            em.persist(daniel);
            em.persist(thomas);

            em.getTransaction().commit();
        }
    }

}


    /*
    @NotNull
    private static Set<Skill> getDanielsSkills(Candidate daniel) {
        Skill skill1 = new Skill(
                "Java",
                Category.PROG_LANG,
                "General-purpose programming languages",
                daniel
        );

        Skill skill2 = new Skill(
                "HTML/CSS",
                Category.FRONTEND,
                "Front-end and UI-related technologies",
                daniel
        );

        Skill skill3 = new Skill(
                "JUnit",
                Category.TESTING,
                "Tools and frameworks for testing and QA",
                daniel
        );

        Skill[] skillArray = {skill1, skill2, skill3};
        return Set.of(skillArray);
    }

    @NotNull
    private static Set<Skill> getThomasSkills(Candidate thomas) {
        Skill skill1 = new Skill(
                "Phyton",
                Category.PROG_LANG,
                "General-purpose programming languages",
                thomas
        );

        Skill skill2 = new Skill(
                "Java",
                Category.PROG_LANG,
                "General-purpose programming languages",
                thomas
        );

        Skill skill3 = new Skill(
                "React",
                Category.FRAMEWORK,
                "Application frameworks and libraries",
                thomas
        );

        Skill[] skillArray = {skill1, skill2, skill3};
        return Set.of(skillArray);
    }

     */
