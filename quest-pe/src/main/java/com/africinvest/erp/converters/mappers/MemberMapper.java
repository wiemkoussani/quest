package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.chat.ChatBotMember;
import com.africinvest.erp.domain.chat.DeletedMember;
import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.chat.ChatBotMemberDto;
import com.africinvest.erp.dto.chat.DeletedMemberDto;
import com.africinvest.erp.dto.chat.MemberDto;
import com.africinvest.erp.dto.investor.InvestorMemberDto;
import com.africinvest.erp.dto.investor.InvestorVehicleMemberDto;
import com.africinvest.erp.dto.userManagement.AIUserMemberSummaryDto;
import com.africinvest.erp.repository.chat.IMemberRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.chat.IMember;
import java.util.List;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, InvestorMapper.class})
public abstract class MemberMapper {

  @Autowired
  protected AIUserMapper aiUserMapper;

  @Autowired
  protected IMemberRepository memberRepository;

  @Autowired
  protected InvestorMapper investorMapper;

  @Autowired
  protected InvestorVehicleMapper investorVehicleMapper;

  @Autowired
  protected DeletedMemberMapper deletedMemberMapper;

  @Autowired
  protected InvestorRepository investorRepository;

  @Autowired
  protected ChatBotMemberMapper chatBotMemberMapper;

  @Mapping(target = "member", source = "member", qualifiedByName = "convertIMemberToRelatedEntity")
  @Mapping(target = "type", constant = "USER")
  @Mapping(target = "name", source = "member", qualifiedByName = "getMemberName")
  public abstract MemberDto memberToMemberDto(Member member);

  @Mapping(target = "member", source = "member", qualifiedByName = "convertIMemberToRelatedEntity")
  @Mapping(target = "type", constant = "USER")
  @Mapping(target = "name", source = "member", qualifiedByName = "getMemberName")
  public abstract List<MemberDto> memberListToMemberDtoList(List<Member> member);

  @Mapping(target = "member", source = "member", qualifiedByName = "convertIMemberToRelatedEntity")
  @Mapping(target = "type", constant = "USER")
  @Mapping(target = "name", source = "member", qualifiedByName = "getMemberName")
  public abstract Set<MemberDto> memberSetToMemberDtoSet(Set<Member> member);

  @Mapping(target = "member", source = "memberDto", qualifiedByName = "convertIMemberDtoToRelatedEntity")
  public abstract Member memberDtoToMember(MemberDto memberDto);

  @Mapping(target = "member", source = "memberDto", qualifiedByName = "convertIMemberDtoToRelatedEntity")
  public abstract List<Member> memberDtoListToMemberList(List<MemberDto> memberDto);

  @Named("convertIMemberToRelatedEntity")
  protected IMember convertIMemberToRelatedEntity(IMember member) {
    if (member instanceof AIUser aiuser) {
      return aiUserMapper.aiUserToAIUserMemberSummaryDto(aiuser);
    } else if (member instanceof InvestorVehicle investorVehicle) {
      return investorVehicleMapper.investorVehicleToInvestorVehicleMemberDto(investorVehicle);
    } else if (member instanceof Investor investor) {
      return investorMapper.investorToInvestorMemberDto(investor);
    } else if (member instanceof DeletedMember deletedMember) {
      return deletedMemberMapper.deletedMemberToDeletedMemberDto(deletedMember);
    } else if (member instanceof ChatBotMember chatBotMember) {
      return chatBotMemberMapper.chatBotMemberToChatBotMemberDto(chatBotMember);
    }

    return null;
  }

  @Named("getMemberName")
  protected String getMemberName(IMember member) {
    if (member instanceof AIUser aiuser) {
      return aiuser.getFullName();
    } else if (member instanceof InvestorVehicle investor) {
      return investor.getName();
    } else if (member instanceof Investor investor) {
      return investorRepository.findByInvestorEntityId(investor.getInvestorEntity().getId()).getInvestorEntity().getName();
    } else if (member instanceof DeletedMember deletedMember) {
      return deletedMember.getName();
    } else if (member instanceof ChatBotMember chatBotMember) {
      return chatBotMember.getName();
    }

    return null;
  }

  @Named("convertIMemberDtoToRelatedEntity")
  protected IMember convertIMemberDtoToRelatedEntity(MemberDto memberDto) {
    if (memberDto.getMember() == null) {
      Member member = memberRepository.findById(memberDto.getId()).orElse(null);
      if (member != null) {
        return member.getMember();
      }
    } else {
      if (memberDto.getMember() instanceof AIUserMemberSummaryDto aiUserMemberSummaryDto) {
        return aiUserMapper.aiUserMemberSummaryDtoToAIUser(aiUserMemberSummaryDto);
      } else if (memberDto.getMember() instanceof InvestorMemberDto investorMemberDto) {
        return investorMapper.investorMemberDtoToInvestor(investorMemberDto);
      } else if (memberDto.getMember() instanceof InvestorVehicleMemberDto investorVehicleMemberDto) {
        return investorVehicleMapper.investorVehicleMemberDtoToInvestorVehicle(investorVehicleMemberDto);
      } else if (memberDto.getMember() instanceof DeletedMemberDto deletedMemberDto) {
        return deletedMemberMapper.deletedMemberDtoTodeletedMember(deletedMemberDto);
      } else if (memberDto.getMember() instanceof ChatBotMemberDto chatBotMemberDto) {
        return chatBotMemberMapper.chatBotMemberDtoToChatBotMember(chatBotMemberDto);
      }

    }
    return null;
  }

}
