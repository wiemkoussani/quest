package com.africinvest.erp.aspects;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.CodeSignature;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@AllArgsConstructor
public class RestLoggingAspect {

  private final Logger controllerLogger = LoggerFactory.getLogger(
      "com.africinvest.erp.aspects.RestLoggingAspect.controller");
  private final Logger serviceLogger = LoggerFactory.getLogger(
      "com.africinvest.erp.aspects.RestLoggingAspect.service");
  private final Logger repositryLogger = LoggerFactory.getLogger(
      "com.africinvest.erp.aspects.RestLoggingAspect.repository");
  private final Logger exceptionLogger = LoggerFactory.getLogger(
      "com.africinvest.erp.aspects.RestLoggingAspect.exception");
  @Value("${log.aspect.http.method.type.display.controllers}")
  private String aspectMethodRJsonBodyDisplay;
  @Value("${log.aspect.services.display}")
  private String logAspectServicesDisplay;
  @Value("${log.aspect.repositories.display}")
  private String logAspectRepositoriesDisplay;
  @Value("${log.aspect.display}")
  private String logAspectDisplay;
  private ObjectMapper mapper;

  public static String getHttpMethod(Method method) {
    // Check for GetMapping and other specific annotations
    if (method.isAnnotationPresent(GetMapping.class)) {
      return "GET";
    } else if (method.isAnnotationPresent(PostMapping.class)) {
      return "POST";
    } else if (method.isAnnotationPresent(DeleteMapping.class)) {
      return "DELETE";
    } else if (method.isAnnotationPresent(PutMapping.class)) {
      return "PUT";
    } else if (method.isAnnotationPresent(PatchMapping.class)) {
      return "PATCH";
    } else if (method.isAnnotationPresent(RequestMapping.class)) {
      RequestMapping requestMapping = method.getAnnotation(RequestMapping.class);
      RequestMethod[] methods = requestMapping.method();
      if (methods.length == 0) {
        return "UNKNOWN";
      } else {
        return Arrays.stream(methods)
            .map(Enum::name)
            .findFirst()
            .orElse("UNKNOWN");
      }
    }
    return "UNKNOWN";
  }

  @Pointcut("within(com.africinvest.erp.controller..*) " +
      "&& (@annotation(org.springframework.web.bind.annotation.RequestMapping) " +
      "|| @annotation(org.springframework.web.bind.annotation.GetMapping) " +
      "|| @annotation(org.springframework.web.bind.annotation.PostMapping) " +
      "|| @annotation(org.springframework.web.bind.annotation.DeleteMapping)) " +
      "|| @annotation(org.springframework.web.bind.annotation.PutMapping) ")
  public void pointcut() {
  }

  @Before("pointcut()")
  public void logMethod(JoinPoint joinPoint) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      long startTime = System.currentTimeMillis();
      MethodSignature signature = (MethodSignature) joinPoint.getSignature();

      Method method = signature.getMethod();
      String httpRequestMethod = getHttpMethod(method);
      Map<String, Object> parameters = getParameters(joinPoint);
      String controllerName = joinPoint.getTarget().getClass().getSimpleName();
      String methodName = signature.getName();

      HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
      request.setAttribute("startTime", startTime);
      String URL = request.getRequestURI();
      String ipAddress = request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
      String username = "";
      if (request.getUserPrincipal() != null) {
        if (request.getUserPrincipal().getName() != null) {
          username = request.getUserPrincipal().getName();
        }
      }
      String traceId = generateTraceId();
      MDC.put("traceId", traceId);
      MDC.put("ipAddress", ipAddress);
      MDC.put("username", username);

      ObjectMapper mapper = new ObjectMapper();
      String indentedString = "";
      try {
        Object jsonString = mapper.readValue(mapper.writeValueAsString(parameters), Object.class);
        if (httpRequestMethod.toString()
            .equalsIgnoreCase(aspectMethodRJsonBodyDisplay)) {
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        }
        controllerLogger.info(
            "==> [traceID: {}][IP: {}][Username: {}][Controller: {}][Method: {}][Path: {}][HTTP Method: {}][RequestBody: {}]",
            traceId, ipAddress, username, controllerName, methodName, URL, httpRequestMethod, indentedString);
      } catch (JsonProcessingException e) {
        controllerLogger.error("Error while converting");
      }
    }
  }

  @AfterReturning(pointcut = "pointcut()", returning = "entity")
  public void logMethodAfter(JoinPoint joinPoint, ResponseEntity<?> entity) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      long endTime = System.currentTimeMillis();
      MethodSignature signature = (MethodSignature) joinPoint.getSignature();
      Method method = signature.getMethod();
      String httpRequestMethod = getHttpMethod(method);
      String controllerName = joinPoint.getTarget().getClass().getSimpleName();
      String methodName = signature.getName();

      HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
      HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();

      String ipAddress = request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
      String username = "";
      if (request.getUserPrincipal() != null) {
        if (request.getUserPrincipal().getName() != null) {
          username = request.getUserPrincipal().getName();
        }
      }
      String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "";
      int status = response.getStatus();
      long startTime = (Long) request.getAttribute("startTime");
      long duration = endTime - startTime;
      String indentedString = "";
      try {
        Object jsonString = mapper.readValue(mapper.writeValueAsString(entity.getBody()),
            Object.class);
        if (httpRequestMethod.toString().equalsIgnoreCase(aspectMethodRJsonBodyDisplay)) {
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        }
        controllerLogger.info(
            "<==[traceID: {}][IP: {}][Username: {}][Controller: {}][Method: {}][HTTP Method: {}][status: {}][duration: {}ms][ResponseBody: {}]",
            traceId, ipAddress, username, controllerName, methodName, httpRequestMethod, status, duration, indentedString);
      } catch (JsonProcessingException e) {
        controllerLogger.error("Error while converting", e);
      }
    }
  }

  private Map<String, Object> getParameters(JoinPoint joinPoint) {
    CodeSignature signature = (CodeSignature) joinPoint.getSignature();
    HashMap<String, Object> map = new HashMap<>();
    String[] parameterNames = signature.getParameterNames();
    for (int i = 0; i < parameterNames.length; i++) {
      map.put(parameterNames[i], joinPoint.getArgs()[i]);
    }
    return map;
  }


  @Before("within(com.africinvest.erp.service..*)  " +
      "&& !within(com.africinvest.erp.service.impl.Commons.FlywayServiceImpl) " +
      "&& !within(com.africinvest.erp.service.impl.complianceAlert..*) " +
      "&& !within(com.africinvest.erp.service.impl.Commons.AlertAssigneeService) " +
      "&& !within(com.africinvest.erp.service.impl.UserManagement.InvestorUserServiceImpl) " +
      "&& !within(com.africinvest.erp.service.impl.authentication.InvestorAuthProvider) " +
      "&& !within(com.africinvest.erp.service.impl.quartzMail..*) " +
      "&& !@annotation(org.springframework.scheduling.annotation.Scheduled)")
  public void logServiceMethod(JoinPoint joinPoint) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      Map<String, Object> parameters = getParameters(joinPoint);

      String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "";
      String ipAddress = MDC.get("ipAddress") != null ? MDC.get("ipAddress") : "";
      String username = MDC.get("username") != null ? MDC.get("username") : "";

      String indentedString = "";
      if (logAspectServicesDisplay.equalsIgnoreCase("true")) {
        try {
          Object jsonString = mapper.readValue(mapper.writeValueAsString(parameters), Object.class);
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        } catch (JsonProcessingException e) {
        }
      }
      serviceLogger.info("[traceID: {}][IP: {}][Username: {}][Calling service - Class: {}][Method: {}][Parameters: {}]"
          , traceId
          , ipAddress
          , username
          , joinPoint.getTarget().getClass().getSimpleName()
          , joinPoint.getSignature().getName()
          , indentedString
      );
    }
  }

  @AfterReturning(pointcut = "within(com.africinvest.erp.service..*) " +
      "&& !within(com.africinvest.erp.service.impl.Commons.FlywayServiceImpl) " +
      "&& !within(com.africinvest.erp.service.impl.complianceAlert..*) " +
      "&& !within(com.africinvest.erp.service.impl.Commons.AlertAssigneeService) " +
      "&& !within(com.africinvest.erp.service.impl.UserManagement.InvestorUserServiceImpl) " +
      "&& !within(com.africinvest.erp.service.impl.authentication.InvestorAuthProvider) " +
      "&& !within(com.africinvest.erp.service.impl.quartzMail..*) " +
      "&& !@annotation(org.springframework.scheduling.annotation.Scheduled)", returning = "result")
  public void logServiceMethodReturn(JoinPoint joinPoint, Object result) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      String indentedString = "";
      if (logAspectServicesDisplay.equalsIgnoreCase("true")) {
        try {
          Object jsonString = mapper.readValue(mapper.writeValueAsString(result), Object.class);
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        } catch (JsonProcessingException e) {
        }
      }
      String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "";
      String ipAddress = MDC.get("ipAddress") != null ? MDC.get("ipAddress") : "";
      String username = MDC.get("username") != null ? MDC.get("username") : "";

      serviceLogger.info("[traceID: {}][IP: {}][Username: {}][Service Response - Class: {}][Method: {}]"
              + "[Return: {}]"
          , traceId
          , ipAddress
          , username
          , joinPoint.getTarget().getClass().getSimpleName()
          , joinPoint.getSignature().getName()
          , indentedString
      );
    }
  }

  @Before("within(@org.springframework.stereotype.Repository *)")
  public void logRepositoryMethod(JoinPoint joinPoint) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      Map<String, Object> parameters = getParameters(joinPoint);

      String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "";
      String ipAddress = MDC.get("ipAddress") != null ? MDC.get("ipAddress") : "";
      String username = MDC.get("username") != null ? MDC.get("username") : "";

      String indentedString = "";
      if (logAspectRepositoriesDisplay.equalsIgnoreCase("true")) {
        try {
          Object jsonString = mapper.readValue(mapper.writeValueAsString(parameters), Object.class);
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        } catch (JsonProcessingException e) {

        }
      }
      repositryLogger.info("[traceID: {}][IP: {}][Username: {}][calling repository - Class: {}][Method: {}]"
              + "[Parameters: {}]"
          , traceId
          , ipAddress
          , username
          , joinPoint.getTarget().getClass().getSimpleName()
          , joinPoint.getSignature().getName()
          , indentedString
      );
    }
  }

  @AfterReturning(pointcut = "within(@org.springframework.stereotype.Repository *)", returning = "result")
  public void logRepositoryMethodReturn(JoinPoint joinPoint, Object result) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      String indentedString = "";
      if (logAspectRepositoriesDisplay.equalsIgnoreCase("true")) {
        try {
          Object jsonString = mapper.readValue(mapper.writeValueAsString(result), Object.class);
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        } catch (JsonProcessingException e) {

        }
      }
      String traceId = MDC.get("traceId") != null ? MDC.get("traceId") : "";
      String ipAddress = MDC.get("ipAddress") != null ? MDC.get("ipAddress") : "";
      String username = MDC.get("username") != null ? MDC.get("username") : "";

      repositryLogger.info("[traceID: {}][IP: {}][Username: {}][Repository response - Class: {}][Method: {}]"
              + "[Return: {}]"
          , traceId
          , ipAddress
          , username
          , joinPoint.getTarget().getClass().getSimpleName()
          , joinPoint.getSignature().getName()
          , indentedString
      );
    }
  }

  @AfterThrowing(pointcut = "execution(* com.africinvest.erp.controller..*(..))", throwing = "exception")
  public void logControllerException(JoinPoint joinPoint, Exception exception) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      String methodName = joinPoint.getSignature().getName();
      String className = joinPoint.getTarget().getClass().getName();
      exceptionLogger.info("Exception in method: " + className + "." + methodName);
      exceptionLogger.info("Exception message: " + exception.getMessage());
    }
  }

  @AfterThrowing(pointcut = "execution(* com.africinvest.erp.service..*(..))", throwing = "exception")
  public void logServiceException(JoinPoint joinPoint, Exception exception) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      String methodName = joinPoint.getSignature().getName();
      String className = joinPoint.getTarget().getClass().getName();
      exceptionLogger.info("Exception in method: " + className + "." + methodName);
      exceptionLogger.info("Exception message: " + exception.getMessage());
    }
  }


  private String generateTraceId() {
    return UUID.randomUUID().toString();
  }

  @Before("@annotation(org.springframework.scheduling.annotation.Scheduled) " +
      "&& (within(com.africinvest.erp.service.impl.Deliverables.DeliverableTasksServiceImpl) " +
      "|| within(com.africinvest.erp.service.impl.Commons.EmailServiceImpl) " +
      "|| within(com.africinvest.erp.service.impl.Crm.ContactChangeHandlerServiceImpl) " +
      "|| within(com.africinvest.erp.service.impl.Dashboard.DashboardIndicatorCalculatorImpl))"
  )
  public void logAsyncServiceMethod(JoinPoint joinPoint) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      Map<String, Object> parameters = getParameters(joinPoint);
      String asyncTraceId = generateTraceId();

      MDC.put("asyncTraceId", asyncTraceId);
      String ipAddress = MDC.get("ipAddress") != null ? MDC.get("ipAddress") : "";
      String username = MDC.get("username") != null ? MDC.get("username") : "";

      String indentedString = "";
      if (logAspectServicesDisplay.equalsIgnoreCase("true")) {
        try {
          Object jsonString = mapper.readValue(mapper.writeValueAsString(parameters), Object.class);
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        } catch (JsonProcessingException e) {
        }
      }
      serviceLogger.info("[traceID: {}][IP: {}][Username: {}][Calling service - Class: {}][Method: {}][Parameters: {}]"
          , asyncTraceId
          , ipAddress
          , username
          , joinPoint.getTarget().getClass().getSimpleName()
          , joinPoint.getSignature().getName()
          , indentedString
      );
    }
  }

  @AfterReturning(pointcut = "(@annotation(org.springframework.scheduling.annotation.Scheduled) " +
      "&& (within(com.africinvest.erp.service.impl.Deliverables.DeliverableTasksServiceImpl) " +
      "|| within(com.africinvest.erp.service.impl.Commons.EmailServiceImpl) " +
      "|| within(com.africinvest.erp.service.impl.Crm.ContactChangeHandlerServiceImpl) " +
      "|| within(com.africinvest.erp.service.impl.Dashboard.DashboardIndicatorCalculatorImpl)))", returning = "result")
  public void logAsyncServiceMethodReturn(JoinPoint joinPoint, Object result) {
    if (logAspectDisplay.equalsIgnoreCase("true")) {
      String indentedString = "";
      if (logAspectServicesDisplay.equalsIgnoreCase("true")) {
        try {
          Object jsonString = mapper.readValue(mapper.writeValueAsString(result), Object.class);
          indentedString = mapper.writerWithDefaultPrettyPrinter()
              .writeValueAsString(jsonString);
        } catch (JsonProcessingException e) {
        }
      }
      String asyncTraceId = MDC.get("asyncTraceId") != null ? MDC.get("asyncTraceId") : "";
      String ipAddress = MDC.get("ipAddress") != null ? MDC.get("ipAddress") : "";
      String username = MDC.get("username") != null ? MDC.get("username") : "";

      serviceLogger.info("[traceID: {}][IP: {}][Username: {}][Service Response - Class: {}][Method: {}]"
              + "[Return: {}]"
          , asyncTraceId
          , ipAddress
          , username
          , joinPoint.getTarget().getClass().getSimpleName()
          , joinPoint.getSignature().getName()
          , indentedString
      );
    }
  }
}
