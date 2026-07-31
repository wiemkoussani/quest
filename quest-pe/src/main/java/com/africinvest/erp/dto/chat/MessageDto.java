package com.africinvest.erp.dto.chat;

import com.africinvest.erp.enumerations.ChatMessageTypeEnum;
import lombok.Data;

import java.util.*;

@Data
public class MessageDto {

  private Long id;

  private String content;

  private Date sendingTime;

  private MemberDto sender;

  private String senderName;

  private boolean isRead;

  private Long conversation;

  private Set<MessageDocumentDto> documents = new HashSet<>();

  private boolean isDeleted;

  private List<MemberDto> mentions = new ArrayList<>();

  private List<MessageReactionDto> reactions;

  private ChatMessageTypeEnum type;

  private MessageDto message;

  private Set<MemberDto> membersUpdates;

  private boolean edited;

  private Date editeDate;

  private boolean forwarded;

  private String forwardedFrom;

  private Date fowardedFromDate;
}
