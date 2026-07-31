package com.africinvest.erp.service.impl.complianceAlert;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.ScheduledFuture;

@Getter
@Setter
@AllArgsConstructor
public class AlertTasks {

    ScheduledFuture checkingFuture;
    ScheduledFuture reminderFuture;
    RuleVerificationTask ruleVerificationTask;
    ReminderTask reminderTask;

}
