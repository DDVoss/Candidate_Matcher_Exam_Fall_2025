package app.config;


import app.entities.Candidate;
import app.entities.Skill;
import app.enums.Category;
import app.security.entities.User;
import app.security.entities.Role;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.Set;

public class Populate {
    public static void main(String[] args) {

        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();

        try (EntityManager em = emf.createEntityManager())  {
            em.getTransaction().begin();

            // Create Roles and Users
            Role adminRole = new Role("ADMIN");

            User adminUser = new User("admin", "test");

            // Assign admin role to admin user
            adminUser.addRole(adminRole);

            // Create Sample entities
            Candidate daniel = new Candidate("Daniel", 10121314,"Higher Computer Science");
            Set<Skill> danielSubEntities = getDanielsSkills(daniel);
            daniel.setSub(danielSubEntities);


            em.persist(adminRole);
            em.persist(adminUser);
            em.persist(daniel);


            em.getTransaction().commit();
        }

    }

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

}

