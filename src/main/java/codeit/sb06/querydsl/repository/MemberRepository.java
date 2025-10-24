package codeit.sb06.querydsl.repository;

import codeit.sb06.querydsl.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long>, MemberRepositoryCustom {
    // JpaRepository의 기본 메소드 (예: findById, findAll 등)
    // +
    // MemberRepositoryCustom의 search 메소드를 모두 사용 가능
}