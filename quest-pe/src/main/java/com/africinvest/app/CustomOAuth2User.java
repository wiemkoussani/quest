package com.africinvest.app;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Collection;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class CustomOAuth2User extends AIUser implements OAuth2User {

  private final AIUser user;
  private Map<String, Object> attributes;
  private String token;
  private Collection<? extends GrantedAuthority> authorities;


  public CustomOAuth2User(AIUser user, Map<String, Object> attributes, String token) {
    this.user = user;
    this.attributes = attributes;
    this.token = token;
  }


  public CustomOAuth2User(AIUser user, Map<String, Object> attributes, String token, Collection<? extends GrantedAuthority> authorities) {
    this.user = user;
    this.attributes = attributes;
    this.token = token;
    this.authorities = authorities;
  }

  @Override
  public Map<String, Object> getAttributes() {
    return attributes;
  }

  @Override
  public String getName() {
    return (String) attributes.get("name");
  }

  @Override
  public String getEmail() {
    return (String) attributes.get("email");
  }

  @Override
  public String getUsername() {
    return (String) attributes.get("email");
  }

  public String getToken() {
    return token;
  }


  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }
}