package com.africinvest.erp.domain.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
public class ConversationMember {

  @EmbeddedId
  private ConversationMemberId id;

  @ManyToOne
  @MapsId("conversationId")
  @JoinColumn(name = "conversation_id", insertable = false, updatable = false)
  private Conversation conversation;

  @ManyToOne
  @MapsId("memberId")
  @JoinColumn(name = "new_member_id", insertable = false, updatable = false)
  private Member member;

  private boolean isAdmin;

  @Column(columnDefinition = "boolean default false")
  private boolean conversationMuted;

  @Column(name = "date_on_which_member_delete_conversation")
  private Date dateOnWhichMemberDeleteConversation;

  private Date dateOfSight;

  public ConversationMember(ConversationMemberId conversationMemberId) {
    this.id = conversationMemberId;
  }
}
