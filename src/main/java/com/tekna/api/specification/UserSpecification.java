package com.tekna.api.specification;

import com.tekna.api.dto.UserFilterInput;
import com.tekna.api.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class UserSpecification {

    private UserSpecification() {
    }

    public static Specification<User> withFilter(UserFilterInput filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getUsername() != null && !filter.getUsername().trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("username")), "%" + filter.getUsername().trim().toLowerCase() + "%"));
            }

            if (filter.getFirstName() != null && !filter.getFirstName().trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("firstName")), "%" + filter.getFirstName().trim().toLowerCase() + "%"));
            }

            if (filter.getLastName() != null && !filter.getLastName().trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("lastName")), "%" + filter.getLastName().trim().toLowerCase() + "%"));
            }

            if (filter.getRoleId() != null) {
                predicates.add(cb.equal(root.get("role").get("id"), filter.getRoleId()));
            }

            if (filter.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), filter.getIsActive()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
