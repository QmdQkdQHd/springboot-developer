package me.scpark.springbootdeveloper.controller;

import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.scpark.springbootdeveloper.dto.*;
import me.scpark.springbootdeveloper.service.BlogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class BlogApiController {
    private final BlogService blogService;

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@RequestBody AddArticleRequest request) {
        var saved = new ArticleResponse(blogService.save(request));
        return ResponseEntity.created(URI.create("/api/articles/" + saved.id())).body(saved);
    }

    @GetMapping
    public List<ArticleResponse> list() {
        return blogService.findAll().stream().map(ArticleResponse::new).toList();
    }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable("id") long id) {
        return new ArticleResponse(blogService.findById(id));
    }

    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable("id") long id, @RequestBody UpdateArticleRequest request) {
        return new ArticleResponse(blogService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        blogService.delete(id);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
