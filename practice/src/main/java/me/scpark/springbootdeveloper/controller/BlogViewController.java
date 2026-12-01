package me.scpark.springbootdeveloper.controller;

import lombok.RequiredArgsConstructor;
import me.scpark.springbootdeveloper.dto.ArticleListViewResponse;
import me.scpark.springbootdeveloper.dto.ArticleViewResponse;
import me.scpark.springbootdeveloper.service.BlogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class BlogViewController {
    private final BlogService blogService;

    @GetMapping("/articles")
    public String list(Model model) {
        model.addAttribute("articles", blogService.findAll().stream()
                .map(ArticleListViewResponse::new).toList());
        return "articleList";
    }

    @GetMapping("/articles/{id}")
    public String detail(@PathVariable("id") long id, Model model) {
        model.addAttribute("article", new ArticleViewResponse(blogService.findById(id)));
        return "article";
    }

    @GetMapping("/new-article")
    public String editor(@RequestParam(name = "id", required = false) Long id, Model model) {
        var article = id == null ? ArticleViewResponse.blank()
                : new ArticleViewResponse(blogService.findById(id));
        model.addAttribute("article", article);
        return "newArticle";
    }
}
