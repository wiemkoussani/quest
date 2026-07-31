//package com.africinvest.erp.service.impl.UserManagement;
//
//import com.africinvest.erp.domain.userManagement.AIUser;
//import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
//import com.africinvest.erp.repository.userManagement.AIUserRepository;
//import com.okta.sdk.client.Client;
//import com.okta.sdk.resource.user.User;
//import com.okta.sdk.resource.user.UserBuilder;
//import java.util.UUID;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//
//@Service
//@RequiredArgsConstructor
//public class OktaUserManagementService {
//
//  private final Client oktaClient;
//  private final AIUserRepository aIUserRepository;
//
//
//  public AIUser createOktaUser(AIUserProfileViewDto userDto) {
//
//    char[] tempPassword = generateRandomUnusablePassword();
//    AIUser existingUser = aIUserRepository.getById(userDto.getId());
//    User user = UserBuilder.instance()
//        .setEmail(existingUser.getEmail())
//        .setFirstName(existingUser.getFirstName())
//        .setLastName(existingUser.getLastName())
//        .setLogin(existingUser.getEmail())
//        .setPassword(tempPassword)
//        .setActive(false)
//        .buildAndCreate(oktaClient);
//
//    user.activate(true);
//    existingUser.setOktaUserActive(true);
//    aIUserRepository.save(existingUser);
//    return existingUser;
//  }
//
//  private char[] generateRandomUnusablePassword() {
//    return (UUID.randomUUID().toString().replace("-", "") +
//        UUID.randomUUID().toString().replace("-", "") +
//        "!Aa1").toCharArray();
//  }
//}
