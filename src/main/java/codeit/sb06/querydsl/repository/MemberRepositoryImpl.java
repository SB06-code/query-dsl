package codeit.sb06.querydsl.repository;

import codeit.sb06.querydsl.dto.MemberSearchCondition;
import codeit.sb06.querydsl.entity.Member;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

import java.util.List;

import static codeit.sb06.querydsl.entity.QMember.member;
import static codeit.sb06.querydsl.entity.QTeam.team;

@RequiredArgsConstructor // JPAQueryFactory 주입
public class MemberRepositoryImpl implements MemberRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Member> search(MemberSearchCondition condition) {
        return queryFactory
                .selectFrom(member)
                .leftJoin(member.team, team) // QMember.member, QTeam.team
                .where(
                        // 📌 동적 쿼리의 핵심: BooleanExpression
                        usernameEq(condition.getUsername()),
                        teamNameEq(condition.getTeamName()),
                        ageGoe(condition.getAgeGoe()),
                        ageLoe(condition.getAgeLoe())
                )
                .fetch();
    }

    // 동적 쿼리를 위한 BooleanExpression 메소드
    //  - null을 반환하면 where 절에서 자동으로 무시됨
    //  - 재사용 및 조합(Composition)이 가능하여 매우 유용함

    private BooleanExpression usernameEq(String username) {
        // if (StringUtils.hasText(username)) { return member.username.eq(username); }
        // else { return null; }
        return StringUtils.hasText(username) ? member.username.eq(username) : null;
    }

    private BooleanExpression teamNameEq(String teamName) {
        return StringUtils.hasText(teamName) ? team.name.eq(teamName) : null;
    }

    private BooleanExpression ageGoe(Integer ageGoe) { // Greater Or Equal (>=)
        return ageGoe != null ? member.age.goe(ageGoe) : null;
    }

    private BooleanExpression ageLoe(Integer ageLoe) { // Less Or Equal (<=)
        return ageLoe != null ? member.age.loe(ageLoe) : null;
    }
}