package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.UserSession;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserSessionRepository extends JpaRepository<UserSession, Long> {

  List<UserSession> findByUser_Login(String login);


  UserSession findTopByUser_LoginOrderByCreatedAtDesc(String login);

  List<UserSession> findAllByUserNotNull();

  @Modifying
  @Transactional
  @Query("DELETE FROM UserSession u WHERE u.token = :token")
  void deleteUserSessionByToken(@Param("token") String token);

  boolean existsByToken(String token);

  UserSession findByToken(String token);

  @org.springframework.transaction.annotation.Transactional
  @Modifying
  @Query("delete from UserSession u where u.user.id = ?1")
  void deleteByUserId(Long userId);
}
