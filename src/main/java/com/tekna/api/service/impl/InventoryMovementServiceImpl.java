package com.tekna.api.service.impl;

import com.tekna.api.common.exception.NotFoundException;
import com.tekna.api.common.exception.ProductNotFoundException;
import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateInventoryMovementInput;
import com.tekna.api.dto.CreateStockMovementItemInput;
import com.tekna.api.dto.InventoryMovementFilterInput;
import com.tekna.api.dto.InventoryMovementOutput;
import com.tekna.api.dto.UpdateInventoryMovementInput;
import com.tekna.api.entity.InventoryMovement;
import com.tekna.api.entity.MovementType;
import com.tekna.api.entity.Product;
import com.tekna.api.entity.StockMovement;
import com.tekna.api.entity.Supplier;
import com.tekna.api.entity.User;
import com.tekna.api.entity.Warehouse;
import com.tekna.api.mapper.InventoryMovementMapper;
import com.tekna.api.repository.InventoryMovementRepository;
import com.tekna.api.repository.ProductRepository;
import com.tekna.api.repository.SupplierRepository;
import com.tekna.api.repository.UserRepository;
import com.tekna.api.repository.WarehouseRepository;
import com.tekna.api.security.UserContext;
import com.tekna.api.service.AlertService;
import com.tekna.api.service.InventoryMovementService;
import com.tekna.api.specification.InventoryMovementSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryMovementServiceImpl implements InventoryMovementService {

    private final InventoryMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;
    private final InventoryMovementMapper movementMapper;
    private final AlertService alertService;

    @Override
    @Transactional
    public InventoryMovementOutput registerMovement(CreateInventoryMovementInput input) {
        UUID currentUserId = UserContext.getUserId();
        log.info("Registering {} inventory movement header with {} items", input.getMovementType(), input.getItems().size());

        Warehouse warehouse = warehouseRepository.findById(input.getWarehouseId())
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + input.getWarehouseId()));

        Supplier supplier = null;
        if (input.getSupplierId() != null) {
            supplier = supplierRepository.findById(input.getSupplierId())
                    .orElseThrow(() -> new NotFoundException("Supplier not found with id: " + input.getSupplierId()));
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + currentUserId));

        InventoryMovement movement = movementMapper.toEntity(input);
        movement.setWarehouse(warehouse);
        movement.setSupplier(supplier);
        movement.setUser(user);
        movement.setMovementDate(input.getMovementDate() != null ? input.getMovementDate() : Instant.now());
        movement.setCreatedBy(currentUserId);

        List<StockMovement> stockMovements = new ArrayList<>();
        for (CreateStockMovementItemInput itemInput : input.getItems()) {
            Product product = productRepository.findById(itemInput.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException(itemInput.getProductId()));

            int previousStock = product.getStock();
            input.getMovementType().applyToStock(product, itemInput.getQuantity());
            int newStock = product.getStock();

            if (input.getMovementType() == MovementType.ENTRY) {
                log.info("Inbound stock updated. Product: {}, Previous: {}, New: {}", product.getSku(), previousStock, newStock);
            } else if (input.getMovementType() == MovementType.EXIT) {
                log.info("Outbound stock updated. Product: {}, Previous: {}, New: {}", product.getSku(), previousStock, newStock);
                if (product.isLowStock()) {
                    alertService.checkAndGenerateAlert(product, newStock);
                }
            }

            product.setUpdatedBy(currentUserId);
            productRepository.save(product);

            StockMovement detail = new StockMovement();
            detail.setInventoryMovement(movement);
            detail.setProduct(product);
            detail.setWarehouse(warehouse);
            detail.setQuantity(itemInput.getQuantity());
            detail.setPreviousStock(previousStock);
            detail.setNewStock(newStock);
            detail.setUnitPrice(itemInput.getUnitPrice());
            detail.setCreatedBy(currentUserId);
            stockMovements.add(detail);
        }

        movement.setItems(stockMovements);
        InventoryMovement savedMovement = movementRepository.save(movement);
        return movementMapper.toOutput(savedMovement);
    }

    @Override
    @Transactional
    public InventoryMovementOutput update(UpdateInventoryMovementInput input) {
        log.info("Updating inventory movement header with id: {}", input.getId());

        InventoryMovement movement = movementRepository.findById(input.getId())
                .orElseThrow(() -> new NotFoundException("Inventory movement not found with id: " + input.getId()));

        Warehouse warehouse = warehouseRepository.findById(input.getWarehouseId())
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + input.getWarehouseId()));

        Supplier supplier = null;
        if (input.getSupplierId() != null) {
            supplier = supplierRepository.findById(input.getSupplierId())
                    .orElseThrow(() -> new NotFoundException("Supplier not found with id: " + input.getSupplierId()));
        }

        movementMapper.updateEntityFromInput(input, movement);
        movement.setWarehouse(warehouse);
        movement.setSupplier(supplier);
        if (input.getMovementDate() != null) {
            movement.setMovementDate(input.getMovementDate());
        }
        movement.setUpdatedBy(UserContext.getUserId());

        InventoryMovement updatedMovement = movementRepository.save(movement);
        return movementMapper.toOutput(updatedMovement);
    }

    @Override
    public InventoryMovementOutput getById(UUID id) {
        return movementRepository.findById(id)
                .map(movementMapper::toOutput)
                .orElseThrow(() -> new NotFoundException("Inventory movement not found with id: " + id));
    }

    @Override
    public PageOutput<InventoryMovementOutput> search(SearchInput<InventoryMovementFilterInput> input) {
        Sort sort = Sort.by(Sort.Direction.fromString(input.getSortDirection()), input.getSortBy());
        Pageable pageable = PageRequest.of(input.getPageNumber(), input.getPageSize(), sort);
        Specification<InventoryMovement> spec = InventoryMovementSpecification.withFilter(input.getFilter());

        Page<InventoryMovement> page = movementRepository.findAll(spec, pageable);
        return new PageOutput<>(
                movementMapper.toOutputList(page.getContent()),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getSize(),
                page.getNumber()
        );
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("Soft deleting inventory movement with id: {}", id);

        InventoryMovement movement = movementRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Inventory movement not found with id: " + id));

        Instant now = Instant.now();
        UUID currentUserId = UserContext.getUserId();

        movement.setDeletedAt(now);
        movement.setDeletedBy(currentUserId);

        if (movement.getItems() != null) {
            for (StockMovement item : movement.getItems()) {
                item.setDeletedAt(now);
                item.setDeletedBy(currentUserId);
            }
        }

        movementRepository.save(movement);
    }
}
