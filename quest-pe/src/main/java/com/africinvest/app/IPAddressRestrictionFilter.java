package com.africinvest.app;

import com.africinvest.erp.domain.parameter.IPAddressRestrictionConfiguration;
import com.africinvest.erp.enumerations.IPRestrictionStrategyEnum;
import com.africinvest.erp.repository.parameter.IPAddressRestrictionConfigurationRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IPAddressRestrictionFilter implements Filter {

  private static final String[] IP_HEADER_CANDIDATES = {"X-Forwarded-For", "Proxy-Client-IP",
          "WL-Proxy-Client-IP",
          "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP",
          "HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"};

  private final IPAddressRestrictionConfigurationRepository ipAddressRestrictionConfigurationRepository;

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
    // TODO Auto-generated method stub

  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
          throws IOException, ServletException {
    // NOTE: @Transactional was removed from this method. It previously wrapped
    // the entire request (including chain.doFilter, i.e. the whole controller +
    // agent/LLM call downstream) in a single open DB transaction/connection for
    // the full request duration. When the LLM call (Ollama) was slow or timed
    // out, that transaction stayed open for minutes, holding row locks on
    // ai_message and causing "Lock wait timeout exceeded" for every other
    // concurrent request. The repository call below already gets its own
    // short-lived transaction automatically from Spring Data JPA's
    // SimpleJpaRepository, so no explicit @Transactional is needed here.
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;
    IPAddressRestrictionConfiguration config = ipAddressRestrictionConfigurationRepository.findTopByOrderByIdDesc();
    String ipAddress = getClientIpAddress(req);
    if (config == null || config.getStrategy().equals(IPRestrictionStrategyEnum.ALL)
            || (config.getStrategy().equals(IPRestrictionStrategyEnum.ALLOW)
            && config.getSelectedAddress().contains(ipAddress))) {
      chain.doFilter(request, response);
    } else if (config.getStrategy().equals(IPRestrictionStrategyEnum.DENY)
            && config.getSelectedAddress().contains(ipAddress)) {
      res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "IP address blocked");
    } else {
      chain.doFilter(request, response);
    }

  }

  @Override
  public void destroy() {
    // TODO Auto-generated method stub

  }

  private String getClientIpAddress(HttpServletRequest request) {
    for (String header : IP_HEADER_CANDIDATES) {
      String ip = request.getHeader(header);
      if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
        return ip;
      }
    }
    return request.getRemoteAddr();
  }

}