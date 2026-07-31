package com.africinvest.erp.domain.ai.chatbot.message;

import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Builder
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AIMessage {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Lob
  @Column(columnDefinition = "LONGTEXT")
  private String content;

  private LocalDateTime timestamp;

  @Enumerated(EnumType.STRING)
  @Column(columnDefinition = "varchar(255)")
  private MessageSender sender;


  @ElementCollection
  @CollectionTable(
      name = "ai_message_attached_files",
      joinColumns = @JoinColumn(name = "ai_message_id")
  )
  private List<AttachedFile> attachedFiles = new ArrayList<>();

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "conversation_id")
  private AIConversation conversation;

  @Lob
  @Column(columnDefinition = "LONGTEXT")
  private String formattedContent;


}
