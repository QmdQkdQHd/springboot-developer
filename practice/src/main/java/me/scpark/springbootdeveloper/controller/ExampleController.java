package me.scpark.springbootdeveloper.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ExampleController {
    @GetMapping("/thymeleaf/example")
    public String example(Model model) {
        model.addAttribute("person", new Person("홍길동", 11, List.of("운동", "독서")));
        model.addAttribute("today", LocalDate.now());
        return "example";
    }

    public record Person(String name, int age, List<String> hobbies) {}
}
