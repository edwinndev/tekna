package com.tekna.api.service;

import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.BrandFilterInput;
import com.tekna.api.dto.BrandOutput;
import com.tekna.api.dto.CreateBrandInput;
import com.tekna.api.dto.UpdateBrandInput;

import java.util.UUID;

public interface BrandService {

    BrandOutput create(CreateBrandInput input);

    BrandOutput update(UpdateBrandInput input);

    BrandOutput getById(UUID id);

    PageOutput<BrandOutput> search(SearchInput<BrandFilterInput> input);

    void delete(UUID id);
}
