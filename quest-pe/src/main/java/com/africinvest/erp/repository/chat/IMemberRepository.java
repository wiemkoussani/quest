package com.africinvest.erp.repository.chat;

import com.africinvest.erp.domain.chat.Member;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;

public interface IMemberRepository extends JpaRepository<Member, Long> {

  @NativeQuery("select * from member where member_id = ?1 and member_type = ?2 LIMIT 1")
  Member findByMemberIdAndMemberType(Long memberId, String memberType);

  List<Member> findByIdIn(List<Long> memberIds);

  @NativeQuery("select  distinct member.* from member , ai_users " +
      "where  ((member.member_type ='AI_USER' and member.member_id = ai_users.id " +
      "and (ai_users.firstName LIKE %?1% OR ai_users.lastName LIKE %?1% ) and ai_users.disabled=false)) and  member.id not in ?2")
  Page<Member> findPartialByWordSearch(String word, List<Member> excludedMembers, Pageable pageable);

  @NativeQuery("select  count(distinct member.id) from member , ai_users " +
      "where ((member.member_type ='AI_USER' and member.member_id = ai_users.id " +
      "and ( ai_users.firstName LIKE %?1% OR ai_users.lastName LIKE %?1% ) and ai_users.disabled=false)) and member.id not in ?2")
  Long countByWordSearch(String word, List<Member> excludedMembers);

  @NativeQuery("select  distinct member.* from member , ai_users " +
      "where  ((member.member_type ='AI_USER' and member.member_id = ai_users.id " +
      "and (ai_users.firstName LIKE %?1% OR ai_users.lastName LIKE %?1% ) and ai_users.disabled=false))")
  List<Member> getSearchedMembers(String word);

  @NativeQuery("select  distinct member.* from member , ai_users " +
      "where (member.member_type ='AI_USER' and member.member_id = ai_users.id " +
      "and (ai_users.firstName LIKE %?1% OR ai_users.lastName LIKE %?1% ) and ai_users.disabled=false)")
  Page<Member> findByPage(String word, Pageable pageable);

  @NativeQuery("select  count(distinct member.id) from member , ai_users " +
      "where (member.member_type ='AI_USER' and member.member_id = ai_users.id " +
      "and (ai_users.firstName LIKE %?1% OR ai_users.lastName LIKE %?1% ) and ai_users.disabled=false)")
  Long countMembers(String word);

  @NativeQuery("select member.* from  member where member.member_type = ?1")
  List<Member> findByType(String type);

  @NativeQuery("select member_id from member where member_type='INVESTOR' group by member_type,member_id having count(member_id) > 1")
  List<Long> findAllDuplicatedInvestorMembersIds();

  @NativeQuery("SELECT * FROM member WHERE member_id = ?1 AND id NOT IN (SELECT id FROM (SELECT id FROM member WHERE member_id = ?1 ORDER BY id ASC LIMIT 1) AS limited_member)")
  List<Member> findAllMembersToBeRemoved(Long memberId);

  void deleteByIdIn(List<Long> ids);
}
