package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.inpt.registry.dto.UserCreate;
import ma.inpt.registry.dto.UserUpdate;
import ma.inpt.registry.dto.Views.EvaluationView;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.dto.Views.UserFull;
import ma.inpt.registry.dto.Views.UserPreview;
import ma.inpt.registry.service.EvaluationService;
import ma.inpt.registry.service.UserService;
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
@RequestMapping("/users")
@Tag(name = "users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping
    @Operation(summary = "Liste des utilisateurs (tri par date d'inscription, pagination)")
    public PageResponse<UserPreview> list(@RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int limit) {
        return userService.list(page, limit);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Donnees completes d'un utilisateur")
    public UserFull get(@PathVariable String id) {
        return userService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creer un utilisateur (firstName, lastName, email obligatoires)")
    public UserFull create(@Valid @RequestBody UserCreate body) {
        return userService.create(body);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Modifier un utilisateur (champs envoyes seulement, email interdit)")
    public UserFull update(@PathVariable String id, @Valid @RequestBody UserUpdate body) {
        return userService.update(id, body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur (ses modeles et evaluations sont supprimes)")
    public IdResponse delete(@PathVariable String id) {
        return userService.delete(id);
    }

    @GetMapping("/{id}/models")
    @Operation(summary = "Modeles d'un utilisateur (tri par date de publication, pagination)")
    public PageResponse<ModelPreview> models(@PathVariable String id,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int limit) {
        return userService.models(id, page, limit);
    }

    @GetMapping("/{id}/evaluations")
    @Operation(summary = "Evaluations publiees par un utilisateur (tri par date, pagination)")
    public PageResponse<EvaluationView> evaluations(@PathVariable String id,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int limit) {
        return evaluationService.byAuthor(id, page, limit);
    }
}
