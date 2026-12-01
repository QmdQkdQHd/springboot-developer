package me.scpark.springbootdeveloper.dto;

import me.scpark.springbootdeveloper.domain.Article;

public record AddArticleRequest(String title, String content) {
    public Article toEntity() {
        return new Article(title, content);
    }
}
