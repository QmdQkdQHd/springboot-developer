package me.scpark.springbootdeveloper.dto;

import me.scpark.springbootdeveloper.domain.Article;

public record ArticleListViewResponse(Long id, String title) {
    public ArticleListViewResponse(Article article) {
        this(article.getId(), article.getTitle());
    }
}
