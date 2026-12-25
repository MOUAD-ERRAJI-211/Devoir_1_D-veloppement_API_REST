package ma.inpt.registry.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Modele de Machine Learning publie dans le registre (table "models"). */
@Entity
@Table(name = "models", indexes = @Index(name = "idx_models_owner", columnList = "owner_id"))
public class MlModel {

    @Id
    @Column(length = 24)
    private String id;

    @Column(length = 50, nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 20, nullable = false)
    private String framework;

    @Column(length = 20, nullable = false)
    private String version;

    @Column(length = 200)
    private String artifactUrl;

    @Column(nullable = false)
    private int downloads = 0;

    @Column(nullable = false, updatable = false)
    private Instant publishDate;

    /** Proprietaire : si l'utilisateur est supprime, ses modeles le sont aussi (ON DELETE CASCADE). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User owner;

    /** Un tag n'est qu'une chaine : table d'association model_tags(model_id, tag). */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "model_tags", joinColumns = @JoinColumn(name = "model_id"),
            indexes = @Index(name = "idx_model_tags_tag", columnList = "tag"))
    @OrderColumn(name = "position")
    @Column(name = "tag", length = 50, nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<String> tags = new ArrayList<>();

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = Ids.newId();
        }
        if (publishDate == null) {
            publishDate = Ids.now();
        }
    }

    /** Normalise les tags : minuscules, sans espaces autour, sans doublons. */
    public void setTags(List<String> newTags) {
        List<String> clean = new ArrayList<>();
        for (String tag : newTags) {
            String t = tag.trim().toLowerCase(Locale.ROOT);
            if (!t.isEmpty() && !clean.contains(t)) {
                clean.add(t);
            }
        }
        tags.clear();
        tags.addAll(clean);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getArtifactUrl() { return artifactUrl; }
    public void setArtifactUrl(String artifactUrl) { this.artifactUrl = artifactUrl; }
    public int getDownloads() { return downloads; }
    public void setDownloads(int downloads) { this.downloads = downloads; }
    public Instant getPublishDate() { return publishDate; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public List<String> getTags() { return tags; }
}
