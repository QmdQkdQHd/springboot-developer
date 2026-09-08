package me.scpark.springbootdeveloper.repository;

import me.scpark.springbootdeveloper.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
}