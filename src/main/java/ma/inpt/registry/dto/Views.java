package ma.inpt.registry.dto;

import java.util.List;

/** Representations JSON renvoyees par l'API (formats du sujet). */
public final class Views {

    private Views() {
    }

    /** List : {data, total, page, limit}. */
    public record PageResponse<T>(List<T> data, long total, int page, int limit) {
    }

    /** Reponse des suppressions : {"id": "..."}. */
    public record IdResponse(String id) {
    }

    public record UserPreview(String id, String title, String firstName, String lastName, String picture) {
    }

    public record UserFull(String id, String title, String firstName, String lastName, String picture,
                           String email, String organization, String dateOfBirth, String registerDate,
                           String phone, LocationDto location) {
    }

    public record ModelPreview(String id, String name, String description, String framework, String version,
                               int downloads, List<String> tags, String publishDate, UserPreview owner) {
    }

    public record ModelFull(String id, String name, String description, String framework, String version,
                            String artifactUrl, int downloads, List<String> tags, String publishDate,
                            UserPreview owner) {
    }

    public record EvaluationView(String id, String metric, double value, String datasetName, String comment,
                                 UserPreview author, String model, String publishDate) {
    }
}
