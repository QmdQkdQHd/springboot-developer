package me.scpark.springbootdeveloper.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import me.scpark.springbootdeveloper.domain.Article;
import me.scpark.springbootdeveloper.dto.AddArticleRequest;
import me.scpark.springbootdeveloper.dto.UpdateArticleRequest;
import me.scpark.springbootdeveloper.repository.BlogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BlogApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BlogRepository blogRepository;

    @BeforeEach
    void setUp() {
        blogRepository.deleteAll();
    }

    @Test
    @DisplayName("글 생성 시 요청한 제목과 본문이 DB에 저장된다")
    void addArticle() throws Exception {
        // Given
        AddArticleRequest request = new AddArticleRequest("실습 일지", "첫 글을 작성했다.");
        String json = objectMapper.writeValueAsString(request);

        // When
        ResultActions result = mockMvc.perform(post("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));

        // Then
        result.andExpect(status().isCreated());
        List<Article> articles = blogRepository.findAll();
        assertThat(articles).hasSize(1);
        assertThat(articles.get(0).getTitle()).isEqualTo(request.title());
        assertThat(articles.get(0).getContent()).isEqualTo(request.content());
    }

    @Test
    @DisplayName("글 한 건을 조회하면 저장한 제목과 본문을 반환한다")
    void findArticle() throws Exception {
        // Given
        Article saved = blogRepository.save(new Article("조회할 글", "본문을 확인한다."));

        // When
        ResultActions result = mockMvc.perform(get("/api/articles/{id}", saved.getId()));

        // Then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(saved.getTitle()))
                .andExpect(jsonPath("$.content").value(saved.getContent()));
    }

    @Test
    @DisplayName("글 수정 후 DB를 다시 조회하면 새 제목과 본문이 남는다")
    void updateArticle() throws Exception {
        // Given
        Article saved = blogRepository.save(new Article("수정 전 제목", "첫 번째 초안"));
        UpdateArticleRequest request = new UpdateArticleRequest("수정 후 제목", "고친 본문");
        String json = objectMapper.writeValueAsString(request);

        // When
        ResultActions result = mockMvc.perform(put("/api/articles/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));

        // Then
        result.andExpect(status().isOk());
        Article updated = blogRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo(request.title());
        assertThat(updated.getContent()).isEqualTo(request.content());
    }

    @Test
    @DisplayName("글 삭제 후 DB의 글 목록이 비어 있다")
    void deleteArticle() throws Exception {
        // Given
        Article saved = blogRepository.save(new Article("삭제할 글", "임시 메모"));

        // When
        ResultActions result = mockMvc.perform(delete("/api/articles/{id}", saved.getId()));

        // Then
        result.andExpect(status().isOk());
        assertThat(blogRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("글 목록에서 저장한 두 글의 제목과 본문을 확인할 수 있다")
    void findAllArticles() throws Exception {
        // Given
        Article first = blogRepository.save(new Article("첫째 글", "첫째 본문"));
        Article second = blogRepository.save(new Article("둘째 글", "둘째 본문"));

        // When
        ResultActions result = mockMvc.perform(get("/api/articles"));

        // Then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value(first.getTitle()))
                .andExpect(jsonPath("$[0].content").value(first.getContent()))
                .andExpect(jsonPath("$[1].title").value(second.getTitle()))
                .andExpect(jsonPath("$[1].content").value(second.getContent()));
    }
}
