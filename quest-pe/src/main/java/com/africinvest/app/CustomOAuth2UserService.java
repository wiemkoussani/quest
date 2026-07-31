//package com.africinvest.app;
//
//import com.africinvest.erp.domain.userManagement.AIUser;
//import com.africinvest.erp.repository.userManagement.AIUserRepository;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Optional;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
//import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
//import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
//import org.springframework.security.oauth2.core.OAuth2Error;
//import org.springframework.security.oauth2.core.user.OAuth2User;
//import org.springframework.stereotype.Service;
//import lombok.AllArgsConstructor;
//
//@Service

//@AllArgsConstructor
//public class CustomOAuth2UserService extends DefaultOAuth2UserService {
//
//  private AIUserRepository userRepository;
//
//  @Override
//  public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
//    OAuth2User oauth2User = super.loadUser(userRequest);
//
//    try {
//      System.out.println("OAuth2UserRequest for: " + userRequest.getClientRegistration().getRegistrationId());
//      System.out.println("OAuth2User attributes: " + oauth2User.getAttributes());
//
//      String registrationId = userRequest.getClientRegistration().getRegistrationId();
//
//      if ("microsoft".equals(registrationId)) {
//        return processMicrosoftUser(oauth2User, userRequest);
//      }
//
//      return oauth2User;
//    } catch (Exception ex) {
//      ex.printStackTrace();
//      throw new OAuth2AuthenticationException(
//          new OAuth2Error("user_processing_error", ex.getMessage(), null), ex);
//    }
//  }
//
//  private OAuth2User processMicrosoftUser(OAuth2User oauth2User, OAuth2UserRequest userRequest) {
//    Map<String, Object> attributes = new HashMap<>(oauth2User.getAttributes());
//
//    System.out.println("Processing Microsoft user with attributes: " + attributes);
//
//    String email = Optional.ofNullable((String) attributes.get("mail"))
//        .or(() -> Optional.ofNullable((String) attributes.get("email")))
//        .or(() -> Optional.ofNullable((String) attributes.get("userPrincipalName")))
//        .or(() -> Optional.ofNullable((String) attributes.get("preferred_username")))
//        .orElseThrow(() -> new OAuth2AuthenticationException(
//            new OAuth2Error("missing_email", "Email not found in Microsoft response", null)));
//
//    if (!attributes.containsKey("sub") && attributes.containsKey("id")) {
//      attributes.put("sub", attributes.get("id"));
//    }
//
//    AIUser user = userRepository.findByEmailAndDisabledFalse(email);
//    if (user == null) {
//      throw new OAuth2AuthenticationException(
//          new OAuth2Error("user_not_found",
//              "User not found. Please consider registering before logging in.", null));
//    }
//
//    return new CustomOAuth2User(user, attributes, null, oauth2User.getAuthorities());
//  }
//}