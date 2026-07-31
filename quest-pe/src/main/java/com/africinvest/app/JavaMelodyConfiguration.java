package com.africinvest.app;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnWebApplication
public class JavaMelodyConfiguration {

	/*@Bean
	public FilterRegistrationBean filterRegistrationBean() {

		Filter javaMelodyFilter = new MonitoringFilter();

		FilterRegistrationBean javaMelodyFilterBean = new FilterRegistrationBean(
				javaMelodyFilter);

		javaMelodyFilterBean.addServletNames("monitoring");

		javaMelodyFilterBean.addUrlPatterns("/*");
		javaMelodyFilterBean.addInitParameter(Parameter.MONITORING_PATH.getCode(), "/v2/administration/monitoring");

		return javaMelodyFilterBean;

	}*/

}
