package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.enumerations.AlertStateEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlertNotificationRepository extends CrudRepository<AlertNotification, Long> {


    @Query("""
SELECT n
FROM AlertNotification n
WHERE
    (
        TREAT(n AS ManualAlertNotification).validator.id = :userId
    )
    OR
    (
        TREAT(n AS ManualReceivableNotification).validator.id = :userId
    )
    OR
    (
        :userId MEMBER OF
        TREAT(n AS AfricinvestEntityRuleAlertNotification).receiverIds
    )
    OR
    (
        :userId MEMBER OF
        TREAT(n AS DealRuleAlertNotification).receiverIds
    )
    OR
    (
        :userId MEMBER OF
        TREAT(n AS SubFundRuleAlertNotification).receiverIds
    )
ORDER BY n.creationDate DESC
""")
    Page<AlertNotification> findAllNotificationsForUser(
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query("""
SELECT n
FROM AlertNotification n
WHERE
    (
        TREAT(n AS ManualAlertNotification).validator.id = :userId
        OR
        TREAT(n AS ManualReceivableNotification).validator.id = :userId
        OR
        :userId MEMBER OF
            TREAT(n AS AfricinvestEntityRuleAlertNotification).receiverIds
        OR
        :userId MEMBER OF
            TREAT(n AS DealRuleAlertNotification).receiverIds
        OR
        :userId MEMBER OF
            TREAT(n AS SubFundRuleAlertNotification).receiverIds
    )
    AND n.state = :state
ORDER BY n.creationDate DESC
""")
    Page<AlertNotification> findAllNotificationsForUserByState(
            @Param("userId") Long userId,
            @Param("state") AlertStateEnum state,
            Pageable pageable
    );
}
