package com.tekna.api.service;

import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateRoleInput;
import com.tekna.api.dto.RoleFilterInput;
import com.tekna.api.dto.RoleOutput;
import com.tekna.api.dto.UpdateRoleInput;

import java.util.UUID;

public interface RoleService {

    RoleOutput create(CreateRoleInput input);

    RoleOutput update(UpdateRoleInput input);

    RoleOutput getById(UUID id);

    PageOutput<RoleOutput> search(SearchInput<RoleFilterInput> input);

    void delete(UUID id);
}
