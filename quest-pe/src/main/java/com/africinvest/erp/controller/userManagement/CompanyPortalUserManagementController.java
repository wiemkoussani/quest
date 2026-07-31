package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.CompanyPortalUserDto;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.UserManagement.ICompanyPortalManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/users/company-portal")
public class CompanyPortalUserManagementController {
  private final ICompanyPortalManagementService companyPortalManagementService;


  @GetMapping("/current")
  public ResponseEntity<AIUserProfileViewDto> getCompanyPortalUser() {
    ResponseEntity<AIUserProfileViewDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          companyPortalManagementService.getCompanyPortalUser(),
          HttpStatus.OK);
    } catch (UserNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
    return responseEntity;
  }

  @GetMapping("/{id}")
  public ResponseEntity<CompanyPortalUserDto> getCompanyUsersById(@PathVariable Long id) {

    CompanyPortalUserDto user = companyPortalManagementService.getCompanyUserById(id);
    return new ResponseEntity<>(
        user,
        HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addPortalCompany')")
  public ResponseEntity<CompanyPortalUserDto> addCompanyPortalUser(
      @RequestBody @Valid CompanyPortalUserDto company) {
    ResponseEntity<CompanyPortalUserDto> newCompanyUser = new ResponseEntity<CompanyPortalUserDto>(
        HttpStatus.BAD_REQUEST);
    if (company != null) {
      CompanyPortalUserDto dto = companyPortalManagementService.addCompanyPortalUser(company);
      newCompanyUser = new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    return newCompanyUser;
  }

  @GetMapping()
  public ResponseEntity<List<CompanyPortalUserDto>> getCompanyUsers() {

    List<CompanyPortalUserDto> usersList = companyPortalManagementService.getCompanyUsers();
    return new ResponseEntity<>(
        usersList, HttpStatus.OK);
  }

  @DeleteMapping(value = "/{userId}")
  public void deleteCPUser(@PathVariable Long userId) {

    companyPortalManagementService.deleteCPUser(userId);
  }

  @PostMapping(value = "/check/name")
  Map<String, Boolean> validatePortalUsername(@RequestBody String username) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("alreadyExists", companyPortalManagementService.validatePortalUsername(username));
    return map;
  }
}
