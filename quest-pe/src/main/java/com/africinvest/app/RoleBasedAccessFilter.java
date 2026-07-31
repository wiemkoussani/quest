package com.africinvest.app;

import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.json.JSONObject;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RoleBasedAccessFilter extends OncePerRequestFilter {

  private static final String URL_PREFIX = "/quest-pe/v2/erp/";

  private static final ArrayList<String> PROCESSED_ENDPOINTS = new ArrayList<String>() {
    {
      add("funds");
      add("deals/dealById");
      add("deals/dealShortcut");
      add("dealCompany/overview");
      add("company");
      add("updateCompany");
      add("investors");
    }
  };

  private static final ArrayList<String> AFRICINVEST_ENTITY_PATTERNS = new ArrayList<String>() {
    {
      add("funds/");
      add("funds");
      add("company/");
      add("updateCompany");
      add("investors/");
      add("investors");
    }
  };

  private static final ArrayList<String> DEAL_PATTERNS = new ArrayList<String>() {
    {
      add("deals/");
      add("dealCompany/");
    }
  };

  private static final Map<String, String> REQUEST_PARAM_BY_GET_URL_MAP = Stream
      .of(new String[][]{{"deals/dealShortcut", "id"}})
      .collect(Collectors.toMap(data -> data[0], data -> data[1]));

  private static final ArrayList<String> PATH_VARIABLE_BY_POST_URL = new ArrayList<String>() {
    {
      add("dealCompany/overview/");
    }
  };

  private IRoleBasedAccessManagementService roleBasedAccessManagementService;

  public RoleBasedAccessFilter(IRoleBasedAccessManagementService roleBasedAccessManagementService) {
    this.roleBasedAccessManagementService = roleBasedAccessManagementService;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                  FilterChain filterChain)
      throws ServletException, IOException {
    String path = request.getRequestURI();
    path = path.replace(URL_PREFIX, "");
    boolean isAfricinvestEntityRelatedCheck = AFRICINVEST_ENTITY_PATTERNS.stream()
        .anyMatch(path::startsWith);
    boolean isDealRelatedCheck = DEAL_PATTERNS.stream().anyMatch(path::startsWith);
    System.out.println("Processed Path " + path);
    if (request.getMethod().equals("GET")) {
      String idParam = null;
      if (REQUEST_PARAM_BY_GET_URL_MAP.containsKey(path)) {
        idParam = request.getParameter(REQUEST_PARAM_BY_GET_URL_MAP.get(path));
      } else {
        List<String> pathSegments = Stream.of(path.split("/")).collect(Collectors.toList());
        idParam = pathSegments.stream().reduce((first, second) -> second).get();
      }
      if (NumberUtils.isNumber(idParam)) {
        Long entityId = Long.valueOf(idParam);
        if ((isAfricinvestEntityRelatedCheck && !roleBasedAccessManagementService
            .hasEntityAccessByOperation(entityId, OperationTypeEnum.VIEW))
            || (isDealRelatedCheck && !roleBasedAccessManagementService.hasDealAccessByOperation(
            entityId,
            OperationTypeEnum.VIEW))) {
          response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Access Operation not permitted");
          return;
        }
      }

    }
    if ((request.getMethod().equals("POST") || request.getMethod().equals("PUT"))) {
      if (PATH_VARIABLE_BY_POST_URL.stream().anyMatch(path::startsWith)) {
        List<String> pathSegments = Stream.of(path.split("/")).collect(Collectors.toList());
        String idParam = pathSegments.stream().reduce((first, second) -> second).get();
        if (NumberUtils.isNumber(idParam)) {
          Long entityId = Long.valueOf(idParam);
          if (isDealRelatedCheck && !roleBasedAccessManagementService.hasDealAccessByOperation(
              entityId,
              OperationTypeEnum.UPDATE)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                "Access Operation not permitted");
            return;
          }
        }
      } else {
        HttpRequestWrapper requestWrapper = new HttpRequestWrapper(request);
        JSONObject bodyObject = new JSONObject(requestWrapper.getBody());
        if (bodyObject.has("id") && NumberUtils.isNumber(bodyObject.get("id").toString())) {
          Long entityId = Long.valueOf(bodyObject.get("id").toString());
          if (isAfricinvestEntityRelatedCheck && !roleBasedAccessManagementService
              .hasEntityAccessByOperation(entityId, OperationTypeEnum.UPDATE)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                "Access Operation not permitted");
            return;
          }
        }
        filterChain.doFilter(requestWrapper, response);
        return;
      }
    }
    filterChain.doFilter(request, response);

  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
    String path = request.getRequestURI();
    path = path.replace(URL_PREFIX, "");
    List<String> pathSegments = Stream.of(path.split("/")).collect(Collectors.toList());
    String pathSegment = pathSegments.stream().reduce((first, second) -> second).get();
    if (NumberUtils.isNumber(pathSegment)) {
      pathSegments.remove(pathSegments.size() - 1);
      pathSegment = StringUtils.join(pathSegments, "/");
    } else {
      pathSegment = path;
    }
    return !PROCESSED_ENDPOINTS.contains(pathSegment);
  }

}
