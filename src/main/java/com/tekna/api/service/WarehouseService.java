package com.tekna.api.service;

import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateWarehouseInput;
import com.tekna.api.dto.UpdateWarehouseInput;
import com.tekna.api.dto.WarehouseFilterInput;
import com.tekna.api.dto.WarehouseOutput;

import java.util.UUID;

public interface WarehouseService {

    WarehouseOutput create(CreateWarehouseInput input);

    WarehouseOutput update(UpdateWarehouseInput input);

    WarehouseOutput getById(UUID id);

    PageOutput<WarehouseOutput> search(SearchInput<WarehouseFilterInput> input);

    void delete(UUID id);
}
