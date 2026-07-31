package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.investor.InvestorPortailLockedDto;
import com.africinvest.erp.dto.userManagement.AIUserPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.InvestorPortalUserDto;
import com.africinvest.erp.exception.ActiveInvestorNotFoundException;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.UserManagement.IInvestorPortalManagementService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/users/inv-portal")
public class InvestorPortalUserManagementController {

  private final AIUserService userService;
  private final IInvestorPortalManagementService investorPortalManagementService;


  @GetMapping()
  public ResponseEntity<AIUserProfileViewDto> getPortalUser() {
    ResponseEntity<AIUserProfileViewDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          investorPortalManagementService.getPortalUser(),
          HttpStatus.OK);
    } catch (UserNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
    return responseEntity;

  }

  @GetMapping(value = "/investors/related")
  public ResponseEntity<List<InvestorNameDto>> getCurrentPortalUserInvestors() {
    return new ResponseEntity<>(
        investorPortalManagementService.getCurrentPortalUserInvestors(),
        HttpStatus.OK);

  }

  @GetMapping(value = "/investors/active")
  public ResponseEntity<InvestorNameDto> getActivePortalUserInvestor() {
    return new ResponseEntity<>(
        investorPortalManagementService.getActivePortalUserInvestor(),
        HttpStatus.OK);

  }

  @GetMapping(value = "/investors/check/unique-investor")
  public ResponseEntity<Map<String, Boolean>> checkUniqueInvestor() {
    return new ResponseEntity<>(
        investorPortalManagementService.checkUniqueInvestor(),
        HttpStatus.OK);

  }

  @PostMapping(value = "/investors/active")
  public ResponseEntity<Void> updateActiveInvestor(@RequestBody InvestorNameDto investor) {
    try {
      investorPortalManagementService.updateActiveInvestor(investor);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (ActiveInvestorNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PutMapping()
  public ResponseEntity<AIUserProfileViewDto> UpdatePortalUserProfile(
      @RequestBody AIUserProfileViewDto profile) {
    ResponseEntity<AIUserProfileViewDto> profileEntity = new ResponseEntity<>(
        HttpStatus.UNAUTHORIZED);
    try {
      if (profile != null) {
        AIUserProfileViewDto profileDto = investorPortalManagementService.updatePortalUserProfile(
            profile);
        if (profileDto != null) {
          profileEntity = new ResponseEntity<>(profileDto, HttpStatus.OK);
        }
      }
    } catch (UserNotFoundException e) {
      profileEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return profileEntity;
  }

  @PostMapping(value = "/check/name")
  Map<String, Boolean> validatePortalUsername(@RequestBody String username) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("alreadyExists", userService.validatePortalUsername(username));
    return map;
  }

  @PostMapping(value = "/check/mail")
  Map<String, Boolean> validatePortalMail(@RequestBody String email) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("alreadyExists", userService.validatePortalMail(email));
    return map;
  }

  @PutMapping(value = "/reset-password")
  public ResponseEntity<Void> resetPortalUserPassword(@RequestBody AIUserPasswordDto passwordDto) {
    ResponseEntity<Void> responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    try {
      if (passwordDto != null) {
        investorPortalManagementService.resetPortalUserPassword(passwordDto);
        responseEntity = new ResponseEntity<>(HttpStatus.OK);
      }
    } catch (UserNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (PasswordNotMatchedException ex) {
      responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    return responseEntity;
  }

  @GetMapping(value = "/investors/page")
  public ResponseEntity<ResultListWrapper<InvestorPortalUserDto>> getIPUsersPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        investorPortalManagementService.getIPUserPage(pageRequest, specificationConfig), HttpStatus.OK);
  }

  @GetMapping(value = "/investors")
  public ResponseEntity<List<InvestorPortalUserDto>> getInvestorUsers() {

    List<InvestorPortalUserDto> usersList = investorPortalManagementService.getInvestorUsers();
    return new ResponseEntity<>(
        usersList, HttpStatus.OK);
  }

  @PostMapping(value = "/investors")
  @PreAuthorize(value = "hasPermission(#user,'addPortalInvestor')")
  public ResponseEntity<InvestorPortalUserDto> addInvestorPortalUser(
      @RequestBody @Valid InvestorPortalUserDto investor) {
    ResponseEntity<InvestorPortalUserDto> newInvestorUser = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (investor != null) {
      InvestorPortalUserDto dto = investorPortalManagementService.addInvestorPortalUser(investor);
      newInvestorUser = new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    return newInvestorUser;
  }

  @GetMapping(value = "/investors/{id}")
  public ResponseEntity<InvestorPortalUserDto> getInvestorUserById(@PathVariable Long id) {

    InvestorPortalUserDto user = investorPortalManagementService.getInvestorUserById(id);
    return new ResponseEntity<>(
        user,
        HttpStatus.OK);
  }

  @PutMapping(value = "/credentials")
  @PreAuthorize(value = "hasPermission(#user,'updateProfile')")
  public void sendNewCredentialsToInvestorPortal(
      @RequestBody InvestorPortalUserDto investorPortalUserDto) {
    investorPortalManagementService.sendNewCredentials(investorPortalUserDto);
  }

  @DeleteMapping(value = "/{userId}")
  public void deleteIPUser(@PathVariable Long userId) {
    investorPortalManagementService.deleteIPUser(userId);
  }


  @PutMapping(value = "/lock")
  @PreAuthorize(value = "hasPermission(#user,'updateProfile')")
  public ResponseEntity<Void> lockIPUser(
      @RequestBody InvestorPortailLockedDto investorUserToLock) throws UserNotFoundException {
    investorPortalManagementService.lockIPUser(investorUserToLock);
    ResponseEntity<Void> profileEntity;
    try {
      investorPortalManagementService.lockIPUser(investorUserToLock);
      profileEntity = new ResponseEntity<>(HttpStatus.OK);
    } catch (UserNotFoundException e) {
      profileEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
    return profileEntity;
  }
}
