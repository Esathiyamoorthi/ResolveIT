package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.ArticleRequest;
import com.resolveit.resolveitapp.dto.ArticleResponse;
import com.resolveit.resolveitapp.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/resolveit/knowledge")
    public List<ArticleResponse> search(@RequestParam(name = "q", required = false) String q) {
        return articleService.search(q);
    }

    @GetMapping("/resolveit/knowledge/{id}")
    public ArticleResponse get(@PathVariable Long id) {
        return articleService.get(id);
    }

    @PostMapping("/resolveit/agent/knowledge")
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return articleService.create(request);
    }

    @PutMapping("/resolveit/agent/knowledge/{id}")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return articleService.update(id, request);
    }

    @DeleteMapping("/resolveit/admin/knowledge/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        articleService.delete(id);
    }
}
