package com.autodeals.api.controller;

import com.autodeals.application.dto.PageResponse;
import com.autodeals.application.dto.SearchFilterRequest;
import com.autodeals.application.dto.VehicleListingDto;
import com.autodeals.application.service.VehicleSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final VehicleSearchService searchService;

    public SearchController(VehicleSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/vehicles")
    public ResponseEntity<PageResponse<VehicleListingDto>> search(@ModelAttribute SearchFilterRequest filter) {
        return ResponseEntity.ok(searchService.search(filter));
    }
}
