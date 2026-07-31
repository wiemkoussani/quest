package com.africinvest.erp.domain.chat;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.chat.IMember;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import java.io.Serializable;
import org.hibernate.annotations.Any;
import org.hibernate.annotations.AnyDiscriminator;
import org.hibernate.annotations.AnyDiscriminatorValue;
import org.hibernate.annotations.AnyKeyJavaClass;

@Entity
@Table(
    name = "member",
    uniqueConstraints = {@UniqueConstraint(columnNames = {"member_id", "member_type"})})
public class Member implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Any
  @AnyDiscriminator(DiscriminatorType.STRING)
  @AnyDiscriminatorValue(discriminator = "INVESTOR", entity = Investor.class)
  @AnyDiscriminatorValue(discriminator = "AI_USER", entity = AIUser.class)
  @AnyDiscriminatorValue(discriminator = "DELETED_MEMBER", entity = DeletedMember.class)
  @AnyDiscriminatorValue(discriminator = "VEHICLE", entity = InvestorVehicle.class)
  @AnyDiscriminatorValue(discriminator = "CHATBOT_MEMBER", entity = ChatBotMember.class)
  @AnyKeyJavaClass(Long.class)
  @Column(name = "member_type")
  @JoinColumn(name = "member_id")
  @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "memberType")
  @JsonSubTypes({
      @JsonSubTypes.Type(value = Investor.class, name = "INVESTOR"),
      @JsonSubTypes.Type(value = AIUser.class, name = "AI_USER"),
      @JsonSubTypes.Type(value = DeletedMember.class, name = "DELETED_MEMBER"),
      @JsonSubTypes.Type(value = InvestorVehicle.class, name = "VEHICLE"),
      @JsonSubTypes.Type(value = ChatBotMember.class, name = "CHATBOT_MEMBER")
  })
  private Object member;

  public Member(IMember member) {
    this.member = member;
  }

  public Member() {
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public IMember getMember() {
    return (IMember) member;
  }

  public void setMember(IMember member) {
    this.member = member;
  }
}