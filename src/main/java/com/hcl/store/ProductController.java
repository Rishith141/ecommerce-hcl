package com.hcl.store;

import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository repository;
    private final CatalogService catalog;

    public ProductController(ProductRepository repository,
                             CatalogService catalog) {
        this.repository = repository;
        this.catalog = catalog;
    }

    @PostMapping("/import")
    public Map<String, Integer> importCatalog() {
        return Map.of("imported", catalog.importProducts());
    }

    @GetMapping("/external")
    public CatalogService.StoreItem[] externalProducts() {
        return catalog.fetchProducts();
    }

    @GetMapping
    public Page<Product> getProducts(
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "false") boolean exact,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal price,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Pageable pageable) {

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid price range");
        }

        Specification<Product> filter = (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();

            if (title != null) {
                String value = title.toLowerCase(Locale.ROOT);

                conditions.add(exact
                    ? cb.equal(cb.lower(root.get("title")), value)
                    : cb.like(cb.lower(root.get("title")), "%" + value + "%"));
            }

            if (category != null) {
                conditions.add(cb.equal(
                    cb.lower(root.get("category")),
                    category.toLowerCase(Locale.ROOT)));
            }

            if (price != null) {
                conditions.add(cb.equal(root.get("price"), price));
            }

            if (minPrice != null) {
                conditions.add(cb.ge(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                conditions.add(cb.le(root.get("price"), maxPrice));
            }

            return cb.and(conditions.toArray(new Predicate[0]));
        };

        return repository.findAll(filter, pageable);
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Product not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request) {
        return repository.save(updateFields(new Product(), request));
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id,
                          @Valid @RequestBody ProductRequest request) {
        return repository.save(updateFields(getById(id), request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.delete(getById(id));
    }

    private Product updateFields(Product product, ProductRequest request) {
        product.title = request.title();
        product.price = request.price();
        product.category = request.category();
        product.description = request.description();
        product.image = request.image();
        return product;
    }
}
