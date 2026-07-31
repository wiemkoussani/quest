package com.africinvest.erp.domain.chat;

import com.africinvest.erp.enumerations.ChatMessageTypeEnum;
import jakarta.persistence.*;
import java.util.*;
import lombok.Data;

@Entity
@Data
public class Message {

  @ElementCollection
  List<MessageReaction> reactions = new ArrayList<>();
  @ElementCollection
  Set<MessageDocument> documents = new HashSet<>();

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(columnDefinition = "TEXT")
  private String content;
  private Date sendingTime;
  @ManyToOne
  @JoinColumn(name = "new_member_id")
  private Member sender;

  private String senderName;
  @ManyToOne(fetch = FetchType.LAZY)
  private Conversation conversation;
  private boolean isRead;
  private boolean isDeleted;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ChatMessageTypeEnum type;
  @ManyToMany
  @JoinTable(name = "Message_MentionedMembers", joinColumns = @JoinColumn(name = "MESSAGE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<Member> mentions;
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "message_id")
  private Message message;
  @ManyToMany
  @JoinTable(name = "Message_UpdatedMembers", joinColumns = @JoinColumn(name = "MESSAGE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private Set<Member> memberUpdates;
  private boolean edited;
  private Date editeDate;
  private boolean forwarded;
  private String forwardedFrom;
  private Date fowardedFromDate;
}
