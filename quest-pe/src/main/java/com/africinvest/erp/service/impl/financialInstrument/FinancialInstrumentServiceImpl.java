package com.africinvest.erp.service.impl.financialInstrument;

import com.africinvest.erp.converters.mappers.financialInstrument.FinancialInstrumentMapper;
import com.africinvest.erp.domain.financialInstrument.*;
import com.africinvest.erp.dto.financialInstrument.*;
import com.africinvest.erp.repository.financialInstrument.*;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.financialInstrument.IFinancialInstrumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinancialInstrumentServiceImpl implements IFinancialInstrumentService {

  private final FinancialInstrumentMapper financialInstrumentMapper;
  private final ActionInstrumentRepository actionInstrumentRepository;
  private final BondInstrumentRepository bondInstrumentRepository;
  private final GrantInstrumentRepository grantInstrumentRepository;
  private final InvestVehicleActionInstrumentRepository investVehicleActionInstrumentRepository;
  private final LoanInstrumentRepository loanInstrumentRepository;
  private final ObligationInstrumentRepository obligationInstrumentRepository;
  private final OffBalanceSheetInstrumentRepository offBalanceSheetInstrumentRepository;
  private final IDocumentService documentService;

  @Override
  public ActionInstrumentDto updateActionInstrument(ActionInstrumentDto actionInstrumentDto) {
    ActionInstrument actionInstrument = financialInstrumentMapper.actionInstrumentDtoToActionInstrument(actionInstrumentDto);
    ActionInstrument finalActionInstrument = actionInstrument;
    actionInstrument.getNominalValues().forEach(nominalValue -> nominalValue.setInstrumentInfo(finalActionInstrument));
    actionInstrument.getVotingRights().forEach(votingRight -> votingRight.setInstrumentInfo(finalActionInstrument));
    actionInstrument.getOptions().forEach(option -> option.setInstrumentInfo(finalActionInstrument));
    documentService.removeStagingTagFromDocuments(actionInstrument.getDocuments());
    actionInstrument = actionInstrumentRepository.save(actionInstrument);
    return financialInstrumentMapper.actionInstrumentToActionInstrumentDto(actionInstrument);
  }

  @Override
  public BondInstrumentDto updateBondInstrument(BondInstrumentDto bondInstrumentDto) {
    BondInstrument bondInstrument = financialInstrumentMapper.bondInstrumentDtoToBondInstrument(bondInstrumentDto);
    BondInstrument finalBondInstrument = bondInstrument;
    bondInstrument.getNominalValues().forEach(nominalValue -> nominalValue.setInstrumentInfo(finalBondInstrument));
    bondInstrument.getConversionTerms().setInstrumentInfo(finalBondInstrument);
    documentService.removeStagingTagFromDocuments(bondInstrument.getDocuments());
    bondInstrument = bondInstrumentRepository.save(bondInstrument);
    return financialInstrumentMapper.bondInstrumentToBondInstrumentDto(bondInstrument);
  }

  @Override
  public GrantInstrumentDto updateGrantInstrument(GrantInstrumentDto grantInstrumentDto) {
    GrantInstrument grantInstrument = financialInstrumentMapper.grantInstrumentDtoToGrantInstrument(grantInstrumentDto);
    grantInstrument.getGrantCharacteristics().setInstrumentInfo(grantInstrument);
    grantInstrument.getOtherInfo().setInstrumentInfo(grantInstrument);
    documentService.removeStagingTagFromDocuments(grantInstrument.getDocuments());
    grantInstrument = grantInstrumentRepository.save(grantInstrument);
    return financialInstrumentMapper.grantInstrumentToGrantInstrumentDto(grantInstrument);
  }

  @Override
  public InvestVehicleActionInstrumentDto updateInvestVehicleActionInstrument(
      InvestVehicleActionInstrumentDto investVehicleActionInstrumentDto) {
    InvestVehicleActionInstrument investVehicleActionInstrument = financialInstrumentMapper.investVehicleActionInstrumentDtoToInvestVehicleActionInstrument(
        investVehicleActionInstrumentDto);
    InvestVehicleActionInstrument finalInvestVehicleActionInstrument = investVehicleActionInstrument;
    investVehicleActionInstrument.getInstrumentTerm().setInstrumentInfo(
        finalInvestVehicleActionInstrument);
    investVehicleActionInstrument.getInvestVehicleVotingRights()
        .forEach(votingRight -> votingRight.setInstrumentInfo(finalInvestVehicleActionInstrument));
    investVehicleActionInstrument.getSpecialRightsAndTerms()
        .forEach(specialRightsAndTerms -> specialRightsAndTerms.setInstrumentInfo(finalInvestVehicleActionInstrument));
    documentService.removeStagingTagFromDocuments(investVehicleActionInstrument.getDocuments());
    investVehicleActionInstrument = investVehicleActionInstrumentRepository.save(investVehicleActionInstrument);
    return financialInstrumentMapper.investVehicleActionInstrumentToInvestVehicleActionInstrumentDto(investVehicleActionInstrument);
  }

  @Override
  public LoanInstrumentDto updateLoanInstrument(LoanInstrumentDto loanInstrumentDto) {
    LoanInstrument loanInstrument = financialInstrumentMapper.loanInstrumentDtoToLoanInstrument(loanInstrumentDto);
    LoanInstrument finalLoanInstrument = loanInstrument;
    loanInstrument.getInterestDueDates().forEach(interestDueDate -> interestDueDate.setInstrumentInfo(finalLoanInstrument));
    loanInstrument.getRepaymentDates().forEach(repaymentDate -> repaymentDate.setInstrumentInfo(finalLoanInstrument));
    documentService.removeStagingTagFromDocuments(loanInstrument.getDocuments());
    loanInstrument = loanInstrumentRepository.save(loanInstrument);
    return financialInstrumentMapper.loanInstrumentToLoanInstrumentDto(loanInstrument);
  }

  @Override
  public ObligationInstrumentDto updateObligationInstrument(ObligationInstrumentDto obligationInstrumentDto) {
    ObligationInstrument obligationInstrument = financialInstrumentMapper.obligationInstrumentDtoToObligationInstrument(
        obligationInstrumentDto);
    ObligationInstrument finalObligationInstrument = obligationInstrument;
    obligationInstrument.getNominalValues().forEach(nominalValue -> nominalValue.setInstrumentInfo(finalObligationInstrument));
    obligationInstrument.getRepaymentDates().forEach(repaymentDate -> repaymentDate.setInstrumentInfo(finalObligationInstrument));
    obligationInstrument.getInterestDueDates().forEach(interestDueDate -> interestDueDate.setInstrumentInfo(finalObligationInstrument));
    documentService.removeStagingTagFromDocuments(obligationInstrument.getDocuments());
    obligationInstrument = obligationInstrumentRepository.save(obligationInstrument);
    return financialInstrumentMapper.obligationInstrumentToObligationInstrumentDto(obligationInstrument);
  }

  @Override
  public OffBalanceSheetInstrumentDto updateOffBalanceSheetInstrument(OffBalanceSheetInstrumentDto offBalanceSheetInstrumentDto) {
    OffBalanceSheetInstrument offBalanceSheetInstrument = financialInstrumentMapper.offBalanceSheetInstrumentDtoToOffBalanceSheetInstrument(
        offBalanceSheetInstrumentDto);
    offBalanceSheetInstrument.getOtherInfo().setInstrumentInfo(offBalanceSheetInstrument);
    documentService.removeStagingTagFromDocuments(offBalanceSheetInstrument.getDocuments());
    offBalanceSheetInstrument = offBalanceSheetInstrumentRepository.save(offBalanceSheetInstrument);
    return financialInstrumentMapper.offBalanceSheetInstrumentToOffBalanceSheetInstrumentDto(offBalanceSheetInstrument);
  }

  @Override
  public ActionInstrumentDto getActionInstrument(Long id) {
    ActionInstrument actionInstrument = actionInstrumentRepository.findById(id).orElse(null);
    return financialInstrumentMapper.actionInstrumentToActionInstrumentDto(actionInstrument);
  }

  @Override
  public BondInstrumentDto getBondInstrument(Long id) {
    BondInstrument bondInstrument = bondInstrumentRepository.findById(id).orElse(null);
    return financialInstrumentMapper.bondInstrumentToBondInstrumentDto(bondInstrument);
  }

  @Override
  public GrantInstrumentDto getGrantInstrument(Long id) {
    GrantInstrument grantInstrument = grantInstrumentRepository.findById(id).orElse(null);
    return financialInstrumentMapper.grantInstrumentToGrantInstrumentDto(grantInstrument);
  }

  @Override
  public InvestVehicleActionInstrumentDto getInvestVehicleActionInstrument(Long id) {
    InvestVehicleActionInstrument investVehicleActionInstrument = investVehicleActionInstrumentRepository.findById(id).orElse(null);
    return financialInstrumentMapper.investVehicleActionInstrumentToInvestVehicleActionInstrumentDto(investVehicleActionInstrument);
  }

  @Override
  public LoanInstrumentDto getLoanInstrument(Long id) {
    LoanInstrument loanInstrument = loanInstrumentRepository.findById(id).orElse(null);
    return financialInstrumentMapper.loanInstrumentToLoanInstrumentDto(loanInstrument);
  }

  @Override
  public ObligationInstrumentDto getObligationInstrument(Long id) {
    ObligationInstrument obligationInstrument = obligationInstrumentRepository.findById(id).orElse(null);
    return financialInstrumentMapper.obligationInstrumentToObligationInstrumentDto(obligationInstrument);
  }

  @Override
  public OffBalanceSheetInstrumentDto getOffBalanceSheetInstrument(Long id) {
    OffBalanceSheetInstrument offBalanceSheetInstrument = offBalanceSheetInstrumentRepository.findById(id).orElse(null);
    return financialInstrumentMapper.offBalanceSheetInstrumentToOffBalanceSheetInstrumentDto(offBalanceSheetInstrument);
  }
}
