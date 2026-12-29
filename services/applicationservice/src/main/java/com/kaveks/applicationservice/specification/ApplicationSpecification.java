
package com.kaveks.applicationservice.specification;

import com.kaveks.applicationservice.model.Application;
import com.kaveks.applicationservice.payload.CompanyApplicationFilterRequest;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public final class ApplicationSpecification {

    private ApplicationSpecification() {
    }

    public static Specification<Application> filterApplications(
            List<Long> companyIds,
            CompanyApplicationFilterRequest filters
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Companies owned by the authenticated employer
            predicates.add(
                    root.get("companyId").in(companyIds)
            );

            // Job filter
            if (filters.getJobId() != null) {
                predicates.add(
                        cb.equal(root.get("jobId"), filters.getJobId())
                );
            }

            // Application status
            if (filters.getStatus() != null) {
                predicates.add(
                        cb.equal(root.get("status"), filters.getStatus())
                );
            }

            // Starred applications
            if (filters.getIsStarred() != null) {
                predicates.add(
                        cb.equal(
                                root.get("isStarred"),
                                filters.getIsStarred()
                        )
                );
            }

            // AI shortlist status
            if (filters.getAiShortlistStatus() != null) {
                predicates.add(
                        cb.equal(
                                root.get("aiShortlistStatus"),
                                filters.getAiShortlistStatus()
                        )
                );
            }

            // Minimum AI score
            if (filters.getMinAiScore() != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("aiScore"),
                                filters.getMinAiScore()
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
