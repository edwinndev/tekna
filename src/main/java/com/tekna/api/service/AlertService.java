package com.tekna.api.service;

import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.AlertFilterInput;
import com.tekna.api.dto.AlertOutput;
import com.tekna.api.dto.CreateAlertInput;
import com.tekna.api.dto.UpdateAlertInput;
import com.tekna.api.entity.Product;

import java.util.UUID;

public interface AlertService {

    AlertOutput create(CreateAlertInput input);

    AlertOutput update(UpdateAlertInput input);

    AlertOutput getById(UUID id);

    AlertOutput markAsAttended(UUID id);

    PageOutput<AlertOutput> search(SearchInput<AlertFilterInput> input);

    void delete(UUID id);

    void checkAndGenerateAlert(Product product, int currentStock);

    int checkAllProductsStockScheduled();
}
