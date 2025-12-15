package com.example.resource.controller;

import com.example.resource.dto.ResourceResponseDto;
import com.example.resource.entity.Resource;
import com.example.resource.exception.ResourceException;
import com.example.resource.genericsearcher.SearchExecutor;
import com.example.resource.genericsearcher.SearchResult;
import com.example.resource.genericsearcher.SearchResultHeaderBuilder;
import com.example.resource.genericsearcher.exception.GenericSearchException;
import com.example.resource.genericsearcher.paging.SearchPaging;
import com.example.resource.mapper.GenericMapper;
import com.example.resource.service.ResourceService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/rest/v1/resource")
public class ResourceController {
    private static final int MAX_PAGE_SIZE = 50;

    private final ResourceService resourceService;
    private final GenericMapper genericMapper;
    private final SearchExecutor searchExecutor;
    private final SearchResultHeaderBuilder searchResultHeaderBuilder;

    @GetMapping("/{id}")
    public ResponseEntity<ResourceResponseDto> getResource(@PathVariable String id) throws ResourceException.ResourceNotFound {
        return ResponseEntity.ok(genericMapper.map(resourceService.findById(id), ResourceResponseDto.class));
    }

    @GetMapping
    public ResponseEntity<List<ResourceResponseDto>> searchResource(@RequestParam(required = false) String filters,
                                                                    @RequestParam(required = false) String sort,
                                                                    @RequestParam(defaultValue = "1") Integer page,
                                                                    @RequestParam(defaultValue = "20") Integer parPage) throws GenericSearchException {
        final var searchPaging = new SearchPaging(page, parPage, MAX_PAGE_SIZE);
        final SearchResult<Resource> searchResult = searchExecutor.filter(Resource.class, filters, sort, searchPaging);
        final List<ResourceResponseDto> res = searchResult.getDataSet().stream()
                .map(resource -> genericMapper.map(resource, ResourceResponseDto.class))
                .toList();
        return searchResultHeaderBuilder.build(searchPaging, searchResult.getCount()).body(res);
    }
}
