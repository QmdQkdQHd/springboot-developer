package me.scpark.springbootdeveloper.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloWorldController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello World!";
    }

    @GetMapping("/student")
    public Student getStudent() {
        return new Student("Ramesh", "Fadatare");
    }

    @GetMapping("/student/{firstName}/{lastName}")
    public Student getStudentFromPath(@PathVariable String firstName,
                                      @PathVariable String lastName) {
        return new Student(firstName, lastName);
    }

    @GetMapping("/student/query")
    public Student getStudentFromQuery(@RequestParam String firstName,
                                       @RequestParam String lastName) {
        return new Student(firstName, lastName);
    }
}