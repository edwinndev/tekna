package com.tekna.api.service.impl;

import com.tekna.api.common.exception.BadRequestException;
import com.tekna.api.common.exception.NotFoundException;
import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.BrandFilterInput;
import com.tekna.api.dto.BrandOutput;
import com.tekna.api.dto.CreateBrandInput;
import com.tekna.api.dto.UpdateBrandInput;
import com.tekna.api.entity.Brand;
import com.tekna.api.mapper.BrandMapper;
import com.tekna.api.repository.BrandRepository;
import com.tekna.api.security.UserContext;
import com.tekna.api.service.BrandService;
import com.tekna.api.specification.BrandSpecification;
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
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Override
    @Transactional
    public BrandOutput create(CreateBrandInput input) {
        log.info("Creating brand with name: {}", input.getName());

        if (brandRepository.existsByNameIgnoreCase(input.getName().trim())) {
            throw new BadRequestException("Brand with name '" + input.getName() + "' already exists");
        }

        Brand brand = brandMapper.toEntity(input);
        brand.setName(input.getName().trim());
        brand.setCreatedBy(UserContext.getUserId());

        Brand savedBrand = brandRepository.save(brand);
        return brandMapper.toOutput(savedBrand);
    }

    @Override
    @Transactional
    public BrandOutput update(UpdateBrandInput input) {
        log.info("Updating brand with id: {}", input.getId());

        Brand brand = brandRepository.findById(input.getId())
                .orElseThrow(() -> new NotFoundException("Brand not found with id: " + input.getId()));

        if (brandRepository.existsByNameIgnoreCaseAndIdNot(input.getName().trim(), input.getId())) {
            throw new BadRequestException("Another brand with name '" + input.getName() + "' already exists");
        }

        brandMapper.updateEntityFromInput(input, brand);
        brand.setName(input.getName().trim());
        brand.setUpdatedBy(UserContext.getUserId());

        Brand updatedBrand = brandRepository.save(brand);
        return brandMapper.toOutput(updatedBrand);
    }

    @Override
    public BrandOutput getById(UUID id) {
        return brandRepository.findById(id)
                .map(brandMapper::toOutput)
                .orElseThrow(() -> new NotFoundException("Brand not found with id: " + id));
    }

    @Override
    public PageOutput<BrandOutput> search(SearchInput<BrandFilterInput> input) {
        Sort sort = Sort.by(Sort.Direction.fromString(input.getSortDirection()), input.getSortBy());
        Pageable pageable = PageRequest.of(input.getPageNumber(), input.getPageSize(), sort);
        Specification<Brand> spec = BrandSpecification.withFilter(input.getFilter());

        Page<Brand> page = brandRepository.findAll(spec, pageable);
        return new PageOutput<>(
                brandMapper.toOutputList(page.getContent()),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getSize(),
                page.getNumber()
        );
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("Soft deleting brand with id: {}", id);

        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Brand not found with id: " + id));

        brand.setDeletedAt(Instant.now());
        brand.setDeletedBy(UserContext.getUserId());
        brandRepository.save(brand);
    }
}
