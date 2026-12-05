package com.tekna.api.controller;

import com.tekna.api.common.pagination.PageOutput;
import com.tekna.api.common.pagination.SearchInput;
import com.tekna.api.dto.CreateStockMovementInput;
import com.tekna.api.dto.StockMovementFilterInput;
import com.tekna.api.dto.StockMovementOutput;
import com.tekna.api.dto.UpdateStockMovementInput;
import com.tekna.api.service.StockMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/inventory/stock-movements")
@RequiredArgsConstructor
@Tag(name = "Stock Movements", description = "Stock movement detail and kardex endpoints")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @PostMapping
    @Operation(summary = "Create a new stock movement detail item")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Stock movement created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or insufficient stock")
    })
    public ResponseEntity<StockMovementOutput> create(@Valid @RequestBody CreateStockMovementInput input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockMovementService.create(input));
    }

    @PutMapping
    @Operation(summary = "Update an existing stock movement detail item")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock movement updated successfully"),
            @ApiResponse(responseCode = "404", description = "Stock movement not found")
    })
    public ResponseEntity<StockMovementOutput> update(@Valid @RequestBody UpdateStockMovementInput input) {
        return ResponseEntity.ok(stockMovementService.update(input));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock movement by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock movement retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Stock movement not found")
    })
    public ResponseEntity<StockMovementOutput> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(stockMovementService.getById(id));
    }

    @PostMapping("/filter")
    @Operation(summary = "Search stock movements with pagination and dynamic filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock movements retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid search filter parameters")
    })
    public ResponseEntity<PageOutput<StockMovementOutput>> search(@Valid @RequestBody SearchInput<StockMovementFilterInput> input) {
        return ResponseEntity.ok(stockMovementService.search(input));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete stock movement by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Stock movement deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Stock movement not found")
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        stockMovementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
