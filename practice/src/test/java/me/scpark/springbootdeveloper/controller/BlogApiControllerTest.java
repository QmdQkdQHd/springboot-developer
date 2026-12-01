package me.scpark.springbootdeveloper.controller;

import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import com.fasterxml.jackson.databind.ObjectMapper;
import me.scpark.springbootdeveloper.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.sql.init.mode=never")
@WithMockUser
@AutoConfigureMockMvc
@Transactional
class BlogApiControllerTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void createsReadsUpdatesAndDeletesAnArticle() throws Exception {
        var saved = mvc.perform(post("/api/articles").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(new AddArticleRequest("제목", "본문"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("제목"))
                .andReturn().getResponse();
        long id = json.readTree(saved.getContentAsByteArray()).get("id").asLong();

        mvc.perform(get("/api/articles")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get("/api/articles/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("본문"));
        mvc.perform(put("/api/articles/{id}", id).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(new UpdateArticleRequest("수정", "새 본문"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("수정"));
        mvc.perform(get("/api/articles/{id}", id)).andExpect(jsonPath("$.content").value("새 본문"));
        mvc.perform(delete("/api/articles/{id}", id).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/api/articles/{id}", id)).andExpect(status().isNotFound());
    }
}
