package com.africinvest.erp.domain.chat;

import com.africinvest.erp.enumerations.ReactionsEnum;
import jakarta.persistence.*;
import java.util.Date;
import lombok.Data;

@Embeddable
@Data
public class MessageReaction {

  @ManyToOne
  @JoinColumn(name = "member_id")
  Member member;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ReactionsEnum reaction;
  private Date sendingTime;
}
