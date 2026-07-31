package com.africinvest.app;

import jakarta.servlet.MultipartConfigElement;
import org.apache.catalina.Context;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TomcatCustomizer {

  @Bean
  public WebServerFactoryCustomizer<TomcatServletWebServerFactory> servletContainer() {
    return factory -> factory.addContextCustomizers((Context context) -> {

      MultipartConfigElement multipartConfig = new MultipartConfigElement(
          System.getProperty("java.io.tmpdir"),
          52428800L,
          52428800L,
          2048
      );

      context.setAllowCasualMultipartParsing(true);
    });
  }
}