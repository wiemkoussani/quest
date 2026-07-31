package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.service.UserManagement.IUserCompanyProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/company-profiles")
public class CompanyProfilesController {

  private final IUserCompanyProfileService userCompanyProfileService;

  @GetMapping(value = "/verify/exist/{companyProfileId}")
  public ResponseEntity<Boolean> verifyCompanyProfileExist(@PathVariable Long companyProfileId) {
    return new ResponseEntity<>(
        userCompanyProfileService.verifyCompanyProfileExist(companyProfileId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/verify/not-related-to-entities/{companyProfileId}")
  public ResponseEntity<Boolean> verifyCompanyProfileNotRelatedToEntities(
      @PathVariable Long companyProfileId) {
    return new ResponseEntity<>(
        userCompanyProfileService.verifyCompanyProfileNotRelatedToEntities(companyProfileId),
        HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<CompanyProfileDto>> getCompanyProfile() {
    ResultListWrapper<CompanyProfileDto> results = userCompanyProfileService.getCompanyProfileList();
    return new ResponseEntity<>(results, HttpStatus.OK);
  }


  @PostMapping()
  public ResponseEntity<CompanyProfileDto> saveCompanyProfile(@RequestBody CompanyProfileDto dto) {
    CompanyProfileDto companyProfile = userCompanyProfileService.saveCompanyProfile(dto);
    return new ResponseEntity<>(companyProfile, HttpStatus.OK);
  }


  @DeleteMapping(value = "/{id}")
  public void deleteCompanyProfile(@PathVariable Long id) {
    userCompanyProfileService.deleteCompanyProfile(id);
  }
}
