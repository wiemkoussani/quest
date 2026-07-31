package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.dto.investor.KYCInvestorDto;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.KYCInvestorRepository;
import com.africinvest.erp.service.Investor.IInvestorKYCService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorKYCServiceImpl implements IInvestorKYCService {

  private final InvestorRepository investorRepository;

  private final KYCInvestorRepository kycInvestorRepository;

  private final InvestorMapper investorMapper;

  @Override
  @Transactional
  public KYCInvestorDto getKYCInvestor(Long investorId, Integer revisionNumber)
      throws InvestorNotFoundException {
    KYCInvestorDto kycDto = new KYCInvestorDto();
    Investor investor = investorRepository.findById(investorId).orElse(null);
    KYCInvestor kycInvestor = findKYCInvestorFromRepository(investor, revisionNumber);
    if (investor == null) {
      throw new InvestorNotFoundException();
    }
    if (investor.getKycInvestor() != null) {
      kycDto = investorMapper.kycInvestorToKYCInvestorDto(kycInvestor);
    }
    return kycDto;
  }

  private KYCInvestor findKYCInvestorFromRepository(Investor investor, Integer revisionNumber) {
    KYCInvestor kycInvestor;
    if (revisionNumber == null) {
      kycInvestor = investor.getKycInvestor();
    } else {
      kycInvestor = kycInvestorRepository.findByInvestor(investor);
      kycInvestor = kycInvestorRepository.findRevision(kycInvestor.getId(), revisionNumber).get()
          .getEntity();
    }
    return kycInvestor;
  }

  @Override
  public KYCInvestorDto getDeletedKYCInvestor(Long id, Integer revisionNumber) {
    KYCInvestorDto kycDto;
    KYCInvestor kycInvestor = investorRepository.getRemovedKYCInvestor(id, revisionNumber);
    kycDto = investorMapper.kycInvestorToKYCInvestorDto(kycInvestor);
    return kycDto;
  }
}
