package ma.inpt.registry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.service.ModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tags")
@Tag(name = "tags")
public class TagController {

    @Autowired
    private ModelService modelService;

    @GetMapping
    @Operation(summary = "Liste des tags (ordre alphabetique, pagination)")
    public PageResponse<String> list(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int limit) {
        return modelService.tags(page, limit);
    }

    @GetMapping("/{tag}/models")
    @Operation(summary = "Modeles associes a un tag (tri par date de publication, pagination)")
    public PageResponse<ModelPreview> models(@PathVariable String tag,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int limit) {
        return modelService.byTag(tag, page, limit);
    }
}
