package me.scpark.springbootdeveloper.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.scpark.springbootdeveloper.entity.Member;
import me.scpark.springbootdeveloper.service.MemberService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @GetMapping({"/test", "/api/members"})
    public List<Member> getAllMembers() {
        return memberService.findAllMembers();
    }

    @PostMapping("/api/members")
    public ResponseEntity<Member> createMember(@RequestBody CreateMemberRequest request) {
        var member = new Member(request.name(), request.email());
        return ResponseEntity.ok(memberService.saveMember(member));
    }

    public record CreateMemberRequest(String name, String email) {}
}
