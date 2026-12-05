package com.tekna.api.service.impl;

import com.tekna.api.common.exception.BadRequestException;
import com.tekna.api.common.exception.NotFoundException;
import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateRoleInput;
import com.tekna.api.dto.RoleFilterInput;
import com.tekna.api.dto.RoleOutput;
import com.tekna.api.dto.UpdateRoleInput;
import com.tekna.api.entity.Role;
import com.tekna.api.mapper.RoleMapper;
import com.tekna.api.repository.RoleRepository;
import com.tekna.api.security.UserContext;
import com.tekna.api.service.RoleService;
import com.tekna.api.specification.RoleSpecification;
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
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional
    public RoleOutput create(CreateRoleInput input) {
        String normalizedName = input.getName().trim().toUpperCase();
        log.info("Creating role with name: {}", normalizedName);

        if (roleRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new BadRequestException("Role with name '" + normalizedName + "' already exists");
        }

        Role role = roleMapper.toEntity(input);
        role.setName(normalizedName);
        role.setCreatedBy(UserContext.getUserId());

        Role savedRole = roleRepository.save(role);
        return roleMapper.toOutput(savedRole);
    }

    @Override
    @Transactional
    public RoleOutput update(UpdateRoleInput input) {
        String normalizedName = input.getName().trim().toUpperCase();
        log.info("Updating role with id: {}", input.getId());

        Role role = roleRepository.findById(input.getId())
                .orElseThrow(() -> new NotFoundException("Role not found with id: " + input.getId()));

        if (roleRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, input.getId())) {
            throw new BadRequestException("Another role with name '" + normalizedName + "' already exists");
        }

        roleMapper.updateEntityFromInput(input, role);
        role.setName(normalizedName);
        role.setUpdatedBy(UserContext.getUserId());

        Role updatedRole = roleRepository.save(role);
        return roleMapper.toOutput(updatedRole);
    }

    @Override
    public RoleOutput getById(UUID id) {
        return roleRepository.findById(id)
                .map(roleMapper::toOutput)
                .orElseThrow(() -> new NotFoundException("Role not found with id: " + id));
    }

    @Override
    public PageOutput<RoleOutput> search(SearchInput<RoleFilterInput> input) {
        Sort sort = Sort.by(Sort.Direction.fromString(input.getSortDirection()), input.getSortBy());
        Pageable pageable = PageRequest.of(input.getPageNumber(), input.getPageSize(), sort);
        Specification<Role> spec = RoleSpecification.withFilter(input.getFilter());

        Page<Role> page = roleRepository.findAll(spec, pageable);
        return new PageOutput<>(
                roleMapper.toOutputList(page.getContent()),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getSize(),
                page.getNumber()
        );
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("Soft deleting role with id: {}", id);

        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Role not found with id: " + id));

        role.setDeletedAt(Instant.now());
        role.setDeletedBy(UserContext.getUserId());
        roleRepository.save(role);
    }
}
