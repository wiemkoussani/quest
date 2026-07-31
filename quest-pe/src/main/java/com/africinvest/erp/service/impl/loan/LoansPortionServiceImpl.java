package com.africinvest.erp.service.impl.loan;

import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import com.africinvest.erp.enumerations.LoanType;
import com.africinvest.erp.service.loan.ILoansPortionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoansPortionServiceImpl implements ILoansPortionService {


  private final LoanUtilsService loanUtilsService;

  @Override
  public List<LoanPortionDto> deleteLoanPortion(LoanSimulationVariationDto simulationDto) {
    return (simulationDto.getLoan().getType().equals(LoanType.BULLET))
        ? this.deleteCapitalizedInterestLoanPortion(simulationDto)
        : this.deleteRegularInterestLoanPortion(simulationDto);
  }

  private List<LoanPortionDto> deleteRegularInterestLoanPortion(
      LoanSimulationVariationDto simulationDto) {
    List<LoanPortionDto> portions = new ArrayList<>();
    if (simulationDto.getFirstPortionModifiedIndex() != 0) {
      for (int i = 0; i < simulationDto.getFirstPortionModifiedIndex(); i++) {
        portions.add(simulationDto.getPortions().get(i));
      }
    }
    LoanPortionDto previousPortion = null;
    LoanPortionDto portion;
    if (simulationDto.getFirstPortionModifiedIndex() == 0) {
      previousPortion = simulationDto.getPortions().get(0);
    }
    simulationDto.getPortions()
        .remove(simulationDto.getPortions().get(simulationDto.getFirstPortionModifiedIndex()));
    Calendar calendar = Calendar.getInstance();
    for (int i = simulationDto.getFirstPortionModifiedIndex();
         i < simulationDto.getPortions().size(); i++) {
      if (i != 0) {
        previousPortion = portions.get(i - 1);
      }
      portion = simulationDto.getPortions().get(i);
      calendar.setTime(previousPortion.getRepaymentDate());
      if (i != 0) {
        int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.MONTH,
            calendar.get(Calendar.MONTH) + simulationDto.getLoan().getPeriodicity());
        calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      }
      portion.setRepaymentDate(calendar.getTime());
      if (i != 0) {
        portion.setRestCapital(previousPortion.getRestCapital() - previousPortion.getPrincipal()
            + previousPortion.getInterestsCapitalization());
      } else {
        portion.setRestCapital(previousPortion.getRestCapital());
        portion.setPeriodCoeff(previousPortion.getPeriodCoeff());
      }
      double interests = (portion.getRestCapital() * portion.getInterestRate() * 0.01) / (12
          / portion.getPeriodCoeff());
      portion.setTotalInterests(interests);
      portion.setInterests((simulationDto.getLoan().isCapitalizedInterest()) ? 0.0 : interests);
      portion.setInterestsCapitalization(
          (simulationDto.getLoan().isCapitalizedInterest()) ? interests : 0.0);
      portion.setTotalRepayment(portion.getPrincipal() + portion.getInterests());
      if (i == simulationDto.getPortions().size() - 1 && simulationDto.getLoan()
          .isCapitalizedInterest()) {
        portion.setTotalRepayment(portion.getRestCapital() + portion.getInterestsCapitalization());
        portion.setInterests(portion.getTotalRepayment() - portion.getPrincipal());
        portion.setTotalInterests(portion.getInterests() + portion.getInterestsCapitalization());
      }
      loanUtilsService.updateLoanPortionLinkedReceivable(portion);
      portions.add(portion);
    }
    return portions;
  }

  private List<LoanPortionDto> deleteCapitalizedInterestLoanPortion(
      LoanSimulationVariationDto simulationDto) {
    List<LoanPortionDto> portions = new ArrayList<>();
    Double restCapital = simulationDto.getLoan().getAmount();
    if (simulationDto.getFirstPortionModifiedIndex() != 0) {
      for (int i = 0; i < simulationDto.getFirstPortionModifiedIndex(); i++) {
        portions.add(simulationDto.getPortions().get(i));
        restCapital -= simulationDto.getPortions().get(i).getPrincipal();
      }
    }
    LoanPortionDto previousPortion = null;
    LoanPortionDto portion;
    if (simulationDto.getFirstPortionModifiedIndex() == 0) {
      previousPortion = simulationDto.getPortions().get(0);
    }
    simulationDto.getPortions()
        .remove(simulationDto.getPortions().get(simulationDto.getFirstPortionModifiedIndex()));
    Calendar calendar = Calendar.getInstance();
    for (int i = simulationDto.getFirstPortionModifiedIndex();
         i < simulationDto.getPortions().size(); i++) {
      if (i != 0) {
        previousPortion = portions.get(i - 1);
      }
      portion = simulationDto.getPortions().get(i);
      calendar.setTime(previousPortion.getRepaymentDate());
      if (i != 0) {
        int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.MONTH,
            calendar.get(Calendar.MONTH) + simulationDto.getLoan().getPeriodicity());
        calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      }
      portion.setRepaymentDate(calendar.getTime());
      if (i == 0) {
        portion.setRestCapital(simulationDto.getLoan().getAmount());
      } else {
        if (!previousPortion.getPrincipal().equals(0.0)) {
          portion.setRestCapital(previousPortion.getRestCapital() - previousPortion.getPrincipal());
        } else {
          portion.setRestCapital(
              previousPortion.getRestCapital() + previousPortion.getInterestsCapitalization());
        }
      }
      if (!simulationDto.getLoan().isCapitalizedInterest()) {
        portion.setInterests((portion.getRestCapital() * portion.getInterestRate() * 0.01) / 12);
        portion.setInterestsCapitalization(0.0);
        portion.setTotalRepayment(portion.getPrincipal() + portion.getInterests());
      } else {
        portion.setInterestsCapitalization(
            (portion.getRestCapital() * simulationDto.getLoan().getRatePercentage() * 0.01) / 12);
        portion.setTotalRepayment(
            (i == simulationDto.getPortions().size() - 1) ? portion.getRestCapital()
                + portion.getInterestsCapitalization() : 0.0);
        portion.setInterests(
            (i == simulationDto.getPortions().size() - 1) ? portion.getTotalRepayment()
                - portion.getPrincipal() : 0.0);
      }
      portion.setTotalInterests(portion.getInterests() + portion.getInterestsCapitalization());
      loanUtilsService.updateLoanPortionLinkedReceivable(portion);
      portions.add(portion);
    }
    if (simulationDto.getFirstPortionModifiedIndex() == simulationDto.getPortions().size()) {
      LoanPortionDto lastPortion = simulationDto.getPortions()
          .get(simulationDto.getPortions().size() - 1);
      lastPortion.setPrincipal(restCapital);
      lastPortion.setTotalRepayment(lastPortion.getRestCapital() + lastPortion.getInterests());
      lastPortion.setInterests(lastPortion.getTotalRepayment() - lastPortion.getPrincipal());
      lastPortion.setTotalInterests(
          lastPortion.getInterests() + lastPortion.getInterestsCapitalization());
      loanUtilsService.updateLoanPortionLinkedReceivable(lastPortion);
      portions.set(portions.size() - 1, lastPortion);
    }
    return portions;
  }

  @Override
  public List<LoanPortionDto> addLoanPortion(LoanSimulationVariationDto simulationDto) {
    return (simulationDto.getLoan().getType().equals(LoanType.BULLET))
        ? this.addCapitalizedInterestLoanPortion(simulationDto)
        : this.addRegularInterestLoanPortion(simulationDto);

  }

  private List<LoanPortionDto> addCapitalizedInterestLoanPortion(
      LoanSimulationVariationDto simulationDto) {
    Double restCapital = simulationDto.getLoan().getAmount();
    for (LoanPortionDto portion : simulationDto.getPortions()) {
      restCapital -= portion.getPrincipal();
    }

    LoanPortionDto lastPortion = simulationDto.getPortions()
        .get(simulationDto.getPortions().size() - 1);
    Calendar calendar = Calendar.getInstance();
    LoanPortionDto portion = new LoanPortionDto();
    calendar.setTime(lastPortion.getRepaymentDate());
    int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
    calendar.set(Calendar.MONTH,
        calendar.get(Calendar.MONTH) + simulationDto.getLoan().getPeriodicity());
    calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
    portion.setRepaymentDate(calendar.getTime());
    if (Double.compare(restCapital, 0.0) <= 0) {
      portion.setPrincipal(lastPortion.getPrincipal());
      portion.setRestCapital(
          lastPortion.getRestCapital() + lastPortion.getInterestsCapitalization());
      lastPortion.setPrincipal(0.0);
    } else {
      portion.setPrincipal(restCapital);
      portion.setRestCapital((lastPortion.getPrincipal() != 0.0) ? lastPortion.getRestCapital()
          - lastPortion.getPrincipal()
          : lastPortion.getRestCapital() + lastPortion.getInterestsCapitalization());

    }
    portion.setInterestRate(simulationDto.getLoan().getRatePercentage());
    lastPortion.setInterests(0.0);
    lastPortion.setTotalRepayment(0.0);
    portion.setInterestsCapitalization(
        (portion.getRestCapital() * portion.getInterestRate() * 0.01) / 12);
    portion.setTotalRepayment(portion.getRestCapital() + portion.getInterestsCapitalization());
    portion.setInterests(portion.getTotalRepayment() - portion.getPrincipal());
    if (!simulationDto.getLoan().isCapitalizedInterest()) {
      lastPortion.setInterests(
          (lastPortion.getRestCapital() * lastPortion.getInterestRate() * 0.01) / 12);
      lastPortion.setTotalRepayment(lastPortion.getPrincipal() + lastPortion.getInterests());
      portion.setInterests(
          (portion.getRestCapital() * simulationDto.getLoan().getRatePercentage() * 0.01) / 12);
      portion.setInterestsCapitalization(0.0);
      portion.setTotalRepayment(portion.getPrincipal() + portion.getInterests());
    }
    lastPortion.setTotalInterests(
        lastPortion.getInterests() + lastPortion.getInterestsCapitalization());
    portion.setTotalInterests(portion.getInterests() + portion.getInterestsCapitalization());
    simulationDto.getPortions().set(simulationDto.getPortions().size() - 1, lastPortion);
    simulationDto.getPortions().add(portion);
    return simulationDto.getPortions();
  }

  private List<LoanPortionDto> addRegularInterestLoanPortion(
      LoanSimulationVariationDto simulationDto) {
    LoanPortionDto lastPortion = simulationDto.getPortions()
        .get(simulationDto.getPortions().size() - 1);
    if (simulationDto.getLoan().isCapitalizedInterest()) {
      lastPortion.setInterests(0.0);
      lastPortion.setTotalRepayment(lastPortion.getPrincipal() + lastPortion.getInterests());
      simulationDto.getPortions().set(simulationDto.getPortions().size() - 1, lastPortion);
    }
    Calendar calendar = Calendar.getInstance();
    LoanPortionDto portion = new LoanPortionDto();
    calendar.setTime(lastPortion.getRepaymentDate());
    int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
    calendar.set(Calendar.MONTH,
        calendar.get(Calendar.MONTH) + simulationDto.getLoan().getPeriodicity());
    calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
    portion.setRepaymentDate(calendar.getTime());
    double restCap = lastPortion.getRestCapital() - lastPortion.getPrincipal()
        + lastPortion.getInterestsCapitalization();
    portion.setRestCapital((Double.compare(restCap, 0.0) < 0) ? 0 : restCap);
    portion.setPeriodCoeff(lastPortion.getPeriodCoeff());
    portion.setPrincipal(0.0);
    portion.setInterestRate(simulationDto.getLoan().getRatePercentage());
    double interests = (portion.getRestCapital() * portion.getInterestRate() * 0.01) / (12
        / lastPortion.getPeriodCoeff());
    portion.setTotalInterests(interests);
    portion.setInterests(simulationDto.getLoan().isCapitalizedInterest() ? 0.0 : interests);
    portion.setInterestsCapitalization(
        simulationDto.getLoan().isCapitalizedInterest() ? interests : 0.0);
    portion.setTotalRepayment(portion.getPrincipal() + portion.getInterests());
    if (simulationDto.getLoan().isCapitalizedInterest()) {
      portion.setTotalRepayment(portion.getRestCapital() + portion.getInterestsCapitalization());
      portion.setInterests(portion.getTotalRepayment() - portion.getPrincipal());
      portion.setTotalInterests(portion.getInterests() + portion.getInterestsCapitalization());
    }
    simulationDto.getPortions().add(portion);
    return simulationDto.getPortions();
  }

}
