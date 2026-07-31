package com.africinvest.erp.domain.ai.chatbot.conversation;

import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

import lombok.*;

// add attributeNode for the lazy relations
@NamedEntityGraph(
        name = "conversation.withAll",
        attributeNodes = {
                @NamedAttributeNode("messages"),
        }
)
@Builder
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AIConversation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;

  private LocalDateTime startedAt;
  private LocalDateTime modifiedAt;
  private LocalDateTime lastSeenAt;
  @Enumerated(EnumType.ORDINAL)
  private ConversationMode conversationMode;

  @Lob
  @Column(columnDefinition = "LONGTEXT")
  private String summary;
  private LocalDateTime lastSummarizedMessageTimeStamp;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private AIUser user;

  @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<AIMessage> messages = new ArrayList<>();;

  @ManyToOne
  @JoinColumn(name = "document_id")
  private Document document;

}
