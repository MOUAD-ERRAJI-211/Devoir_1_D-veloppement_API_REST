package ma.inpt.registry.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Location : street 5-100, city/state/country 2-30, timezone valide (ex. +7:00, -1:00). */
public record LocationDto(
        @Size(min = 5, max = 100) String street,
        @Size(min = 2, max = 30) String city,
        @Size(min = 2, max = 30) String state,
        @Size(min = 2, max = 30) String country,
        @Pattern(regexp = "^[+-](?:(?:0?\\d|1[0-3]):[0-5]\\d|14:00)$",
                message = "timezone must look like +7:00 or -1:00 (between -14:00 and +14:00)")
        String timezone) {
}
