package me.scpark.springbootdeveloper.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/quiz")
public class QuizController {
    @GetMapping
    public ResponseEntity<String> getQuiz(@RequestParam("code") int code) {
        return switch (code) {
            case 1 -> ResponseEntity.status(HttpStatus.CREATED).body("Created!");
            case 2 -> ResponseEntity.badRequest().body("Bad Request!");
            default -> ResponseEntity.ok("OK!");
        };
    }

    @PostMapping
    public ResponseEntity<String> postQuiz(@RequestBody Code code) {
        if (code.value() == 1) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Forbidden!");
        }
        return ResponseEntity.ok("OK!");
    }

    public record Code(int value) {}
}
