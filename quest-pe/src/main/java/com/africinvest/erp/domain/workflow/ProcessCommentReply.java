package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessCommentReply {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @OneToOne
  private AIUser user;

  private String userGhost;

  @OneToOne
  private AIUser repliedTo;

  private String repliedToGhost;

  private Date date;

  private String content;

  @ManyToOne
  private ProcessComment parentComment;

  public ProcessCommentReply() {
  }

  public ProcessCommentReply(AIUser aiUser, String content, AIUser repliedTo,
      ProcessComment parentComment) {
    this.content = content;
    this.user = aiUser;
    this.repliedTo = repliedTo;
    this.date = new Date();
    this.parentComment = parentComment;
    this.userGhost = aiUser.getUniqueName();
    this.repliedToGhost = repliedTo.getUniqueName();
  }

  public String getUserGhost() {
    return userGhost;
  }

  public void setUserGhost(String userGhost) {
    this.userGhost = userGhost;
  }

  public String getRepliedToGhost() {
    return repliedToGhost;
  }

  public void setRepliedToGhost(String repliedToGhost) {
    this.repliedToGhost = repliedToGhost;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public AIUser getUser() {
    return user;
  }

  public void setUser(AIUser user) {
    this.user = user;
  }

  public Date getDate() {
    return date;
  }

  public void setDate(Date date) {
    this.date = date;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public ProcessComment getParentComment() {
    return parentComment;
  }

  public void setParentComment(ProcessComment parentComment) {
    this.parentComment = parentComment;
  }

  public AIUser getRepliedTo() {
    return repliedTo;
  }

  public void setRepliedTo(AIUser repliedTo) {
    this.repliedTo = repliedTo;
  }
}
