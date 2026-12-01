package me.scpark.springbootdeveloper.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Lob
    @Column(nullable = false)
    private String content;

    public Article(String title, String content) {
        update(title, content);
    }

    public void update(String title, String content) {
        if (title == null || title.isBlank() || title.length() > 255) {
            throw new IllegalArgumentException("제목을 1~255자로 입력하세요.");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("본문을 입력하세요.");
        }
        this.title = title;
        this.content = content;
    }
}
