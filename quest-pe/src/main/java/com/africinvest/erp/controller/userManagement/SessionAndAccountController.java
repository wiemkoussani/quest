package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.UnlockAccountParams;
import com.africinvest.erp.service.UserManagement.ISessionAndAccountService;
import com.africinvest.utils.constants.TimeConstants;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.Map;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class SessionAndAccountController {

  private final ISessionAndAccountService sessionAndAccountService;


  @RequestMapping("/account/unlockUrl/{uniqueUrl}")
  public String unlockAccountUrl(@PathVariable String uniqueUrl) {

    if (!sessionAndAccountService.validateUniqueUnlockUrl(uniqueUrl)) {
      return "shared/error-pages/404";
    }
    return "components/public/unlock-account";

  }

  @PostMapping(value = "/account/unlockUserAccount")
  public @ResponseBody Map<String, Boolean> performUnlockAccount(
      @Valid @RequestBody UnlockAccountParams params,
      HttpServletResponse response) {

    boolean failed = true;
    String accessTokenHost = sessionAndAccountService.UnlockUserAccount(params.getUniqueUrl(),
        params.getToken());
    if (accessTokenHost != null) {
      java.sql.Timestamp timeStamp = new Timestamp(System.currentTimeMillis());
      Long timestamp = timeStamp.getTime();
      Cookie cookie = new Cookie("africinvest_" + timestamp, accessTokenHost);
      cookie.setMaxAge(TimeConstants.PERSISTENT_COOKIE_MAX_AGE);
      cookie.setPath("/");
      response.addCookie(cookie);
      failed = false;
    }

    return Collections.singletonMap("failed", failed);
  }

}
