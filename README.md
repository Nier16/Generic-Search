# Generic Searcher

A generic and dynamic search system for JPA entities, enabling advanced search APIs with filtering, sorting, and pagination through simple annotations.

## Features

The **Generic Searcher** provides the following features:

### 1. Dynamic Filtering
- **Equality** (`:`): `name:John`
- **Comparison** (`>`, `<`, `>:`, `<:`): `volatility>5`, `volatility<:10`
- **Text search** (`::`): `name::resource` (LIKE)
- **Inclusion** (`:>`): `type:>TYPE1|TYPE2|TYPE3`
- **Exclusion** (`:<`): `type:<TYPE1`
- **NULL check** (`:::`): `name:::`

### 2. Sorting
- **Ascending**: `name`
- **Descending**: `-volatility`
- **Multiple**: `name,-volatility`

### 3. Pagination
- `page` and `perPage` parameters
- Configurable limit via `MAX_PAGE_SIZE`
- Response headers with metadata (total, pages, etc.)

### 4. Filter Combination
- Filters can be combined: `name:John,type:SERVER,volatility>5`
- Supports filter groups with logical operators (AND/OR)

## Entity Configuration

To enable search on an entity, use the `@SearchField` annotation on relevant fields:

```java
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Resource {
    @Id
    private String id;

    @SearchField
    private String name;

    @SearchField
    private String type;

    @SearchField
    private Boolean available;

    @SearchField(allowCompare = true)
    private Integer volatility;
}
```

### `@SearchField` Options

- **`allowSort`** (default: `true`): Allows sorting on this field
- **`allowFilter`** (default: `true`): Allows filtering on this field
- **`allowLike`** (default: `true`): Allows text search (LIKE)
- **`allowCompare`** (default: `false`): Allows comparison operators (`>`, `<`, `>:`, `<:`)
- **`fieldName`**: Specifies a custom field name for search
- **`joinField`**: Enables search on related entities
- **`parser`**: Custom parser for field value
- **`validator`**: Custom validator for field value

## Minimal Controller Implementation

Here is the minimum code required to generate a complete search API:

```java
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
                                                                    @RequestParam(defaultValue = "20") Integer perPage) throws GenericSearchException {
        final var searchPaging = new SearchPaging(page, perPage, MAX_PAGE_SIZE);
        final SearchResult<Resource> searchResult = searchExecutor.filter(Resource.class, filters, sort, searchPaging);
        final List<ResourceResponseDto> res = searchResult.getDataSet().stream()
                .map(resource -> genericMapper.map(resource, ResourceResponseDto.class))
                .toList();
        return searchResultHeaderBuilder.build(searchPaging, searchResult.getCount()).body(res);
    }
}
```

**That's it!** This implementation automatically generates a complete search API with:
- Filtering on all fields annotated with `@SearchField`
- Multi-criteria sorting
- Pagination with metadata
- Support for advanced operators

## Usage Examples

### Simple search
```
GET /rest/v1/resource?filters=name:Server1
```

### Search with LIKE
```
GET /rest/v1/resource?filters=name::serv
```

### Search with comparison
```
GET /rest/v1/resource?filters=volatility>5
```

### Search with multiple inclusion
```
GET /rest/v1/resource?filters=type:>TYPE1|TYPE2|TYPE3
```

### Combined search with sorting and pagination
```
GET /rest/v1/resource?filters=type:SERVER,volatility>5&sort=name,-volatility&page=2&perPage=10
```

### Search for NULL values
```
GET /rest/v1/resource?filters=name:::
```

## Architecture

The system is composed of several modules:

- **`SearchExecutor`**: Main search engine that builds and executes JPA Criteria queries
- **`SearchFilterParser`**: Parses filters from HTTP request
- **`SearchSortParser`**: Parses sorting directives
- **`SearchClassParser`**: Analyzes `@SearchField` annotations on entity
- **`SearchResultHeaderBuilder`**: Builds response headers with pagination metadata
- **`SearchPaging`**: Pagination management

## Benefits

✅ **Minimal code**: Few lines are enough for a complete search API
✅ **Reusable**: Applies to any JPA entity
✅ **Declarative**: Configuration via simple annotations
✅ **Type-safe**: Uses JPA Criteria API
✅ **Performant**: Optimized queries with automatic JOINs
✅ **Flexible**: Supports complex filters, multi-criteria sorting, pagination
