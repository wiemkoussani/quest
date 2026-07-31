package com.africinvest.erp.dto.chat;

import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Data;

@Data
public class ConversationDto {

  private Long id;

  private String name;

  private Set<MemberDto> members = new HashSet<>();

  private Set<Long> messages = new HashSet<>();

  private Date dateOfLastMessage;

  private boolean isGroup;

  private boolean isCurrentMemberLeftGroup;

  private boolean isCurrentMemberAdmin;

  private Long countMessages;

  private DocumentDto image;

  private boolean isConversationMuted;

  private List<MessageSeenDto> membersSeenList = new ArrayList<>();

  private MessageDto lastMessage;

  private boolean seen;

  private Set<MemberDto> leftMembers = new HashSet<>();

  private boolean isChatBot;
}
