package com.tekna.api.specification;

import com.tekna.api.dto.InventoryMovementFilterInput;
import com.tekna.api.entity.InventoryMovement;
import com.tekna.api.entity.StockMovement;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class InventoryMovementSpecification {

    private InventoryMovementSpecification() {
    }

    public static Specification<InventoryMovement> withFilter(InventoryMovementFilterInput filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getProductId() != null) {
                query.distinct(true);
                Join<InventoryMovement, StockMovement> itemsJoin = root.join("items");
                predicates.add(cb.equal(itemsJoin.get("product").get("id"), filter.getProductId()));
            }

            if (filter.getSupplierId() != null) {
                predicates.add(cb.equal(root.get("supplier").get("id"), filter.getSupplierId()));
            }

            if (filter.getWarehouseId() != null) {
                predicates.add(cb.equal(root.get("warehouse").get("id"), filter.getWarehouseId()));
            }

            if (filter.getUserId() != null) {
                predicates.add(cb.equal(root.get("user").get("id"), filter.getUserId()));
            }

            if (filter.getMovementType() != null) {
                predicates.add(cb.equal(root.get("movementType"), filter.getMovementType()));
            }

            if (filter.getDocumentNumber() != null && !filter.getDocumentNumber().trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("documentNumber")), "%" + filter.getDocumentNumber().trim().toLowerCase() + "%"));
            }

            if (filter.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("movementDate"), filter.getStartDate()));
            }

            if (filter.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("movementDate"), filter.getEndDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
