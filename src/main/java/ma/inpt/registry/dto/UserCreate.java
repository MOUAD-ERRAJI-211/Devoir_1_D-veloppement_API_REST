package ma.inpt.registry.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Corps de POST /users : firstName, lastName et email sont obligatoires. */
public record UserCreate(
        @Pattern(regexp = Rules.TITLE, message = "title must be mr, miss, dr or empty") String title,
        @NotNull @Size(min = 2, max = 50) String firstName,
        @NotNull @Size(min = 2, max = 50) String lastName,
        @NotBlank @Email String email,
        @Size(min = 2, max = 100) String organization,
        LocalDate dateOfBirth,
        @Size(max = 50) String phone,
        String picture,
        @Valid LocationDto location) {

    @JsonIgnore
    @AssertTrue(message = "dateOfBirth must be between 1900-01-01 and today")
    public boolean isDateOfBirthValid() {
        return Rules.isBirthDate(dateOfBirth);
    }

    @JsonIgnore
    @AssertTrue(message = "picture must be a valid http(s) url")
    public boolean isPictureValid() {
        return Rules.isUrl(picture);
    }
}
