package com.tekna.api.service.impl;

import com.tekna.api.common.exception.NotFoundException;
import com.tekna.api.common.exception.ProductNotFoundException;
import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateStockMovementInput;
import com.tekna.api.dto.StockMovementFilterInput;
import com.tekna.api.dto.StockMovementOutput;
import com.tekna.api.dto.UpdateStockMovementInput;
import com.tekna.api.entity.InventoryMovement;
import com.tekna.api.entity.MovementType;
import com.tekna.api.entity.Product;
import com.tekna.api.entity.StockMovement;
import com.tekna.api.entity.Warehouse;
import com.tekna.api.mapper.StockMovementMapper;
import com.tekna.api.repository.InventoryMovementRepository;
import com.tekna.api.repository.ProductRepository;
import com.tekna.api.repository.StockMovementRepository;
import com.tekna.api.repository.WarehouseRepository;
import com.tekna.api.security.UserContext;
import com.tekna.api.service.AlertService;
import com.tekna.api.service.StockMovementService;
import com.tekna.api.specification.StockMovementSpecification;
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
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockMovementServiceImpl implements StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockMovementMapper stockMovementMapper;
    private final AlertService alertService;

    @Override
    @Transactional
    public StockMovementOutput create(CreateStockMovementInput input) {
        UUID currentUserId = UserContext.getUserId();
        log.info("Creating stock movement detail for inventory movement id: {}, product id: {}",
                input.getInventoryMovementId(), input.getProductId());

        InventoryMovement header = inventoryMovementRepository.findById(input.getInventoryMovementId())
                .orElseThrow(() -> new NotFoundException("Inventory movement not found with id: " + input.getInventoryMovementId()));

        Product product = productRepository.findById(input.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(input.getProductId()));

        Warehouse warehouse = warehouseRepository.findById(input.getWarehouseId())
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + input.getWarehouseId()));

        int previousStock = product.getStock();
        header.getMovementType().applyToStock(product, input.getQuantity());
        int newStock = product.getStock();

        if (header.getMovementType() == MovementType.EXIT && product.isLowStock()) {
            alertService.checkAndGenerateAlert(product, newStock);
        }

        product.setUpdatedBy(currentUserId);
        productRepository.save(product);

        StockMovement detail = new StockMovement();
        detail.setInventoryMovement(header);
        detail.setProduct(product);
        detail.setWarehouse(warehouse);
        detail.setQuantity(input.getQuantity());
        detail.setPreviousStock(previousStock);
        detail.setNewStock(newStock);
        detail.setUnitPrice(input.getUnitPrice());
        detail.setCreatedBy(currentUserId);

        StockMovement savedDetail = stockMovementRepository.save(detail);
        return stockMovementMapper.toOutput(savedDetail);
    }

    @Override
    @Transactional
    public StockMovementOutput update(UpdateStockMovementInput input) {
        log.info("Updating stock movement with id: {}", input.getId());

        StockMovement detail = stockMovementRepository.findById(input.getId())
                .orElseThrow(() -> new NotFoundException("Stock movement not found with id: " + input.getId()));

        detail.setUnitPrice(input.getUnitPrice());
        detail.setUpdatedBy(UserContext.getUserId());

        StockMovement updatedDetail = stockMovementRepository.save(detail);
        return stockMovementMapper.toOutput(updatedDetail);
    }

    @Override
    public StockMovementOutput getById(UUID id) {
        return stockMovementRepository.findById(id)
                .map(stockMovementMapper::toOutput)
                .orElseThrow(() -> new NotFoundException("Stock movement not found with id: " + id));
    }

    @Override
    public PageOutput<StockMovementOutput> search(SearchInput<StockMovementFilterInput> input) {
        Sort sort = Sort.by(Sort.Direction.fromString(input.getSortDirection()), input.getSortBy());
        Pageable pageable = PageRequest.of(input.getPageNumber(), input.getPageSize(), sort);
        Specification<StockMovement> spec = StockMovementSpecification.withFilter(input.getFilter());

        Page<StockMovement> page = stockMovementRepository.findAll(spec, pageable);
        return new PageOutput<>(
                stockMovementMapper.toOutputList(page.getContent()),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getSize(),
                page.getNumber()
        );
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("Soft deleting stock movement with id: {}", id);

        StockMovement detail = stockMovementRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Stock movement not found with id: " + id));

        detail.setDeletedAt(Instant.now());
        detail.setDeletedBy(UserContext.getUserId());
        stockMovementRepository.save(detail);
    }
}
