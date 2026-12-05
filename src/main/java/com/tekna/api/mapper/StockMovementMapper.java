package com.tekna.api.mapper;

import com.tekna.api.dto.StockMovementOutput;
import com.tekna.api.entity.StockMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StockMovementMapper {

    @Mapping(target = "inventoryMovementId", source = "inventoryMovement.id")
    @Mapping(target = "movementType", source = "inventoryMovement.movementType")
    @Mapping(target = "documentNumber", source = "inventoryMovement.documentNumber")
    @Mapping(target = "movementDate", source = "inventoryMovement.movementDate")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productSku", source = "product.sku")
    @Mapping(target = "warehouseId", source = "warehouse.id")
    @Mapping(target = "warehouseName", source = "warehouse.name")
    StockMovementOutput toOutput(StockMovement entity);

    List<StockMovementOutput> toOutputList(List<StockMovement> entities);
}
