package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import com.africinvest.erp.dto.workflow.RoleTitleByUsedWorkflowDto;
import com.africinvest.erp.service.UserManagement.IUserCompanyProfileService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/user-profiles")
public class UserProfilesController {

  private final IUserCompanyProfileService userCompanyProfileService;


  @GetMapping()
  public ResponseEntity<ResultListWrapper<UserProfileDto>> getUserProfile() {

    ResultListWrapper<UserProfileDto> results;
    results = userCompanyProfileService.getUserProfileList();
    return new ResponseEntity<>(results, HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<UserProfileDto> saveUserProfile(@RequestBody UserProfileDto userProfile) {
    UserProfileDto userProf = userCompanyProfileService.saveUserProfile(userProfile);
    return new ResponseEntity<>(userProf, HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public void deleteUserProfile(@PathVariable Long id) {
    userCompanyProfileService.deleteUserProfile(id);
  }

  @GetMapping(value = "/roles")
  public ResponseEntity<List<RoleTitleByUsedWorkflowDto>> getAllRoles() {
    return new ResponseEntity<>(
        userCompanyProfileService.getAllJobsTitleValidator(), HttpStatus.OK);
  }

}
