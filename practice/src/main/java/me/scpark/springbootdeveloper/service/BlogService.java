package me.scpark.springbootdeveloper.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.scpark.springbootdeveloper.domain.Article;
import me.scpark.springbootdeveloper.dto.AddArticleRequest;
import me.scpark.springbootdeveloper.dto.UpdateArticleRequest;
import me.scpark.springbootdeveloper.repository.BlogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BlogService {
    private final BlogRepository articles;

    public List<Article> findAll() {
        return articles.findAllByOrderByIdAsc();
    }

    public Article findById(long id) {
        return articles.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "글을 찾을 수 없습니다."));
    }

    @Transactional
    public Article save(AddArticleRequest request) {
        return articles.save(request.toEntity());
    }

    @Transactional
    public Article update(long id, UpdateArticleRequest request) {
        Article article = findById(id);
        article.update(request.title(), request.content());
        return article;
    }

    @Transactional
    public void delete(long id) {
        articles.delete(findById(id));
    }
}
