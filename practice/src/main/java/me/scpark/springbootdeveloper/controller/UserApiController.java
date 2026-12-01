package me.scpark.springbootdeveloper.controller;

import lombok.RequiredArgsConstructor;
import me.scpark.springbootdeveloper.dto.AddUserRequest;
import me.scpark.springbootdeveloper.service.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class UserApiController {
    private final UserService users;

    @PostMapping("/user")
    public String signup(@RequestParam("email") String email,
                         @RequestParam("password") String password,
                         RedirectAttributes redirect) {
        try {
            users.register(new AddUserRequest(email, password));
            return "redirect:/login?registered";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            redirect.addFlashAttribute("error", "이미 가입한 이메일입니다.");
        }
        return "redirect:/signup";
    }
}
