package com.africinvest.erp.service.impl.complianceAlert;

import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class ReminderTask<T> implements Runnable {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private ComplianceAlert complianceAlert;
    private IComplianceRuleService ruleService;
    private IComplianceAlertNotificationService notificationService;



    public ReminderTask(ComplianceAlert complianceAlert, IComplianceRuleService ruleService,
                        IComplianceAlertNotificationService notificationService) {
        this.complianceAlert = complianceAlert;
        this.ruleService = ruleService;
        this.notificationService = notificationService;



    }

    @Override
    public void run() {
        try {
            runTask();
        } catch (Exception e) {
            logger.error("An error occurred", e);
        }
    }

    private void runTask() {
        List<T> newResults = ruleService.applyRuleByComplianceAlertId(complianceAlert.getId());

        notificationService.notify(complianceAlert.getId(), newResults, new ArrayList<>());

    }

}
