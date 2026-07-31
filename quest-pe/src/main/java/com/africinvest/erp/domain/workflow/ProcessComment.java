package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessComment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @OneToOne
  private AIUser user;

  private String userGhost;

  private Date date;

  private String content;

  @OneToMany(mappedBy = "parentComment")
  private List<ProcessCommentReply> processCommentReplyList = new ArrayList<>();

  public ProcessComment() {

  }

  public ProcessComment(AIUser user, String content) {
    this.user = user;
    this.userGhost = user.getUniqueName();
    this.date = new Date();
    this.content = content;
  }

  public void addCommentReply(ProcessCommentReply processCommentReply) {
    this.processCommentReplyList.add(processCommentReply);
  }
}
