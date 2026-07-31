package com.africinvest.erp.domain.ai.chatbot.message;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.africinvest.erp.agentic.model.visualization.FormattedContent;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIMessageDTO {

  private Long id;

  private String content;
  private FormattedContent formattedContent;

  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
  private LocalDateTime timestamp;

  private MessageSender sender;

  private long conversationId;

  private List<AttachedFile> attachedFiles = new ArrayList<>();

  public AIMessageDTO withContent(String newContent) {
    AIMessageDTO copy = new AIMessageDTO();
    copy.setId(this.id);
    copy.setContent(newContent);
    copy.setFormattedContent(this.formattedContent);
    copy.setTimestamp(this.timestamp);
    copy.setSender(this.sender);
    copy.setConversationId(this.conversationId);
    copy.setAttachedFiles(this.attachedFiles);
    return copy;
  }

}
