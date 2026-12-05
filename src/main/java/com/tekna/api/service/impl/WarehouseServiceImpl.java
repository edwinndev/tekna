package com.tekna.api.service.impl;

import com.tekna.api.common.exception.BadRequestException;
import com.tekna.api.common.exception.NotFoundException;
import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateWarehouseInput;
import com.tekna.api.dto.UpdateWarehouseInput;
import com.tekna.api.dto.WarehouseFilterInput;
import com.tekna.api.dto.WarehouseOutput;
import com.tekna.api.entity.Warehouse;
import com.tekna.api.mapper.WarehouseMapper;
import com.tekna.api.repository.WarehouseRepository;
import com.tekna.api.security.UserContext;
import com.tekna.api.service.WarehouseService;
import com.tekna.api.specification.WarehouseSpecification;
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
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;

    @Override
    @Transactional
    public WarehouseOutput create(CreateWarehouseInput input) {
        String normalizedCode = input.getCode().trim().toUpperCase();
        log.info("Creating warehouse with code: {}", normalizedCode);

        if (warehouseRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new BadRequestException("Warehouse with code '" + normalizedCode + "' already exists");
        }

        Warehouse warehouse = warehouseMapper.toEntity(input);
        warehouse.setCode(normalizedCode);
        warehouse.setName(input.getName().trim());
        warehouse.setIsActive(input.getIsActive() != null ? input.getIsActive() : true);
        warehouse.setCreatedBy(UserContext.getUserId());

        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        return warehouseMapper.toOutput(savedWarehouse);
    }

    @Override
    @Transactional
    public WarehouseOutput update(UpdateWarehouseInput input) {
        String normalizedCode = input.getCode().trim().toUpperCase();
        log.info("Updating warehouse with id: {}", input.getId());

        Warehouse warehouse = warehouseRepository.findById(input.getId())
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + input.getId()));

        if (warehouseRepository.existsByCodeIgnoreCaseAndIdNot(normalizedCode, input.getId())) {
            throw new BadRequestException("Another warehouse with code '" + normalizedCode + "' already exists");
        }

        warehouseMapper.updateEntityFromInput(input, warehouse);
        warehouse.setCode(normalizedCode);
        warehouse.setName(input.getName().trim());
        if (input.getIsActive() != null) {
            warehouse.setIsActive(input.getIsActive());
        }
        warehouse.setUpdatedBy(UserContext.getUserId());

        Warehouse updatedWarehouse = warehouseRepository.save(warehouse);
        return warehouseMapper.toOutput(updatedWarehouse);
    }

    @Override
    public WarehouseOutput getById(UUID id) {
        return warehouseRepository.findById(id)
                .map(warehouseMapper::toOutput)
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + id));
    }

    @Override
    public PageOutput<WarehouseOutput> search(SearchInput<WarehouseFilterInput> input) {
        Sort sort = Sort.by(Sort.Direction.fromString(input.getSortDirection()), input.getSortBy());
        Pageable pageable = PageRequest.of(input.getPageNumber(), input.getPageSize(), sort);
        Specification<Warehouse> spec = WarehouseSpecification.withFilter(input.getFilter());

        Page<Warehouse> page = warehouseRepository.findAll(spec, pageable);
        return new PageOutput<>(
                warehouseMapper.toOutputList(page.getContent()),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getSize(),
                page.getNumber()
        );
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("Soft deleting warehouse with id: {}", id);

        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Warehouse not found with id: " + id));

        warehouse.setDeletedAt(Instant.now());
        warehouse.setDeletedBy(UserContext.getUserId());
        warehouseRepository.save(warehouse);
    }
}
