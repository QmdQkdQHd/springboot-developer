package me.scpark.springbootdeveloper.controller;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuizController.class)
class QuizControllerTest {
    @Autowired MockMvc mvc;

    @ParameterizedTest
    @CsvSource({"1,201,Created!", "2,400,Bad Request!", "13,200,OK!"})
    void getsQuiz(int code, int expected, String body) throws Exception {
        mvc.perform(get("/quiz").param("code", String.valueOf(code)))
                .andExpect(status().is(expected)).andExpect(content().string(body));
    }

    @ParameterizedTest
    @CsvSource({"1,403,Forbidden!", "13,200,OK!"})
    void postsQuiz(int value, int expected, String body) throws Exception {
        mvc.perform(post("/quiz").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":" + value + "}"))
                .andExpect(status().is(expected)).andExpect(content().string(body));
    }
}
