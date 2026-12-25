package ma.inpt.registry.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Corps de PATCH /users/{id} : seuls les champs envoyes sont modifies.
 * Il n'y a pas de champ email : une cle "email" est inconnue, donc rejetee (BODY_NOT_VALID).
 */
public record UserUpdate(
        @Pattern(regexp = Rules.TITLE, message = "{validation.title}") String title,
        @Size(min = 2, max = 50) String firstName,
        @Size(min = 2, max = 50) String lastName,
        @Size(min = 2, max = 100) String organization,
        LocalDate dateOfBirth,
        @Size(max = 50) String phone,
        String picture,
        @Valid LocationDto location) {

    @JsonIgnore
    @AssertTrue(message = "{validation.dateOfBirth}")
    public boolean isDateOfBirthValid() {
        return Rules.isBirthDate(dateOfBirth);
    }

    @JsonIgnore
    @AssertTrue(message = "{validation.picture}")
    public boolean isPictureValid() {
        return Rules.isUrl(picture);
    }
}
