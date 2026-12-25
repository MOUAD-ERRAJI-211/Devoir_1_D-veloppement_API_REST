package ma.inpt.registry.service;

import ma.inpt.registry.dao.EvaluationRepository;
import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.UserRepository;
import ma.inpt.registry.dto.EvaluationCreate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.Evaluation;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EvaluationService {

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ModelService modelService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MlModelRepository modelRepository;

    @Transactional(readOnly = true)
    public PageResponse<EvaluationView> list(int page, int limit) {
        return Paging.toResponse(
                evaluationRepository.findAllBy(Paging.byDateDesc(page, limit, "publishDate")), Mapper::evaluation);
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationView> byModel(String modelId, int page, int limit) {
        modelService.find(modelId);
        return Paging.toResponse(
                evaluationRepository.findByModelId(modelId, Paging.byDateDesc(page, limit, "publishDate")),
                Mapper::evaluation);
    }

    @Transactional(readOnly = true)
    public PageResponse<EvaluationView> byAuthor(String userId, int page, int limit) {
        userService.find(userId);
        return Paging.toResponse(
                evaluationRepository.findByAuthorId(userId, Paging.byDateDesc(page, limit, "publishDate")),
                Mapper::evaluation);
    }

    @Transactional
    public EvaluationView create(EvaluationCreate body) {
        User author = userRepository.findById(body.author())
                .orElseThrow(() -> new ApiException(ErrorCode.BODY_NOT_VALID, "detail.author.unknown"));
        MlModel model = modelRepository.findById(body.model())
                .orElseThrow(() -> new ApiException(ErrorCode.BODY_NOT_VALID, "detail.model.unknown"));
        Evaluation e = new Evaluation();
        e.setMetric(body.metric());
        e.setValue(body.value());
        e.setDatasetName(body.datasetName());
        e.setComment(body.comment());
        e.setAuthor(author);
        e.setModel(model);
        return Mapper.evaluation(evaluationRepository.save(e));
    }

    @Transactional
    public IdResponse delete(String id) {
        Paging.checkId(id);
        Evaluation e = evaluationRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        evaluationRepository.delete(e);
        return new IdResponse(id);
    }
}
