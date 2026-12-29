package com.hcl.store;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank String title,
    @NotNull @PositiveOrZero BigDecimal price,
    @NotBlank String category,
    String description,
    String image
) {}
