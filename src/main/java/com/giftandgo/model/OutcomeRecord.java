package com.giftandgo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a single record in OutcomeFile.json.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OutcomeRecord {

    @NotBlank(message = "Name cannot be blank")
    @JsonProperty("Name")
    private String name;

    @NotBlank(message = "Transport cannot be blank")
    @JsonProperty("Transport")
    private String transport;

    @NotNull(message = "Top Speed cannot be null")
    @PositiveOrZero(message = "Top Speed must be non-negative")
    @JsonProperty("Top Speed")
    private Double topSpeed;
}

