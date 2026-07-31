package com.africinvest.erp.converters.mappers.services;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import org.jsoup.Jsoup;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CommonMapperService {

  @Autowired
  private AIUserRepository userRepository;
  @Autowired
  private CompanyRepository companyRepository;

  @Named("convertDateToTimestamp")
  public Long convertDateToTimestamp(Date date) {
    return date != null ? date.getTime() : null;
  }

  @Named("convertTimestampToDate")
  public Date convertTimestampToDate(Long date) {
    return date != null ? new Date(date) : null;
  }

  @Named("transformTextEditorString")
  public String transformTextEditorString(String text) {
    return text != null ? Jsoup.parse(text).text() : null;
  }

  @Named("getAIUserById")
  public AIUser getAIUserById(Long id) {
    return id != null ? userRepository.findById(id).orElse(null) : null;
  }

  @Named("getCompanyById")
  public Company getCompanyById(Long id) {
    return id != null ? companyRepository.findById(id).orElse(null) : null;
  }

  @Named("convertLocalDateToTimestamp")
  public Long convertLocalDateToTimestamp(LocalDate date) {
    return date != null ? Date.from(
        date.atStartOfDay(ZoneId.systemDefault()).toInstant()).getTime() : null;
  }

  @Named("convertTimestampToLocalDate")
  public LocalDate convertTimestampToLocalDate(Long date) {
    return date != null ? LocalDate.ofInstant(new Date(date).toInstant(), ZoneId.systemDefault())
        : null;
  }

  @Named("isNotNull")
  public Boolean isNotNull(Object value) {
    return value != null;
  }

  @Named("toString")
  public String toString(Object value) {
    if (value != null) {
      return value.toString();
    }
    return null;
  }

  @Named("getNameOrGenericName")
  public String getNameOrGenericName(Object object) {
    try {
      Method getNameMethod = object.getClass().getMethod("getName");
      Method getGenericNameMethod = object.getClass().getMethod("getGenericName");
      String name = (String) getNameMethod.invoke(object);
      String genericName = (String) getGenericNameMethod.invoke(object);
      return name != null ? name : genericName;
    } catch (Exception e) {
      throw new RuntimeException("Error accessing name or generic name", e);
    }
  }
}

