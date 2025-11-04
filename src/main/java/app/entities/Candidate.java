package app.entities;

import app.dtos.CandidateDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "candidate")

public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "candidate_id", nullable = false, unique = true)
    private Integer id;

    @Setter
    @Column(name = "candidate_name", nullable = false, length = 100)
    private String name;

    @Setter
    @Column(name = "candidate_phone", nullable = false, unique = true, length = 11)
    private Integer phone;

    @Setter
    @Column(name = "education_background", nullable = false)
    private String educationBackground;

    @OneToMany(mappedBy = "candidate", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Skill> subEntities = new HashSet<>();


    public void setSub(Set<Skill> subEntities)    {
        if (subEntities != null) {
            this.subEntities = subEntities;
            for (Skill skill : subEntities) {
                skill.setCandidate(this);
            }
        }
    }


    public void addTrip(Skill skill)  {
        if (skill != null) {
            this.subEntities.add(skill);
            skill.setCandidate(this);
        }
    }


    public Candidate(String name, Integer phone, String educationBackground) {
        this.name = name;
        this.phone = phone;
        this.educationBackground = educationBackground;
    }

    public Candidate(CandidateDTO candidateDTO) {
        this.id = candidateDTO.getId();
        this.name = candidateDTO.getName();
        this.phone = candidateDTO.getPhone();
        this.educationBackground = candidateDTO.getEducationBackground();
    }
}

