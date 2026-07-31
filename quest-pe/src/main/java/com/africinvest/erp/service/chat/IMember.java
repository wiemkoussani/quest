package com.africinvest.erp.service.chat;

import com.africinvest.erp.domain.chat.ChatBotMember;
import com.africinvest.erp.domain.chat.DeletedMember;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.chat.ChatBotMemberDto;
import com.africinvest.erp.dto.chat.DeletedMemberDto;
import com.africinvest.erp.dto.investor.InvestorMemberDto;
import com.africinvest.erp.dto.investor.InvestorVehicleMemberDto;
import com.africinvest.erp.dto.userManagement.AIUserMemberSummaryDto;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "memberType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Investor.class, name = "INVESTOR"),
    @JsonSubTypes.Type(value = InvestorMemberDto.class, name = "INVESTOR"),
    @JsonSubTypes.Type(value = AIUser.class, name = "AI_USER"),
    @JsonSubTypes.Type(value = AIUserMemberSummaryDto.class, name = "AI_USER"),
    @JsonSubTypes.Type(value = DeletedMemberDto.class, name = "DELETED_MEMBER"),
    @JsonSubTypes.Type(value = DeletedMember.class, name = "DELETED_MEMBER"),
    @JsonSubTypes.Type(value = InvestorVehicle.class, name = "VEHICLE"),
    @JsonSubTypes.Type(value = InvestorVehicleMemberDto.class, name = "VEHICLE"),
    @JsonSubTypes.Type(value = ChatBotMemberDto.class, name = "CHATBOT_MEMBER"),
    @JsonSubTypes.Type(value = ChatBotMember.class, name = "CHATBOT_MEMBER"),

})
public interface IMember {

  Long getId();

}
