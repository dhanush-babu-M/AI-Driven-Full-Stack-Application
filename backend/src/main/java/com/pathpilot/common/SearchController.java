package com.pathpilot.common;

import com.pathpilot.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
@Tag(name = "Global Search", description = "User-scoped search across tasks, projects, job applications, and coding practice logs")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    @Operation(summary = "Search user workspace", description = "Returns matching tasks, projects, job applications, and coding activities owned by the current authenticated user.")
    public SearchService.SearchResponse search(@RequestParam(name = "q", defaultValue = "") String query) {
        return searchService.search(CurrentUser.id(), query);
    }
}
