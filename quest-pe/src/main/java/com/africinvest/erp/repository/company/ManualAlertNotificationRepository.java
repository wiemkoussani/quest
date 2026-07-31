package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.ManualAlertNotification;
import com.africinvest.erp.enumerations.AlertStateEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface ManualAlertNotificationRepository extends
        JpaRepository<ManualAlertNotification, Long> {

  @Query(value = "select notif from ManualAlertNotification as notif join fetch notif.alert where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId order by notif.creationDate desc , notif.status desc",
      countQuery = "select count(notif) from ManualAlertNotification as notif where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId order by notif.status desc")
  Page<ManualAlertNotification> findManualAlertNotificationByValidatorId(Pageable page,
      @Param("userId") Long userId);

    @Modifying
    @Query("update ManualAlertNotification notif set notif.validator = null , notif.alert = null where notif.alert.id = ?1")
    void disjointByAlertId(Long alertId);

    @Query(value =
            "select notif from ManualAlertNotification as notif join fetch notif.alert where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId "
                    +
                    "and notif.state = :state order by notif.status desc",
            countQuery =
                    "select count(notif) from ManualAlertNotification as notif where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId "
                            +
                            "and notif.state = :state order by notif.status desc")
    Page<ManualAlertNotification> findManualAlertNotificationByValidatorIdAndState(Pageable page,
                                                                                   @Param("userId") Long userId, @Param("state") AlertStateEnum state);

    @Query(value = "select notif from ManualAlertNotification as notif join fetch notif.alert where notif.id = ?1")
    ManualAlertNotification findByNotifId(Long notifId);

    @Query("SELECT m FROM ManualAlertNotification m " +
            "WHERE m.alert = :alert " +
            "AND m.creationDate >= :startOfDay " +
            "AND m.creationDate < :endOfDay")
    List<ManualAlertNotification> findByAlertAndCreationDateSameDay(
            @Param("alert") Alert alert,
            @Param("startOfDay") Date startOfDay,
            @Param("endOfDay") Date endOfDay
    );

    @Modifying
    @Query("update ManualAlertNotification n set n.validator = null where n.validator.id = ?1")
    void updateOnUserDelete(Long userId);
}
