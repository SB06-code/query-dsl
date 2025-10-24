package codeit.sb06.querydsl;

import codeit.sb06.querydsl.dto.MemberSearchCondition;
import codeit.sb06.querydsl.entity.Member;
import codeit.sb06.querydsl.entity.Team;
import codeit.sb06.querydsl.repository.MemberRepository;
import codeit.sb06.querydsl.repository.TeamRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class QueryDslApplicationTests {

    @Autowired
    EntityManager em;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    TeamRepository teamRepository;

    // 테스트 시작 전 데이터 초기화
    @BeforeEach
    void initData() {
        Team teamA = new Team("Team A");
        Team teamB = new Team("Team B");
        teamRepository.save(teamA);
        teamRepository.save(teamB);

        memberRepository.save(new Member("User 1", 10, teamA));
        memberRepository.save(new Member("User 2", 20, teamA));
        memberRepository.save(new Member("User 3", 30, teamB));
        memberRepository.save(new Member("User 4", 40, teamB));
    }

    @Test
    void searchTest_findAll() {
        // 조건 없음 (전체 조회)
        MemberSearchCondition condition = new MemberSearchCondition();
        List<Member> result = memberRepository.search(condition);
        assertThat(result).hasSize(4);
    }

    @Test
    void searchTest_ByUsername() {
        // 이름으로 검색
        MemberSearchCondition condition = new MemberSearchCondition();
        condition.setUsername("User 1");

        List<Member> result = memberRepository.search(condition);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("User 1");
    }

    @Test
    void searchTest_ByTeamName() {
        // 팀명으로 검색
        MemberSearchCondition condition = new MemberSearchCondition();
        condition.setTeamName("Team B");

        List<Member> result = memberRepository.search(condition);
        assertThat(result).hasSize(2); // User 3, User 4
        assertThat(result).extracting("username").containsExactly("User 3", "User 4");
    }

    @Test
    void searchTest_ByAgeRange() {
        // 나이 20 ~ 30 사이 검색
        MemberSearchCondition condition = new MemberSearchCondition();
        condition.setAgeGoe(20);
        condition.setAgeLoe(30);

        List<Member> result = memberRepository.search(condition);
        assertThat(result).hasSize(2); // User 2(20), User 3(30)
        assertThat(result).extracting("username").containsExactly("User 2", "User 3");
    }

    @Test
    void searchTest_ComplexCondition() {
        // 복합 조건 (Team A 소속, 15세 이상)
        MemberSearchCondition condition = new MemberSearchCondition();
        condition.setTeamName("Team A");
        condition.setAgeGoe(15);

        List<Member> result = memberRepository.search(condition);
        assertThat(result).hasSize(1); // User 2(20)
        assertThat(result.get(0).getUsername()).isEqualTo("User 2");
    }
}
