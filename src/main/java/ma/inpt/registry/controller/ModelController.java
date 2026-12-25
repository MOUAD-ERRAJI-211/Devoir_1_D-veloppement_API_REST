package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.inpt.registry.dto.ModelCreate;
import ma.inpt.registry.dto.ModelUpdate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.service.EvaluationService;
import ma.inpt.registry.service.ModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/models")
@Tag(name = "models")
public class ModelController {

    @Autowired
    private ModelService modelService;

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping
    @Operation(summary = "Liste des modeles (tri par date de publication, pagination)")
    public PageResponse<ModelPreview> list(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int limit) {
        return modelService.list(page, limit);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Donnees completes d'un modele")
    public ModelFull get(@PathVariable String id) {
        return modelService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creer un modele (owner, name, framework, version obligatoires)")
    public ModelFull create(@Valid @RequestBody ModelCreate body) {
        return modelService.create(body);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Modifier un modele (owner interdit)")
    public ModelFull update(@PathVariable String id, @Valid @RequestBody ModelUpdate body) {
        return modelService.update(id, body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un modele (ses evaluations sont supprimees)")
    public IdResponse delete(@PathVariable String id) {
        return modelService.delete(id);
    }

    @GetMapping("/{id}/evaluations")
    @Operation(summary = "Evaluations d'un modele (tri par date, pagination)")
    public PageResponse<EvaluationView> evaluations(@PathVariable String id,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int limit) {
        return evaluationService.byModel(id, page, limit);
    }
}
