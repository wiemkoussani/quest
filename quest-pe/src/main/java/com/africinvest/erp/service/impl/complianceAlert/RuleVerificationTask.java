package com.africinvest.erp.service.impl.complianceAlert;

import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class RuleVerificationTask<T> implements Runnable {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private ComplianceAlert complianceAlert;
  private IComplianceRuleService ruleService;
  private List<T> oldResults;
  private IComplianceAlertNotificationService notificationService;
  private ComplianceRule rule;


  public RuleVerificationTask(ComplianceAlert complianceAlert, IComplianceRuleService ruleService,
      IComplianceAlertNotificationService notificationService) {
    this.complianceAlert = complianceAlert;
    this.ruleService = ruleService;
    this.notificationService = notificationService;
    this.rule = complianceAlert.getRule();
    this.oldResults = new ArrayList<>();


  }

  @Override
  public void run() {
    try {
      runTask();
    } catch (Exception e) {
      logger.error("An error occurred", e);
    }
  }

  public void runTask() {
//    System.out.println("adding entities");
    List<T> newResults = ruleService.applyRuleByComplianceAlertId(complianceAlert.getId());
    List<T> toBeAdded = null;
    List<T> toBeRemoved = null;
//    System.out.println("old: " + oldResults.size());
//    System.out.println("new: " + newResults.size());
    toBeAdded = difference(newResults, oldResults);
    toBeRemoved = difference(oldResults, newResults);
//    System.out.println("ADD: " + toBeAdded.size());
//    System.out.println("REMOVE: " + toBeRemoved.size());
    notificationService.notify(complianceAlert.getId(), toBeAdded, toBeRemoved);
    this.oldResults = newResults;
//    System.out.println("OKKK");
  }

  private List<T> difference(List<T> list1, List<T> list2) {

    List<T> result = new ArrayList<>();
    for (T e1 : list1) {
      boolean add = true;
      for (T e2 : list2) {
        if (equals(e1, e2)) {
          add = false;
          break;
        }
      }
      if (add) {
        result.add(e1);
      }
    }
    return result;
  }

  private boolean equals(T e1, T e2) {
    try {
      Method getId = rule.getScope().getEntityClass().getMethod("getId");
      Long id1 = (Long) getId.invoke(e1);
      Long id2 = (Long) getId.invoke(e2);
      return id1.equals(id2);
    } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }


  public void cleanUp() {
  }
}
