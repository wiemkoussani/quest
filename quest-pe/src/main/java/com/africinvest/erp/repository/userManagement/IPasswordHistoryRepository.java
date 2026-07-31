package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.PasswordHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IPasswordHistoryRepository extends JpaRepository<PasswordHistory, Long> {

    PasswordHistory findByActiveTrueAndUser_Login(String login);

    @NativeQuery("SELECT ph.password FROM password_history ph JOIN ai_users u ON ph.user_id = u.id WHERE u.login = :login ORDER BY ph.dateOfModification DESC LIMIT :lastPasswordsNotReusedCount")
    List<String> getLastNPasswordsUserShouldNotUse(@Param("login") String login,
                                                   @Param("lastPasswordsNotReusedCount") int lastPasswordsNotReusedCount);

    @Modifying
    @Query("DELETE FROM PasswordHistory p WHERE p.user = :user")
    void deleteByUser(@Param("user") AIUser user);

    @Modifying
    @Query(value = "DELETE FROM ai_users_PasswordHistory WHERE ai_users_id = :userId", nativeQuery = true)
    void deleteJoinTableByUserId(@Param("userId") Long userId);
}
