package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.UserSessionDto;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/erp/user_session")
@RequiredArgsConstructor
public class UserSessionController {

  private final IUserSessionService userSessionService;

  @GetMapping(value = "/username/{username}")
  public ResponseEntity<List<UserSessionDto>> getUserSessionsByUsername(@PathVariable String username) {
    return new ResponseEntity<>(userSessionService.getUserSessions(username), HttpStatus.OK);
  }

  @GetMapping(value = "/all")
  public ResponseEntity<List<UserSessionDto>> getAllUserSessions() {
    return new ResponseEntity<>(userSessionService.getAllUserSessions(), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> deleteSession(@PathVariable Long id) {
    userSessionService.deleteSessionById(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
