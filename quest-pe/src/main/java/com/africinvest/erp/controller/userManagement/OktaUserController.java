//package com.africinvest.erp.controller.userManagement;
//
//
//import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
//import com.africinvest.erp.service.UserManagement.IUserManagementService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/erp/users/okta")
//public class OktaUserController {
//
//  private final IUserManagementService userManagementService;
//
//
//  @PostMapping()
//  public ResponseEntity<AIUserProfileViewDto> postUser(@RequestBody AIUserProfileViewDto user) {
//    ResponseEntity<AIUserProfileViewDto> newUser = new ResponseEntity<>(
//        HttpStatus.BAD_REQUEST);
//    if (user != null) {
//      AIUserProfileViewDto userDto = userManagementService.addOktaUser(user);
//      newUser = new ResponseEntity<>(userDto, HttpStatus.CREATED);
//    }
//    return newUser;
//  }
//}
