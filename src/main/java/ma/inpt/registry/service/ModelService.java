package ma.inpt.registry.service;

import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.UserRepository;
import ma.inpt.registry.dto.ModelCreate;
import ma.inpt.registry.dto.ModelUpdate;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ModelService {

    @Autowired
    private MlModelRepository modelRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<ModelPreview> list(int page, int limit) {
        return Paging.toResponse(
                modelRepository.findAllBy(Paging.byDateDesc(page, limit, "publishDate")), Mapper::modelPreview);
    }

    @Transactional(readOnly = true)
    public ModelFull get(String id) {
        return Mapper.modelFull(find(id));
    }

    @Transactional
    public ModelFull create(ModelCreate body) {
        // owner vient du corps : s'il n'existe pas, c'est le corps qui est invalide
        User owner = userRepository.findById(body.owner())
                .orElseThrow(() -> new ApiException(ErrorCode.BODY_NOT_VALID, "detail.owner.unknown"));
        MlModel m = new MlModel();
        m.setName(body.name());
        m.setDescription(body.description());
        m.setFramework(body.framework());
        m.setVersion(body.version());
        m.setArtifactUrl(body.artifactUrl());
        m.setDownloads(body.downloads() == null ? 0 : body.downloads());
        m.setTags(body.tags() == null ? List.of() : body.tags());
        m.setOwner(owner);
        return Mapper.modelFull(modelRepository.save(m));
    }

    @Transactional
    public ModelFull update(String id, ModelUpdate body) {
        MlModel m = find(id);
        if (body.name() != null) m.setName(body.name());
        if (body.description() != null) m.setDescription(body.description());
        if (body.framework() != null) m.setFramework(body.framework());
        if (body.version() != null) m.setVersion(body.version());
        if (body.artifactUrl() != null) m.setArtifactUrl(body.artifactUrl());
        if (body.downloads() != null) m.setDownloads(body.downloads());
        if (body.tags() != null) m.setTags(body.tags());
        return Mapper.modelFull(m);
    }

    /** Les evaluations du modele sont supprimees avec lui (ON DELETE CASCADE). */
    @Transactional
    public IdResponse delete(String id) {
        modelRepository.delete(find(id));
        return new IdResponse(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<String> tags(int page, int limit) {
        return Paging.toResponse(modelRepository.findDistinctTags(Paging.unsorted(page, limit)), t -> t);
    }

    /** Un tag inconnu renvoie une liste vide (pas de 404) : un tag n'existe que par ses modeles. */
    @Transactional(readOnly = true)
    public PageResponse<ModelPreview> byTag(String tag, int page, int limit) {
        String clean = tag.trim().toLowerCase(Locale.ROOT);
        return Paging.toResponse(
                modelRepository.findByTag(clean, Paging.byDateDesc(page, limit, "publishDate")),
                Mapper::modelPreview);
    }

    MlModel find(String id) {
        Paging.checkId(id);
        return modelRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }
}
