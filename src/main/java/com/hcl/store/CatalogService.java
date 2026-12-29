package com.hcl.store;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;

@Service
public class CatalogService {

    private final ProductRepository repository;

    public CatalogService(ProductRepository repository) {
        this.repository = repository;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StoreItem(
        Long id, String title, BigDecimal price,
        String category, String description, String image
    ) {}

    public StoreItem[] fetchProducts() {
        try {
            return RestClient.create()
                    .get()
                    .uri("https://fakestoreapi.com/products")
                    .retrieve()
                    .body(StoreItem[].class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "Unable to fetch products");
        }
    }

    public int importProducts() {
        StoreItem[] items = fetchProducts();
        int count = 0;

        if (items == null) return count;

        for (StoreItem item : items) {
            if (repository.existsBySourceId(item.id())) {
                continue;
            }

            Product p = new Product();
            p.sourceId = item.id();
            p.title = item.title();
            p.price = item.price();
            p.category = item.category();
            p.description = item.description();
            p.image = item.image();

            repository.save(p);
            count++;
        }

        return count;
    }
}
