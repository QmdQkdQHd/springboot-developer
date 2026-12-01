package me.scpark.springbootdeveloper.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import me.scpark.springbootdeveloper.domain.User;
import me.scpark.springbootdeveloper.dto.AddUserRequest;
import me.scpark.springbootdeveloper.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Transactional
    public void register(AddUserRequest request) {
        String email = request.email() == null ? "" : request.email().strip().toLowerCase(Locale.ROOT);
        String password = request.password();
        if (email.isBlank() || !email.contains("@") || email.length() > 254) {
            throw new IllegalArgumentException("이메일을 확인하세요.");
        }
        if (password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("비밀번호를 입력하세요 (최대 72바이트).");
        }
        users.saveAndFlush(new User(email, encoder.encode(password)));
    }
}
