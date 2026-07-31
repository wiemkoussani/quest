package com.africinvest.erp.dto.chat;



import com.africinvest.erp.enumerations.ReactionsEnum;
import java.util.Date;
import lombok.Data;

@Data
public class MessageReactionDto {

  private MemberDto member;

  private ReactionsEnum reaction;

  private Date sendingTime;
}
