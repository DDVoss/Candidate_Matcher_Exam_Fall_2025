package app.entities;

import app.dtos.SkillDTO;
import app.enums.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "skill")

public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skill_id", nullable = false, unique = true)
    private Integer id;

    @Setter
    @Column(name = "skill_name", nullable = false, unique = true, length = 100)
    private String name;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "skill_category", nullable = false)
    private Category category;

    @Setter
    @Column(name = "skill_description", nullable = false, length = 500)
    private String description;

    @Setter
    @ManyToOne
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    public void assignCandidate(Candidate candidate) {
        if (this.candidate != null) {
            this.candidate.getSubEntities().remove(this);
        }
        this.candidate = candidate;
        if (candidate != null) {
            candidate.getSubEntities().add(this);
        }
    }


    public Skill(String name, Category category, String description, Candidate candidate) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.candidate = candidate;
    }

    public Skill(SkillDTO skillDTO) {
        this.id = skillDTO.getId();
        this.name = skillDTO.getName();
        this.category = skillDTO.getCategory();
        this.description = skillDTO.getDescription();
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o == null || getClass() != o.getClass())) return false;

        Skill skill = (Skill) o;
        return Objects.equals(name, skill.name) &&
                Objects.equals(category, skill.category) &&
                Objects.equals(description, skill.description) &&
                Objects.equals(candidate, skill.candidate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, category, description, candidate);
    }
}
