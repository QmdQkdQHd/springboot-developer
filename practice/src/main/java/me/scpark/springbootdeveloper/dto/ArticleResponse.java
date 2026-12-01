package me.scpark.springbootdeveloper.dto;

import me.scpark.springbootdeveloper.domain.Article;

public record ArticleResponse(Long id, String title, String content) {
    public ArticleResponse(Article article) {
        this(article.getId(), article.getTitle(), article.getContent());
    }
}
