package com.africinvest.erp.service.impl.ExternalEvent;

import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.service.ExternalEvent.IExternalEventService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ExternalEventServiceFactory {

  private final Map<EventAPIProvider, IExternalEventService> serviceMap;

  public ExternalEventServiceFactory(List<IExternalEventService> services) {
    serviceMap = services
        .stream()
        .collect(Collectors
            .toUnmodifiableMap(
                IExternalEventService::getProvider,
                Function.identity()
            )
        );
  }

  public IExternalEventService getService(EventAPIProvider provider) {
    return Optional
        .ofNullable(serviceMap.get(provider))
        .orElseThrow(IllegalArgumentException::new);
  }
}
