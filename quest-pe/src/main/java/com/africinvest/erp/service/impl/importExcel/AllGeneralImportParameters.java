package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class AllGeneralImportParameters {

  private final AIUserRepository aiuserRepository;

  private final ImportCheckDataService importCheckDataservice;

  private final CountryRepository countryRepository;

  private final CurrencyRepository currencyRepository;

  private final SPVRepository spvRepository;

  public AIUser getOwner(ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<AIUser> owners = aiuserRepository.findByFullName(errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, owners.size()) ? owners.get(0) : null;
  }

  public Location getCountry(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Country> countryList = countryRepository.findByName(errorInfo.getCellValue().trim());
    return importCheckDataservice.checkArraySize(errorInfo, countryList.size()) ? countryList.get(0)
        : null;
  }

  public Currency getCurrency(ImportErrorInfo errorInfo)
      throws NotUniqueResultException, ResultNotFoundException, MandatoryFieldException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, currencies.size()) ? currencies.get(0) : null;
  }

  public SPV getSpv(ImportErrorInfo errorInfo)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    List<SPV> spvs = spvRepository.findByShortName(errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, spvs.size()) ? spvs.get(0) : null;
  }
}
