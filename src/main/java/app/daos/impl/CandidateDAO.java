package app.daos.impl;

import app.daos.IDAO;
import app.dtos.CandidateDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.enums.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class CandidateDAO implements IDAO<CandidateDTO, Integer> {

    private static CandidateDAO instance;
    private static EntityManagerFactory emf;

    public static CandidateDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new CandidateDAO();
        }
        return instance;
    }


    @Override
    public CandidateDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            Candidate candidate = em.find(Candidate.class, id);
            if (candidate != null) {
                return new CandidateDTO(candidate);
            } else {
                return null;
            }
        }
    }

    @Override
    public List<CandidateDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<CandidateDTO> query = em.createQuery("SELECT new app.dtos.CandidateDTO(g) FROM Candidate g", CandidateDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public CandidateDTO create(CandidateDTO candidateDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate candidate = new Candidate(candidateDTO);
            em.persist(candidate);
            em.getTransaction().commit();
            return new CandidateDTO(candidate);
        }
    }

    @Override
    public CandidateDTO update(Integer integer, CandidateDTO candidateDTO) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate candidate = em.find(Candidate.class, integer);
            candidate.setName(candidateDTO.getName());
            candidate.setPhone(candidateDTO.getPhone());
            candidate.setEducationBackground(candidateDTO.getEducationBackground());
            Candidate mergedCandidate = em.merge(candidate);
            em.getTransaction().commit();
            return mergedCandidate != null ? new CandidateDTO(mergedCandidate) : null;
        }
    }

    @Override
    public void delete(Integer integer) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate candidate = em.find(Candidate.class, integer);
            if (candidate != null) {
                em.remove(candidate);
            }
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        try (EntityManager em = emf.createEntityManager()) {
            Candidate candidate = em.find(Candidate.class, integer);
            return candidate != null;

        }
    }

    public boolean AssignSkillToCandidate(Integer candidateId, Integer skillId) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Candidate candidate = em.find(Candidate.class, candidateId);
            Skill skill = em.find(Skill.class, skillId);

            if (skill == null || candidate == null) {
                em.getTransaction().commit();
                return false;
            }

            candidate.addSkill(skill);
            em.merge(candidate);
            em.getTransaction().commit();
            return true;
        }
    }

    public List<CandidateDTO> findCandidatesBySkillCategory(Category category) {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<CandidateDTO> query = em.createQuery(
                    "SELECT DISTINCT new app.dtos.CandidateDTO(c) FROM Candidate c JOIN c.skills s WHERE s.category = :category",
                    CandidateDTO.class
            );
            query.setParameter("category", category);
            return query.getResultList();
        }
    }

}

