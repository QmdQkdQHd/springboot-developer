package me.scpark.springbootdeveloper.dto;

import java.time.LocalDateTime;
import me.scpark.springbootdeveloper.domain.Article;

public record ArticleViewResponse(Long id, String title, String content,
                                  LocalDateTime createdAt, LocalDateTime updatedAt) {
    public ArticleViewResponse(Article article) {
        this(article.getId(), article.getTitle(), article.getContent(),
                article.getCreatedAt(), article.getUpdatedAt());
    }

    public static ArticleViewResponse blank() {
        return new ArticleViewResponse(null, "", "", null, null);
    }
}
