package com.africinvest.erp.domain.chat;

import com.africinvest.erp.domain.document.Document;
import java.util.Date;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;


@Entity
@Getter
@Setter
public class Conversation {

  @OneToMany(mappedBy = "conversation")
  Set<ConversationMember> conversationMembers;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;
  private Date dateOfLastMessage;
  private boolean isGroup;
  @OneToMany(fetch = FetchType.LAZY)
  private Set<Message> messages;

  @OneToOne
  private Document image;
  @OneToOne
  private Message lastMessage;

  @Column(columnDefinition = "boolean default false")
  private boolean isChatBot = false;
}
