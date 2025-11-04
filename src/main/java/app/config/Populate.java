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

