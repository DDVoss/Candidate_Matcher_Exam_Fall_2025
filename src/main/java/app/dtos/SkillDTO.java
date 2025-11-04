package app.dtos;

import app.entities.Skill;
import app.enums.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor

public class SkillDTO {
    private Integer id;
    private String name;
    private Category category;
    private String description;
    private CandidateDTO candidate;


    public SkillDTO(Skill skill)   {
        this.id = skill.getId();
        this.name = skill.getName();
        this.category = skill.getCategory();
        this.description = skill.getDescription();
        this.candidate = skill.getCandidate() != null ? new CandidateDTO(skill.getCandidate()) : null;
    }

}
