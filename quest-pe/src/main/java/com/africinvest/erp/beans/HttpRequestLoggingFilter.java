package com.africinvest.erp.beans;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.AbstractRequestLoggingFilter;

//@Component
//@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
@AllArgsConstructor
public class HttpRequestLoggingFilter extends AbstractRequestLoggingFilter {

  private SessionBean sessionBean;

  private Logger logger = LoggerFactory.getLogger(this.getClass());

  @Override
  protected void beforeRequest(HttpServletRequest request, String message) {
    String login = "";
    if (sessionBean.getUser() != null) {
      login = sessionBean.getUser().getLogin();
    }
    logger.info(
        " *** [ Request ]" +
            " *** [" + request.getHeader("X-FORWARDED-FOR") + "]" +
            " *** [" + request.getRequestedSessionId() + "]" +
            " *** [" + login + "]" +
            " *** [" + request.getRequestURL().toString()
            .substring(request.getRequestURL().toString().indexOf("quest-pe")) + "]"
    );
  }

  @Override
  protected void afterRequest(HttpServletRequest request, String message) {
  }
}
