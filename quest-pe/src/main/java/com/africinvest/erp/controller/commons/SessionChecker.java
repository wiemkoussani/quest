package com.africinvest.erp.controller.commons;


import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/session")
public class SessionChecker {

  private final SessionBean sessionBean;

  @Value("${application.rootApplicationUrl}")
  private String rootApplicationUrl;


  @GetMapping
  public ResponseEntity<Url> hasSession() {
    AIUser user = sessionBean.getUser();
    if (user == null) {
      return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }
    String redirectUrl = sessionBean.buildUrl("/v2/erp-v2/index.html");
    return new ResponseEntity<>(new Url(redirectUrl),
        HttpStatus.OK);
  }

  class Url {

    private String url;

    Url(String url) {
      this.url = url;
    }

    public String getUrl() {
      return url;
    }

    public void setUrl(String url) {
      this.url = url;
    }
  }
}
