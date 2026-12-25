package ma.inpt.registry.dao;

import ma.inpt.registry.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, String> {

    @EntityGraph(attributePaths = "author")
    Page<Evaluation> findAllBy(Pageable pageable);

    /** Evaluations d'un modele. */
    @EntityGraph(attributePaths = "author")
    Page<Evaluation> findByModelId(String modelId, Pageable pageable);

    /** Evaluations publiees par un utilisateur. */
    @EntityGraph(attributePaths = "author")
    Page<Evaluation> findByAuthorId(String authorId, Pageable pageable);
}
