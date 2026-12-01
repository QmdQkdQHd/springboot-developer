package me.scpark.springbootdeveloper.service;

import lombok.RequiredArgsConstructor;
import me.scpark.springbootdeveloper.entity.Member;
import me.scpark.springbootdeveloper.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    public Member saveMember(Member member) {
        return memberRepository.save(member);
    }

    public List<Member> findAllMembers() {
        return memberRepository.findAll();
    }
}