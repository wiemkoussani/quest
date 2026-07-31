package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.chat.Message;
import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.enumerations.NotificationTaskTypeEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;


@Entity
@Getter
@Setter
public class MessageNotification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser receiver;

  @ManyToOne(fetch = FetchType.LAZY)
  private InvestorPortalUser investorReceiver;

  @ManyToOne(fetch = FetchType.LAZY)
  private Investor concernedInvestor;

  @ManyToOne(fetch = FetchType.LAZY)
  private ChatEntity message;

  @ManyToOne(fetch = FetchType.LAZY)
  private Message chatMessage;

  @ManyToOne(fetch = FetchType.LAZY)
  private Message chatMention;

  @ManyToOne(fetch = FetchType.LAZY)
  private Comment comment;
  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser userMention;
  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne(fetch = FetchType.LAZY)
  private ManualTask manualTask;
  @OneToOne(fetch = FetchType.LAZY)
  private MissionTask missionTask;
  @OneToOne(fetch = FetchType.LAZY)
  private ExpenseTask expenseTask;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private NotificationTaskTypeEnum notificationType;

  @Column
  private Long taskId;

  public MessageNotification() {
  }

  public MessageNotification(InvestorPortalUser investorReceiver, NotificationTaskTypeEnum notificationType,
      Message message, Investor concernedInvestor) {
    this.investorReceiver = investorReceiver;
    this.notificationType = notificationType;
    this.chatMessage = message;
    this.concernedInvestor = concernedInvestor;
  }

  public MessageNotification(AIUser receiver, NotificationTaskTypeEnum notificationType,
      Long taskId) {
    this.receiver = receiver;
    this.notificationType = notificationType;
    this.taskId = taskId;
  }

  public MessageNotification(AIUser receiver, NotificationTaskTypeEnum notificationType,
      Message message) {
    this.receiver = receiver;
    this.notificationType = notificationType;
    this.chatMessage = message;
  }

  public MessageNotification(AIUser receiver, NotificationTaskTypeEnum notificationType,
      Comment comment) {
    this.receiver = receiver;
    this.notificationType = notificationType;
    this.comment = comment;
  }

  public MessageNotification(AIUser receiver, ChatEntity message) {
    this.receiver = receiver;
    this.message = message;
  }

  public MessageNotification(AIUser receiver, ManualTask manualTask) {
    this.receiver = receiver;
    this.manualTask = manualTask;
  }

  public MessageNotification(AIUser receiver, MissionTask missionTask) {
    this.receiver = receiver;
    this.missionTask = missionTask;
  }

  public MessageNotification(AIUser receiver, ExpenseTask expenseTask) {
    this.receiver = receiver;
    this.expenseTask = expenseTask;
  }
}
