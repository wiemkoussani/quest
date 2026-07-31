package com.africinvest.erp.aspects;

public class RequestContext {

  private static final ThreadLocal<RequestContext> REQUEST_CONTEXT_THREAD_LOCAL = new ThreadLocal<>();

  private String traceId;
  private String ipAddress;
  private String sessionId;
  private String username;

  private RequestContext(String traceId) {
    this.traceId = traceId;
  }

  public RequestContext(String traceId, String ipAddress, String username,String sessionId) {
    this.traceId = traceId;
    this.ipAddress = ipAddress;
    this.username = username;
    this.sessionId = sessionId;
  }

  public static void setTraceIdAndIpAddressAndUsername(String traceId,String ipAddress,String username,String sessionId) {
    REQUEST_CONTEXT_THREAD_LOCAL.set(new RequestContext(traceId,ipAddress,username,sessionId));
  }

  public static String getTraceId() {
    RequestContext requestContext = REQUEST_CONTEXT_THREAD_LOCAL.get();
    if (requestContext != null) {
      return requestContext.traceId;
    }
    return null;
  }

  public static String getIpAddress() {
    RequestContext requestContext = REQUEST_CONTEXT_THREAD_LOCAL.get();
    if (requestContext != null) {
      return requestContext.ipAddress;
    }
    return null;
  }

  public static String getUsername() {
    RequestContext requestContext = REQUEST_CONTEXT_THREAD_LOCAL.get();
    if (requestContext != null) {
      return requestContext.username;
    }
    return null;
  }
  public static String getSessionId() {
    RequestContext requestContext = REQUEST_CONTEXT_THREAD_LOCAL.get();
    if (requestContext != null) {
      return requestContext.sessionId;
    }
    return null;
  }

  public static void clear() {
    REQUEST_CONTEXT_THREAD_LOCAL.remove();
  }
}
