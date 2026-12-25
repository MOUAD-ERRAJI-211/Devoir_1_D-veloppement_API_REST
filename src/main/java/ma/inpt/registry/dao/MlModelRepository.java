package ma.inpt.registry.dao;

import ma.inpt.registry.model.MlModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MlModelRepository extends JpaRepository<MlModel, String> {

    /** Tous les modeles (le proprietaire est charge dans la meme requete). */
    @EntityGraph(attributePaths = "owner")
    Page<MlModel> findAllBy(Pageable pageable);

    /** Modeles d'un utilisateur. */
    @EntityGraph(attributePaths = "owner")
    Page<MlModel> findByOwnerId(String ownerId, Pageable pageable);

    /** Modeles associes a un tag. */
    @EntityGraph(attributePaths = "owner")
    @Query(value = "select m from MlModel m join m.tags t where t = :tag",
           countQuery = "select count(m) from MlModel m join m.tags t where t = :tag")
    Page<MlModel> findByTag(@Param("tag") String tag, Pageable pageable);

    /** Liste des tags distincts, tries par ordre alphabetique. */
    @Query(value = "select distinct t from MlModel m join m.tags t order by t",
           countQuery = "select count(distinct t) from MlModel m join m.tags t")
    Page<String> findDistinctTags(Pageable pageable);
}
