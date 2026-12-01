package me.scpark.springbootdeveloper.controller;

public class Student {
    private String firstName;
    private String lastName;

    // 생성자 (Constructor)
    public Student(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getter 메서드: 스프링(Jackson 라이브러리)이 JSON 변환할 때 필수
    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}