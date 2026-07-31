package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.monitoring.MonitoringAlertNotification;
import com.africinvest.erp.domain.monitoring.MonitoringRunState;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.enumerations.AlertStatusEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.monitoring.MonitoringAlertNotificationRepository;
import com.africinvest.erp.repository.monitoring.MonitoringRunStateRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.notification.INotificationService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringNotificationService {

    private final MonitoringAlertNotificationRepository alertNotifRepo;
    private final MonitoringRunStateRepository          runStateRepo;
    private final INotificationService                  notificationService;
    private final ObjectMapper                          objectMapper;
    private final AIUserRepository                      aiUserRepository;
    private final IAccessRightsDefaultService           accessRightsDefaultService;
    private final DealRepository                         dealRepository;

    @Transactional
    public void route(Deal deal, MonitoringAnalysisReport report) {
        if (report == null || report.alerts() == null || report.alerts().isEmpty()) {
            // Nothing alert-worthy this run — clear stored fingerprints so a risk
            // that disappears and later resurfaces notifies again.
            updateFingerprints(deal, Set.of());
            return;
        }

        Long   dealId      = deal.getId();
        String companyName = deal.getDealName();
        String riskLevel   = report.analysis() != null ? report.analysis().getRiskLevel() : null;
        boolean reportIsHighRisk = "High".equalsIgnoreCase(riskLevel) || "Critical".equalsIgnoreCase(riskLevel);

        Set<String> lastFingerprints    = loadLastFingerprints(dealId);
        Set<String> currentFingerprints = new HashSet<>();

        // The Deal handed in was loaded during the nightly sweep, whose Hibernate session
        // is already closed by the time routing runs on the message-broker thread. Re-fetch
        // it inside this @Transactional method so the access-rights check can walk lazy
        // associations (Deal.dealOwners) instead of throwing LazyInitializationException.
        Deal managedDeal = dealRepository.findById(dealId).orElse(deal);

        // Only notify users who actually have this deal in their accessible portfolio —
        // gated the same way the deal's own Profile tab is (PIPELINE_PROFILE), reusing the
        // access-rights engine instead of inventing a separate monitoring permission.
        List<AIUser> notifiableUsers = aiUserRepository.findAllActive().stream()
                .filter(u -> u.getId() != null && hasAccessToDeal(managedDeal, u.getId()))
                .toList();
        if (notifiableUsers.isEmpty()) {
            log.info("[MonitoringNotif] no users with portfolio access to notify for deal={}", companyName);
        }

        for (Alert alert : report.alerts()) {
            // ── Push gate: high severity OR high risk_level report ──────────
            boolean shouldNotify = "high".equalsIgnoreCase(alert.severity()) || reportIsHighRisk;

            // The fingerprint ignores severity, so the notify tier is part of the
            // stored key — an alert escalating from watch/medium to high must not
            // be suppressed as "already seen".
            String fp = (shouldNotify ? "H:" : "L:") + MonitoringAnalysisService.alertFingerprint(alert);
            currentFingerprints.add(fp);
            if (lastFingerprints.contains(fp)) {
                log.info("[MonitoringNotif] alert deduped (unchanged since last run) — title=\"{}\"", alert.title());
                continue;
            }

            // ── Persist new alerts only (high, medium, watch) ───────────────
            MonitoringAlertNotification notif = buildNotification(alert, deal, companyName, notifiableUsers);
            alertNotifRepo.save(notif);

            if (!shouldNotify) {
                log.info("[MonitoringNotif] alert persisted (no push) — severity={} title=\"{}\"",
                        alert.severity(), alert.title());
                continue;
            }

            String typeLabel = "opportunity".equalsIgnoreCase(alert.type()) ? "OPPORTUNITY" : "RISK";
            String subject = "[HIGH " + typeLabel + "] " + companyName + " — " + safeStr(alert.title());

            for (AIUser user : notifiableUsers) {
                if (user.getId() == null) continue;
                try {
                    // Deliver through the bell-icon Notification center (Notification entity +
                    // /erp/notifications), not the flag-icon Alerts menu: per-user row persisted
                    // then pushed live over SSE with the "MonitoringAlert" event the frontend
                    // registers in push-notification.service.ts.
                    Notification bellNotification = new Notification();
                    bellNotification.setUser(user);
                    bellNotification.setDate(new Date());
                    bellNotification.setStatus(NotificationStatusEnum.WARNING);
                    bellNotification.setTitle(subject);
                    // Rendered with [innerHtml] in the bell list, so light HTML is fine.
                    bellNotification.setDescription(safeStr(alert.body())
                            + (alert.recommendation() != null
                                    ? "<br/><b>Recommendation:</b> " + alert.recommendation() : ""));
                    notificationService.persistThenPush(bellNotification, "MonitoringAlert");
                    log.info("[MonitoringNotif] bell notification sent — user={} alert=\"{}\"", user.getId(), alert.title());
                } catch (Exception e) {
                    log.warn("[MonitoringNotif] bell notification failed — user={} error={}", user.getId(), e.getMessage());
                }
            }
        }

        // Replace (not union): only alerts still present this run stay suppressed,
        // so the stored set is bounded by the report size and a resurfaced risk
        // notifies again instead of being silenced forever.
        updateFingerprints(deal, currentFingerprints);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private boolean hasAccessToDeal(Deal deal, Long userId) {
        Long privilege = accessRightsDefaultService.getModuleRelatedDealPrivilegeLevel(
                deal, userId, AccessRightsStaticSectionEnum.PIPELINE_PROFILE);
        return privilege != null && privilege > PrivilegeLevelsConstants.NO_ACCESS;
    }

    private MonitoringAlertNotification buildNotification(Alert alert, Deal deal,
                                                           String companyName, List<AIUser> receivers) {
        MonitoringAlertNotification notif = new MonitoringAlertNotification();
        notif.setSubject(safeStr(alert.title()));
        notif.setDescription(safeStr(alert.body()) +
                (alert.recommendation() != null ? "\n\nRecommendation: " + alert.recommendation() : ""));
        notif.setCreationDate(new Date());
        notif.setGenericType(GenericAlertTypeEnum.ALL);
        notif.setStatus(AlertStatusEnum.UNSEEN);
        notif.setState(AlertStateEnum.UNREAD);
        notif.setDealId(deal.getId());
        notif.setCompanyName(companyName);
        notif.setMonitoringType(alert.type());
        notif.setAlertSeverity(alert.severity());
        notif.setAlertCategory(alert.category());
        notif.setRecommendation(alert.recommendation());
        notif.setReceiverIds(receivers.stream()
                .filter(u -> u.getId() != null)
                .map(AIUser::getId)
                .collect(Collectors.toSet()));
        return notif;
    }

    private Set<String> loadLastFingerprints(Long dealId) {
        return runStateRepo.findByDealId(dealId)
                .map(state -> {
                    try {
                        if (state.getLastNotifiedFingerprints() == null) return new HashSet<String>();
                        return (Set<String>) objectMapper.readValue(
                                state.getLastNotifiedFingerprints(), new TypeReference<Set<String>>() {});
                    } catch (Exception e) { return new HashSet<String>(); }
                })
                .orElse(new HashSet<>());
    }

    private void updateFingerprints(Deal deal, Set<String> fingerprints) {
        // Create the row if absent — on a deal's first material run the proactive
        // agent only persists its run-state after this routing step completes.
        MonitoringRunState state = runStateRepo.findByDealId(deal.getId()).orElseGet(() -> {
            MonitoringRunState s = new MonitoringRunState();
            s.setDealId(deal.getId());
            s.setCompanyName(deal.getDealName());
            return s;
        });
        try {
            state.setLastNotifiedFingerprints(objectMapper.writeValueAsString(fingerprints));
            runStateRepo.save(state);
        } catch (Exception e) {
            log.warn("[MonitoringNotif] Could not update fingerprints for dealId={} — {}", deal.getId(), e.getMessage());
        }
    }

    private static String safeStr(String v) { return v != null ? v : ""; }
}
