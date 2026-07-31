package com.africinvest.migration.partitions.bloc51;

import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.chat.IMemberRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.chat.IMember;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_280_0__addUsersAndInvestorsToMemberTable extends BaseJavaMigration {

  private final AIUserRepository aiUserRepository = SpringUtility.getBean(
      AIUserRepository.class);
  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);

  private final IMemberRepository memberRepository = SpringUtility.getBean(
      IMemberRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Member> members = memberRepository.findAll();
    List<AIUser> users = aiUserRepository.findAll();
    List<Investor> investors = investorRepository.findAll();
    users.forEach(user -> {
      if (!isExist(members, user))
        members.add(new Member(user));
    });
    investors.forEach(investor -> {
      if (investor.getClass().equals(Investor.class) && !isExist(members, investor))
        members.add(new Member(investor));
    });
    memberRepository.saveAll(members);
  }

  boolean isExist(List<Member> members, IMember member) {
    for (Member member1 : members) {
      if (member1.getMember().getClass().equals(member.getClass()) && member.getId().equals(member1.getMember().getId())) {
        return true;
      }
    }
    return false;
  }
}
