package me.scpark.springbootdeveloper;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JUnitPracticeTest {
    private static List<String> initial;
    private List<String> names;

    @BeforeAll
    static void setUpClass() { initial = List.of("홍길동"); }

    @BeforeEach
    void setUp() { names = new ArrayList<>(initial); }

    @Test
    void addsAName() {
        names.add("김지수");
        assertEquals(2, names.size());
        assertThat(names).containsExactly("홍길동", "김지수");
    }

    @Test
    void comparesValues() {
        assertThat(names).containsExactly("홍길동");
        assertThat(15).isPositive().isGreaterThan(0);
        assertThat(0).isZero();
        assertThat(-5).isNegative();
    }

    @AfterEach
    void checkOriginal() { assertThat(initial).containsExactly("홍길동"); }

    @AfterAll
    static void tearDownClass() { initial = null; }
}
