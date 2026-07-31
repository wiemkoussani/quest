package com.africinvest.erp.dto.forum;


import com.africinvest.erp.dto.chat.MessageDocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import java.util.Set;
import lombok.Data;

@Data
public class CommentDto {

  public Set<AIUserDto> selectedMentionUser;
  private Long id;
  private String content;
  private Long dateTimeCreation;
  private AIUserDto author;
  private Set<MessageDocumentDto> documents;
  private List<CommentReactionDto> reactions;
  private List<CommentDto> replies;

}
