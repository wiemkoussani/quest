package com.africinvest.erp.dto.ExternalEvent;

public enum EventAPIProvider {
  GOOGLE,
  MICROSOFT,
  ZOOM;

  public static EventAPIProvider fromString(String providerName) {
    for (EventAPIProvider provider : EventAPIProvider.values()) {
      if (provider.name().equalsIgnoreCase(providerName)) {
        return provider;
      }
    }
    return null;
  }
}
