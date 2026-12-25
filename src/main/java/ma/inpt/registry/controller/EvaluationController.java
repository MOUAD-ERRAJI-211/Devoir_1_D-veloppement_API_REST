package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.inpt.registry.dto.EvaluationCreate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/evaluations")
@Tag(name = "evaluations")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping
    @Operation(summary = "Liste des evaluations (tri par date de creation, pagination)")
    public PageResponse<EvaluationView> list(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int limit) {
        return evaluationService.list(page, limit);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creer une evaluation (author, model, metric, value obligatoires)")
    public EvaluationView create(@Valid @RequestBody EvaluationCreate body) {
        return evaluationService.create(body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une evaluation")
    public IdResponse delete(@PathVariable String id) {
        return evaluationService.delete(id);
    }
}
