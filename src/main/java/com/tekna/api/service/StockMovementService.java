package com.tekna.api.service;

import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateStockMovementInput;
import com.tekna.api.dto.StockMovementFilterInput;
import com.tekna.api.dto.StockMovementOutput;
import com.tekna.api.dto.UpdateStockMovementInput;

import java.util.UUID;

public interface StockMovementService {

    StockMovementOutput create(CreateStockMovementInput input);

    StockMovementOutput update(UpdateStockMovementInput input);

    StockMovementOutput getById(UUID id);

    PageOutput<StockMovementOutput> search(SearchInput<StockMovementFilterInput> input);

    void delete(UUID id);
}
