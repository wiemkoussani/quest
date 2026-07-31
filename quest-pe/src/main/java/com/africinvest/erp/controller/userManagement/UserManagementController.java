package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.userManagement.*;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UnchangedPasswordException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.UserManagement.IUserSecurityService;
import com.africinvest.erp.service.impl.ComplianceRule.ComplianceRuleService;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/users")
public class UserManagementController {


  private final IUserManagementService userManagementService;
  private final IUserSecurityService userSecurityService;
  private final AIUserService userService;
  private final ComplianceRuleService ruleService;


  @GetMapping("/list")
  public ResponseEntity<ResultListWrapper<AIUserListViewDto>> getUserList(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    ResultListWrapper<AIUserListViewDto> usersList = userManagementService.getUserList(page,
        itemPerPage);
    return new ResponseEntity<>(usersList, HttpStatus.OK);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<AIUserListViewDto>> getUsersPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights,
      @RequestParam(name = "ruleId", required = false, defaultValue = "-1") long ruleId) {

    if (ruleId != -1) {
      PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
      ResultListWrapper<AIUserListViewDto> objects = ruleService.applyRulePageByIdWithConvertion(
          ruleId, pageRequest, applyAccessRights);
      return new ResponseEntity<>(objects, HttpStatus.OK);

    } else {
      PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
      return new ResponseEntity<>(
          userManagementService.getUserPage(pageRequest, specificationConfig), HttpStatus.OK);
    }
  }

  @PutMapping(value = "/disable")
  public ResponseEntity<Void> putDisableUser(
      @RequestBody @Valid List<AIUserListViewDto> users) {
    ResponseEntity<Void> usersListEntity;
    try {
      userManagementService.disableUser(users);
      usersListEntity = new ResponseEntity<>(HttpStatus.OK);
    } catch (UserNotFoundException e) {
      usersListEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
    return usersListEntity;
  }


  @PutMapping(value = "/lock")
  public ResponseEntity<Void> lockUser(@RequestBody @Valid List<AIUserListViewDto> users) {
    ResponseEntity<Void> profileEntity;
    try {
      userSecurityService.lockUser(users);
      profileEntity = new ResponseEntity<>(HttpStatus.OK);
    } catch (UserNotFoundException e) {
      profileEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
    return profileEntity;
  }


  @PutMapping(value = "/reset-password")
  public ResponseEntity<List<String>> putResetPassword(@RequestBody @Valid AIUserPasswordDto passwordDto,
      Principal principal) {
    ResponseEntity<List<String>> responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    try {
      if (principal != null && passwordDto != null) {
        responseEntity = new ResponseEntity<>(userSecurityService.resetPassword(principal, passwordDto), HttpStatus.OK);
      }
    } catch (UserNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (PasswordNotMatchedException ex) {
      responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } catch (UnchangedPasswordException ex) {
      responseEntity = new ResponseEntity<>(HttpStatus.CONFLICT);
    }

    return responseEntity;
  }


  @PostMapping(value = "/validate-name")
  Map<String, Boolean> validateUsername(@RequestBody String username) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("alreadyExists", userService.validateUsername(username));
    return map;
  }


  @GetMapping()
  public ResponseEntity<List<AIUserListViewDto>> getUsers() {
    List<AIUserListViewDto> usersList = userManagementService.getUsers();
    return new ResponseEntity<>(
        usersList,
        HttpStatus.OK);
  }


  @GetMapping(value = "/check/existence/{userId}")
  public ResponseEntity<Map<String, Boolean>> verifyUserExistence(@PathVariable Long userId) {
    return new ResponseEntity<>(
        userManagementService.verifyUserExistence(userId),
        HttpStatus.OK);
  }


  @DeleteMapping(value = "/{userId}")
  @PreAuthorize(value = "hasPermission(#user,'removeUser')")
  public void deleteUser(@PathVariable Long userId) {
    userManagementService.deleteUser(userId);
  }

  @GetMapping(value = "/{userId}")
  public ResponseEntity<AIUserListViewDto> getUser(@PathVariable Long userId)
      throws UserNotFoundException {
    return new ResponseEntity<>(userManagementService.getUser(userId),
        HttpStatus.OK);

  }


  @GetMapping(value = "/configuration")
  public ResponseEntity<AIUserConfigurationDto> getUserConfiguration(Principal principal) {
    ResponseEntity<AIUserConfigurationDto> responseEntity = null;
    try {
      if (principal != null) {
        responseEntity = new ResponseEntity<>(
            userManagementService.getUserConfiguration(principal), HttpStatus.OK);
      }
    } catch (UserNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
    return responseEntity;
  }

  @PostMapping(value = "/validate-mail")
  Map<String, Boolean> validateUniqueUserMail(@RequestBody String email) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("alreadyExists", userService.validateUniqueUserMail(email));
    return map;
  }

  @GetMapping(value = "/{userId}/log-info")
  public ResponseEntity<ResultListWrapper<AIUserLogInfoDto>> getUserLogInfo(
      @PathVariable Long userId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    ResultListWrapper<AIUserLogInfoDto> usersList = userManagementService.getUserLogInfo(userId,
        page, itemPerPage);
    return new ResponseEntity<>(
        usersList, HttpStatus.OK);
  }


  @PostMapping(value = "/search")
  public ResponseEntity<List<AIUserDto>> getUsers(
      @RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "currentUserId") Long currentUserId,
      @RequestBody List<AIUserDto> users) {
    try {
      return new ResponseEntity<>(userService.getUsers(word, users, currentUserId, false),
          HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }


  @GetMapping(value = "/current")
  public ResponseEntity<AIUserDto> getCurrentUser(Principal principal)
      throws UserNotFoundException {

    return new ResponseEntity<>(
        userManagementService.getCurrentUser(principal), HttpStatus.OK);
  }


  @GetMapping("/active")
  public ResponseEntity<List<AIUserDto>> getAllActiveUsers() {
    return new ResponseEntity<>(userManagementService.getAllActiveUsers(), HttpStatus.OK);
  }

  @PostMapping("/validate/password")
  public ResponseEntity<Boolean> validatePassword(HttpServletRequest request, HttpServletResponse response, @RequestBody String password,
      Principal principal) {
    return new ResponseEntity<>(userSecurityService.validatePassword(request, response, password, principal), HttpStatus.OK);
  }

  @PostMapping("/lock-screen")
  public ResponseEntity<Void> lockScreen(HttpServletRequest request, HttpServletResponse response) {
    userSecurityService.lockScreen(request, response);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/ownership/delegate")
  public ResponseEntity<OwnerDelegationDto> delegateAIUserOwnership(@RequestBody OwnerDelegationDto ownerDelegation) {
    ownerDelegation = userService.delegateAIUserOwnership(ownerDelegation);
    return ownerDelegation != null ? new ResponseEntity<>(ownerDelegation, HttpStatus.OK)
        : new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
  }

  @PostMapping(value = "/ownership/check")
  public ResponseEntity<Boolean> checkOwnership(@RequestBody OwnerDelegationDto ownerDelegation) {
    boolean result = userService.checkOwnershipDeletable(ownerDelegation);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @PostMapping(value = "/ownership/delete")
  public ResponseEntity<Void> deleteOwnership(@RequestBody OwnerDelegationDto ownerDelegation) {
    boolean result = userService.deleteOwnership(ownerDelegation);
    return result ? new ResponseEntity<>(HttpStatus.OK) : new ResponseEntity<>(HttpStatus.BAD_REQUEST);
  }

  @GetMapping("/active/sub-sidiary")
  public ResponseEntity<Boolean> isMultipleSubSidiary() {
    return new ResponseEntity<>(userManagementService.isMultipleSubSidiary(), HttpStatus.OK);
  }
}
