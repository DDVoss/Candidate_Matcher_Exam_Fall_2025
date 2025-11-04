package app.dtos;

import app.entities.Candidate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor

public class CandidateDTO {
    private Integer id;
    private String name;
    private Integer phone;
    private String educationBackground;
    private Set<SkillDTO> skills;

    public CandidateDTO(Candidate candidate) {
        this.id = candidate.getId();
        this.name = candidate.getName();
        this.phone = candidate.getPhone();
        this.educationBackground = candidate.getEducationBackground();
        this.skills = candidate.getSkills() != null
                ? candidate.getSkills().stream()
                .map(SkillDTO::new)
                .collect(Collectors.toSet())
                : null;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof CandidateDTO candidateDTO)) return false;

        return getId().equals(candidateDTO.getId());
    }

    @Override
    public int hashCode()
    {
        return getId().hashCode();
    }
}
