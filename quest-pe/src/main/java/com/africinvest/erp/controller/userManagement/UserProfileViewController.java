package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.exception.ValidationUsernameException;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.UserManagement.IUserSecurityService;
import java.security.Principal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/users/profiles")
public class UserProfileViewController {


  private final IUserManagementService userManagementService;

  private final IUserSecurityService userSecurityService;

  @PutMapping()
  @PreAuthorize(value = "hasPermission(#user,'updateProfile')")
  public ResponseEntity<AIUserProfileViewDto> updateProfile(
      @RequestBody @Valid AIUserProfileViewDto profile,
      Principal principal) {
    ResponseEntity<AIUserProfileViewDto> profileEntity = new ResponseEntity<>(
        HttpStatus.UNAUTHORIZED);
    try {
      if (profile != null && principal != null) {
        AIUserProfileViewDto profileDto = userManagementService.updateProfile(principal, profile);
        if (profileDto != null) {
          profileEntity = new ResponseEntity<>(profileDto, HttpStatus.OK);
        }
      }
    } catch (UserNotFoundException e) {
      profileEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return profileEntity;
  }

  @GetMapping()
  public ResponseEntity<AIUserProfileViewDto> getUser(Principal principal) {
    ResponseEntity<AIUserProfileViewDto> responseEntity = null;
    try {
      if (principal != null) {
        responseEntity = new ResponseEntity<>(
            userManagementService.getUser(principal),
            HttpStatus.OK);
      }
    } catch (UserNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
    return responseEntity;

  }


  @GetMapping(value = "/current-user")
  public ResponseEntity<AfricinvestEntityDto> getCurrentUsers(Principal principal)
      throws UserNotFoundException {
    if (principal != null) {
      AIUserProfileViewDto user = userManagementService.getUser(principal);
      try {
        return new ResponseEntity<>(
            userManagementService.getUserById(user.getId()),
            HttpStatus.OK);
      } catch (Exception e) {
        return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);

      }
    }
    return null;
  }

  @PutMapping(value = "/credentials")
  @PreAuthorize(value = "hasPermission(#user,'updateProfile')")
  public ResponseEntity<AIUserProfileViewDto> sendNewCredentials(
      @RequestBody AIUserProfileViewDto aiUserProfileViewDto) {
    AIUserProfileViewDto profileDto = userSecurityService.sendNewCredentials(
        aiUserProfileViewDto);
    return new ResponseEntity<>(profileDto, HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addUser')")
  public ResponseEntity<AIUserProfileViewDto> postUser(@RequestBody AIUserProfileViewDto user) {
    ResponseEntity<AIUserProfileViewDto> newUser = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (user != null) {
      try {
        AIUserProfileViewDto userDto = userManagementService.addUser(user);
        newUser = new ResponseEntity<>(userDto, HttpStatus.CREATED);
      } catch (ValidationUsernameException e) {
        newUser = new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
      }
    }
    return newUser;
  }
}
