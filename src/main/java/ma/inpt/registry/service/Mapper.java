package ma.inpt.registry.service;

import ma.inpt.registry.dto.LocationDto;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.UserFull;
import ma.inpt.registry.dto.Views.UserPreview;
import ma.inpt.registry.model.Evaluation;
import ma.inpt.registry.model.Location;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Transforme les entites en representations JSON du sujet (User Preview, Model Full...). */
public final class Mapper {

    private static final DateTimeFormatter ISO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    private Mapper() {
    }

    static String iso(Instant instant) {
        return instant == null ? null : ISO.format(instant);
    }

    public static UserPreview userPreview(User u) {
        return new UserPreview(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture());
    }

    public static UserFull userFull(User u) {
        Location l = u.getLocation();
        LocationDto location = (l == null || l.isEmpty()) ? null
                : new LocationDto(l.getStreet(), l.getCity(), l.getState(), l.getCountry(), l.getTimezone());
        return new UserFull(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture(),
                u.getEmail(), u.getOrganization(),
                u.getDateOfBirth() == null ? null : u.getDateOfBirth().toString(),
                iso(u.getRegisterDate()), u.getPhone(), location);
    }

    /** Apercu : la description est limitee a 50 caracteres. */
    public static ModelPreview modelPreview(MlModel m) {
        String desc = m.getDescription();
        if (desc != null && desc.length() > 50) {
            desc = desc.substring(0, 47) + "...";
        }
        return new ModelPreview(m.getId(), m.getName(), desc, m.getFramework(), m.getVersion(),
                m.getDownloads(), List.copyOf(m.getTags()), iso(m.getPublishDate()), userPreview(m.getOwner()));
    }

    public static ModelFull modelFull(MlModel m) {
        return new ModelFull(m.getId(), m.getName(), m.getDescription(), m.getFramework(), m.getVersion(),
                m.getArtifactUrl(), m.getDownloads(), List.copyOf(m.getTags()), iso(m.getPublishDate()),
                userPreview(m.getOwner()));
    }

    /** L'auteur est un User Preview, le modele est seulement son id. */
    public static EvaluationView evaluation(Evaluation e) {
        return new EvaluationView(e.getId(), e.getMetric(), e.getValue(), e.getDatasetName(), e.getComment(),
                userPreview(e.getAuthor()), e.getModel().getId(), iso(e.getPublishDate()));
    }
}
