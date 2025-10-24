package codeit.sb06.querydsl.repository;

import codeit.sb06.querydsl.dto.MemberSearchCondition;
import codeit.sb06.querydsl.entity.Member;

import java.util.List;

public interface MemberRepositoryCustom {
    List<Member> search(MemberSearchCondition condition);
}