package com.tekna.api.service;

import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateUserInput;
import com.tekna.api.dto.UpdateUserInput;
import com.tekna.api.dto.UserFilterInput;
import com.tekna.api.dto.UserOutput;

import java.util.UUID;

public interface UserService {

    UserOutput create(CreateUserInput input);

    UserOutput update(UpdateUserInput input);

    UserOutput getById(UUID id);

    PageOutput<UserOutput> search(SearchInput<UserFilterInput> input);

    void delete(UUID id);
}
