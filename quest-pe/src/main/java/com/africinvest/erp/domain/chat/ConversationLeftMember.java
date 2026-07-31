package com.africinvest.erp.domain.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.util.Date;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class ConversationLeftMember {
  @EmbeddedId
  private ConversationMemberId id;

  private Long idConversation;

  @ManyToOne
  @MapsId("memberId")
  @JoinColumn(name = "new_member_id", insertable = false, updatable = false)
  private Member member;

  @Column(name = "date_on_which_member_left_group")
  private Date dateOnWhichMemberLeftGroup;

  @Column(name = "date_on_which_member_delete_conversation")
  private Date dateOnWhichMemberDeleteConversation;
}
