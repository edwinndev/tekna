package com.tekna.api.specification;

import com.tekna.api.dto.StockMovementFilterInput;
import com.tekna.api.entity.StockMovement;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class StockMovementSpecification {

    private StockMovementSpecification() {
    }

    public static Specification<StockMovement> withFilter(StockMovementFilterInput filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getInventoryMovementId() != null) {
                predicates.add(cb.equal(root.get("inventoryMovement").get("id"), filter.getInventoryMovementId()));
            }

            if (filter.getProductId() != null) {
                predicates.add(cb.equal(root.get("product").get("id"), filter.getProductId()));
            }

            if (filter.getWarehouseId() != null) {
                predicates.add(cb.equal(root.get("warehouse").get("id"), filter.getWarehouseId()));
            }

            if (filter.getMovementType() != null) {
                predicates.add(cb.equal(root.get("inventoryMovement").get("movementType"), filter.getMovementType()));
            }

            if (filter.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filter.getStartDate()));
            }

            if (filter.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), filter.getEndDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
