package me.scpark.springbootdeveloper.repository;

import java.util.List;
import me.scpark.springbootdeveloper.entity.Member;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.jdbc.Sql;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.sql.init.mode=never")
class MemberRepositoryTest {
    @Autowired MemberRepository members;
    @Autowired TestEntityManager em;

    @Test
    @Sql("/insert-members.sql")
    void readsMembersByIdAndName() {
        assertThat(members.findAll()).extracting(Member::getName)
                .containsExactlyInAnyOrder("A", "B", "C");
        Member b = members.findByName("B").orElseThrow();
        assertThat(members.findById(b.getId())).contains(b);
        assertThat(members.findByNameQuery("B")).contains(b);
        assertThat(members.findByName("없는 이름")).isEmpty();
    }

    @Test
    void savesAndDeletesMembers() {
        Member a = members.save(new Member("A", null));
        members.saveAll(List.of(new Member("B", null), new Member("C", null)));
        assertThat(members.count()).isEqualTo(3);

        members.deleteById(a.getId());
        assertThat(members.findById(a.getId())).isEmpty();
        members.deleteAll();
        assertThat(members.count()).isZero();
    }

    @Test
    @Sql("/insert-members.sql")
    void updatesNameThroughDirtyChecking() {
        Member b = members.findByName("B").orElseThrow();
        Long id = b.getId();
        b.changeName("BC");
        em.flush();
        em.clear();

        assertThat(members.findById(id).orElseThrow().getName()).isEqualTo("BC");
    }
}
