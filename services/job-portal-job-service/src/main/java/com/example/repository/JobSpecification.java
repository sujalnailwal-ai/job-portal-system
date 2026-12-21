package com.example.repository;

import com.example.domain.JobStatus;
import com.example.model.Job;
import com.example.model.JobSkill;
import com.example.model.JobTag;
import com.example.payload.JobSearchRequest;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class JobSpecification {
    private JobSpecification() {}

    public static Specification<Job> build(JobSearchRequest req) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            JobStatus status = req.getJobStatus() != null ? req.getJobStatus() : JobStatus.OPEN;
            predicates.add(cb.equal(root.get("jobStatus"), status));

            boolean needsDistinct = false;

            if (req.getKeyword() != null && !req.getKeyword().isBlank()) {
                String pattern = "%" + req.getKeyword().trim().toLowerCase() + "%";
                Join<Job, JobSkill> skillJoin = root.join("skills", JoinType.LEFT);
                Join<Job, JobTag> tagJoin = root.join("tags", JoinType.LEFT);
                needsDistinct = true;

                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("requirements")), pattern),
                        cb.like(cb.lower(root.get("responsibilities")), pattern),
                        cb.like(cb.lower(skillJoin.get("name")), pattern),
                        cb.like(cb.lower(tagJoin.get("name")), pattern)
                ));
            }

            if (req.getJobType() != null) {
                predicates.add(cb.equal(root.get("jobType"), req.getJobType()));
            }
            if (req.getWorkMode() != null) {
                predicates.add(cb.equal(root.get("workMode"), req.getWorkMode()));
            }
            if (req.getExperienceLevel() != null) {
                predicates.add(cb.equal(root.get("experienceLevel"), req.getExperienceLevel()));
            }
            if (req.getCompanyId() != null) {
                predicates.add(cb.equal(root.get("companyId"), req.getCompanyId()));
            }
            if (req.getCategoryId() != null) {
                predicates.add(cb.equal(root.get("jobCategory").get("id"), req.getCategoryId()));
            }
            if (req.getSkillIds() != null && !req.getSkillIds().isEmpty()) {
                Join<Job, JobSkill> skillIdJoin = root.join("skills", JoinType.INNER);
                predicates.add(skillIdJoin.get("id").in(req.getSkillIds()));
                needsDistinct = true;
            }
            if (req.getTagIds() != null && !req.getTagIds().isEmpty()) {
                Join<Job, JobTag> tagIdJoin = root.join("tags", JoinType.INNER);
                predicates.add(tagIdJoin.get("id").in(req.getTagIds()));
                needsDistinct = true;
            }
            if (req.getLocation() != null && !req.getLocation().isBlank()) {
                String pattern = "%" + req.getLocation().trim().toLowerCase() + "%";
                Path<String> city = root.get("location").get("city");
                Path<String> state = root.get("location").get("state");
                Path<String> country = root.get("location").get("country");

                predicates.add(cb.or(
                        cb.like(cb.lower(city), pattern),
                        cb.like(cb.lower(state), pattern),
                        cb.like(cb.lower(country), pattern)
                ));
            }

            if (req.getMinSalary() != null) {
                Path<java.math.BigDecimal> minSal = root.get("salaryRange").get("minSalary");
                Path<java.math.BigDecimal> maxSal = root.get("salaryRange").get("maxSalary");
                predicates.add(cb.or(
                        cb.greaterThanOrEqualTo(maxSal, req.getMinSalary()),
                        cb.and(cb.isNull(maxSal), cb.greaterThanOrEqualTo(minSal, req.getMinSalary()))
                ));
            }
            if (req.getMaxSalary() != null) {
                Path<java.math.BigDecimal> minSal = root.get("salaryRange").get("minSalary");
                Path<java.math.BigDecimal> maxSal = root.get("salaryRange").get("maxSalary");
                predicates.add(cb.or(
                        cb.lessThanOrEqualTo(minSal, req.getMaxSalary()),
                        cb.and(cb.isNull(minSal), cb.lessThanOrEqualTo(maxSal, req.getMaxSalary()))
                ));
            }
            if (req.getMinOpenings() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("openings"), req.getMinOpenings()));
            }
            if (req.getMaxOpenings() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("openings"), req.getMaxOpenings()));
            }

            if (needsDistinct && query != null) {
                query.distinct(true);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
