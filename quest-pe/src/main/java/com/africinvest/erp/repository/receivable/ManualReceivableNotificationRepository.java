package com.africinvest.erp.repository.receivable;

import com.africinvest.erp.domain.receivable.ManualReceivableNotification;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.enumerations.AlertStateEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ManualReceivableNotificationRepository extends
    JpaRepository<ManualReceivableNotification, Long> {

  @Modifying
  @Query("update ManualReceivableNotification notif set notif.validator = null , notif.receivable = null where notif.receivable.id = ?1")
  void disjointByReceivableId(Long receivableId);

  @Query(value = "select notif from ManualReceivableNotification as notif join fetch notif.receivable where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId order by notif.creationDate desc , notif.status desc",
      countQuery = "select count(notif) from ManualReceivableNotification as notif where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId order by notif.status desc")
  Page<ManualReceivableNotification> findManualReceivableNotificationByValidatorId(Pageable page,
      @Param("userId") Long userId);

  @Query(value =
      "select notif from ManualReceivableNotification as notif join fetch notif.receivable where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId "
          +
          "and notif.state = :state order by notif.creationDate desc , notif.status desc",
      countQuery =
          "select count(notif) from ManualReceivableNotification as notif where notif.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED  and notif.validator.id = :userId "
              +
              "and notif.state = :state order by notif.status desc")
  Page<ManualReceivableNotification> findManualReceivableNotificationByValidatorIdAndState(
      Pageable page, @Param("userId") Long userId, @Param("state") AlertStateEnum state);

  @Query(value = "select notif from ManualReceivableNotification as notif join fetch notif.receivable where notif.id = ?1")
  ManualReceivableNotification findByNotifId(Long notifId);

  @Query("SELECT m FROM ManualReceivableNotification m " +
      "WHERE m.receivable = :receivable " +
      "AND m.creationDate >= :startOfDay " +
      "AND m.creationDate < :endOfDay")
  List<ManualReceivableNotification> findByReceivableAndCreationDateSameDay(
      @Param("receivable") Receivable receivable,
      @Param("startOfDay") Date startOfDay,
      @Param("endOfDay") Date endOfDay
  );
}
