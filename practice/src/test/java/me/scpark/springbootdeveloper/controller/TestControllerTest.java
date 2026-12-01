package me.scpark.springbootdeveloper.controller;

import me.scpark.springbootdeveloper.entity.Member;
import me.scpark.springbootdeveloper.repository.MemberRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.sql.init.mode=never")
@AutoConfigureMockMvc
@Transactional
class TestControllerTest {
    @Autowired MockMvc mvc;
    @Autowired MemberRepository members;

    @ParameterizedTest
    @ValueSource(strings = {"/test", "/api/members"})
    void returnsSavedMember(String path) throws Exception {
        Member saved = members.save(new Member("홍길동", "hong@example.com"));

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(saved.getId()))
                .andExpect(jsonPath("$[0].name").value("홍길동"));
    }
}
