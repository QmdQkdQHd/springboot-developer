package me.scpark.springbootdeveloper.controller;

import me.scpark.springbootdeveloper.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.sql.init.mode=never")
@AutoConfigureMockMvc
@Transactional
class AccountFlowTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @Test
    void signsUpLogsInReadsArticlesAndLogsOut() throws Exception {
        String email = "student@example.com";
        String password = "practice-password";

        mvc.perform(get("/articles"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/signup")).andExpect(status().isOk());
        mvc.perform(post("/user").with(csrf()).param("email", email).param("password", password))
                .andExpect(redirectedUrl("/login?registered"));
        String stored = users.findByEmailIgnoreCase(email).orElseThrow().getPassword();
        assertThat(stored).isNotEqualTo(password);
        assertThat(encoder.matches(password, stored)).isTrue();

        var login = mvc.perform(formLogin().user(email).password(password))
                .andExpect(authenticated().withUsername(email))
                .andExpect(redirectedUrl("/articles")).andReturn();
        var session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/articles").session(session))
                .andExpect(status().isOk()).andExpect(view().name("articleList"));
        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?logout"));
        assertThat(session.isInvalid()).isTrue();
        mvc.perform(get("/articles")).andExpect(redirectedUrlPattern("**/login"));
    }
}
