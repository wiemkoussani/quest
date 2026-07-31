package com.africinvest.app;

import com.africinvest.erp.aspects.TraceIdInterceptor;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import java.util.concurrent.ThreadPoolExecutor;
import javax.net.ssl.SSLException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.*;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebConfig implements WebMvcConfigurer {

  private static final Integer STATIC_RESOURCES_AGE = 350000000;

  @Value("${application.fileLocation}")
  private String fileLocation;


  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    registry.addResourceHandler("/auth/assets/*").addResourceLocations("classpath:/ngerp-v2/login/assets/").setCachePeriod(0);

    registry.addResourceHandler("/auth/**").addResourceLocations("classpath:/ngerp-v2/login/");

    registry.addResourceHandler("/v2/auth/**").addResourceLocations("classpath:/ngerp-v2/login/").setCachePeriod(0);

    registry.addResourceHandler("/v2/auth/assets/**").addResourceLocations("classpath:/ngerp-v2/login/assets/").setCachePeriod(0);

    registry.addResourceHandler("/auth-investor/*")
        .addResourceLocations("classpath:/investor-portal/login/")
        .setCachePeriod(0);

    registry.addResourceHandler("/auth-investor/assets/**")
        .addResourceLocations("classpath:/investor-portal/login/assets/").setCachePeriod(0);

    registry.addResourceHandler("/v2/erp-v2/**").addResourceLocations("classpath:/ngerp-v2/app/")
        .setCachePeriod(STATIC_RESOURCES_AGE);

    registry.addResourceHandler("/erp-v2/**").addResourceLocations("classpath:/ngerp-v2/app/")
        .setCachePeriod(STATIC_RESOURCES_AGE);

    registry.addResourceHandler("/investor-portal/**")
        .addResourceLocations("classpath:/investor-portal/app/")
        .setCachePeriod(0);
    registry.addResourceHandler("/ws/**").addResourceLocations("classpath:/app/").setCachePeriod(0);

    registry.addResourceHandler("/app/**").addResourceLocations("classpath:/app/")
        .setCachePeriod(0);
    registry.addResourceHandler("/files/**").addResourceLocations("file:///" + fileLocation)
        .setCachePeriod(0);
    registry.addResourceHandler("/assets/**").addResourceLocations("classpath:/assets/")
        .setCachePeriod(0);
    registry.addResourceHandler("/resources/**").addResourceLocations("classpath:/")
        .setCachePeriod(0);

    registry.addResourceHandler("/assets/**").addResourceLocations("classpath:/assets/")
        .setCachePeriod(0);
    registry.addResourceHandler("/resources/**").addResourceLocations("classpath:/")
        .setCachePeriod(0);

    registry.addResourceHandler("swagger-ui.html")
        .addResourceLocations("classpath:/META-INF/resources/");

    registry.addResourceHandler("/webjars/**")
        .addResourceLocations("classpath:/META-INF/resources/webjars/");
    registry.addResourceHandler("/auth/app/components/public/*")
        .addResourceLocations("classpath:/app/components/public/").setCachePeriod(0);

    // Company portal
    registry.addResourceHandler("/auth-company/*")
        .addResourceLocations("classpath:/company-portal/login/")
        .setCachePeriod(0);
    registry.addResourceHandler("/auth-company/assets/**")
        .addResourceLocations("classpath:/company-portal/login/assets/").setCachePeriod(0);
    registry.addResourceHandler("/company-portal/**")
        .addResourceLocations("classpath:/company-portal/app/")
        .setCachePeriod(0);
  }

  @Override
  public void addViewControllers(ViewControllerRegistry registry) {
    registry.addRedirectViewController("/erp-v2/", "/v2/erp-v2/index.html");
    registry.addRedirectViewController("/auth/", "/v2/auth/login.html");
    registry.addRedirectViewController("/erp-v2/", "/v2/erp-v2/index.html");
    registry.addRedirectViewController("/auth-investor/", "/portals/auth-investor/login.html");
    registry.addRedirectViewController("/auth-company/", "/company-portal/auth-company/login.html");
    registry.addRedirectViewController("/investor-portal/", "/portals/investor-portal/index.html");
  }

  @Override
  public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
    configurer.defaultContentType(MediaType.APPLICATION_JSON);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new TraceIdInterceptor());
  }

  @Bean
  public WebClient.Builder webClientBuilder() throws SSLException {
    SslContext sslContext = SslContextBuilder.forClient()
        .trustManager(InsecureTrustManagerFactory.INSTANCE)
        .build();

    HttpClient httpClient = HttpClient.create()
        .secure(sslContextSpec -> sslContextSpec.sslContext(sslContext));

    return WebClient.builder()
        .clientConnector(new ReactorClientHttpConnector(httpClient));
  }

  @Override
  public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
    configurer.setTaskExecutor(mvcTaskExecutor());
    configurer.setDefaultTimeout(420_000L);
  }

  /**
   * Configures a dedicated asynchronous task executor for handling AI-related operations, such as uploading documents to QuestAI. This
   * executor is used with {@link org.springframework.scheduling.annotation.Async} by specifying the bean name "mvcTaskExecutor".
   *
   * <p>Configuration details:
   * <ul>
   *     <li>Core pool size: 10 threads always ready</li>
   *     <li>Maximum pool size: 50 threads to handle peak load</li>
   *     <li>Queue capacity: 100 tasks before creating additional threads</li>
   *     <li>Thread name prefix: "mvc-task-" for easier debugging</li>
   *     <li>Rejected execution policy: {@link java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy}
   *         – tasks are executed in the caller thread if the queue is full</li>
   *     <li>Wait for tasks to complete on shutdown: true</li>
   *     <li>Maximum wait time on shutdown: 60 seconds</li>
   * </ul>
   *
   * <p>This executor ensures that asynchronous AI tasks run efficiently without blocking the main application
   * threads and provides safe shutdown behavior.
   *
   * @return an initialized {@link AsyncTaskExecutor} for async operations
   */
  @Bean(name = "mvcTaskExecutor")
  public AsyncTaskExecutor mvcTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(10);
    executor.setMaxPoolSize(50);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("mvc-task-");
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
    executor.setWaitForTasksToCompleteOnShutdown(true);
    executor.setAwaitTerminationSeconds(60);
    executor.initialize();
    return executor;
  }
}
