package ma.inpt.registry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

/** Resultat d'evaluation d'un modele (table "evaluations"). */
@Entity
@Table(name = "evaluations", indexes = {
        @Index(name = "idx_evaluations_author", columnList = "author_id"),
        @Index(name = "idx_evaluations_model", columnList = "model_id")
})
public class Evaluation {

    @Id
    @Column(length = 24)
    private String id;

    @Column(length = 10, nullable = false)
    private String metric;

    /** "VALUE" est un mot reserve en SQL (H2) : la colonne s'appelle metric_value. */
    @Column(name = "metric_value", nullable = false)
    private double value;

    @Column(length = 100)
    private String datasetName;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false, updatable = false)
    private Instant publishDate;

    /** Auteur : ses evaluations sont supprimees avec lui. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User author;

    /** Modele evalue : ses evaluations sont supprimees avec lui. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MlModel model;

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = Ids.newId();
        }
        if (publishDate == null) {
            publishDate = Ids.now();
        }
    }

    public String getId() { return id; }
    public String getMetric() { return metric; }
    public void setMetric(String metric) { this.metric = metric; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Instant getPublishDate() { return publishDate; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public MlModel getModel() { return model; }
    public void setModel(MlModel model) { this.model = model; }
}
