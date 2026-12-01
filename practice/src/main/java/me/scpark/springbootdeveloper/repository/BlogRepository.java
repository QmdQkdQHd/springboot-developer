package me.scpark.springbootdeveloper.repository;

import java.util.List;
import me.scpark.springbootdeveloper.domain.Article;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogRepository extends JpaRepository<Article, Long> {
    List<Article> findAllByOrderByIdAsc();
}
