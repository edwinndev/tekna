package com.tekna.api.mapper;

import com.tekna.api.dto.CreateWarehouseInput;
import com.tekna.api.dto.UpdateWarehouseInput;
import com.tekna.api.dto.WarehouseOutput;
import com.tekna.api.entity.Warehouse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WarehouseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    Warehouse toEntity(CreateWarehouseInput input);

    WarehouseOutput toOutput(Warehouse entity);

    List<WarehouseOutput> toOutputList(List<Warehouse> entities);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    void updateEntityFromInput(UpdateWarehouseInput input, @MappingTarget Warehouse entity);
}
