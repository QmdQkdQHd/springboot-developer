package me.scpark.springbootdeveloper.repository;

import java.util.Optional;
import me.scpark.springbootdeveloper.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByName(String name);

    @Query("select m from Member m where m.name = :name")
    Optional<Member> findByNameQuery(@Param("name") String name);
}
