package com.africinvest.migration.partitions.bloc66;

import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.repository.chat.IMemberRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.service.chat.IMember;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_328_0__addVehiclesToMemberTable extends BaseJavaMigration {

  private final InvestorVehicleRepository investorVehicleRepository = SpringUtility.getBean(
      InvestorVehicleRepository.class);

  private final IMemberRepository memberRepository = SpringUtility.getBean(
      IMemberRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Member> members = memberRepository.findAll();
    List<InvestorVehicle> vehicles = (List<InvestorVehicle>) investorVehicleRepository.findAll();
    vehicles.forEach(investorVehicle -> {
      if (!isExist(members, investorVehicle))
        members.add(new Member(investorVehicle));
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
