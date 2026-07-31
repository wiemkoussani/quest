package com.africinvest.erp.service.impl.loan;

import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import com.africinvest.erp.service.loan.IBulletLoansSimulationService;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class BulletLoansSimulationServiceImpl implements IBulletLoansSimulationService {

  private final LoanUtilsService loanUtilsService;

  @Override
  public List<LoanPortionDto> simulateCapitalizedInterestLoan(
      LoanSimulationVariationDto simulationDto) {
    List<LoanPortionDto> portions = new ArrayList<>();

    if (simulationDto.getFirstPortionModifiedIndex() != 0) {
      for (int i = 0; i < simulationDto.getFirstPortionModifiedIndex(); i++) {
        portions.add(simulationDto.getPortions().get(i));
      }
    }
    LoanPortionDto modifiedPortion = simulationDto.getPortions()
        .get(simulationDto.getFirstPortionModifiedIndex());
    modifiedPortion = updateModifiedPortion(simulationDto, modifiedPortion);
    portions.add(modifiedPortion);
    Integer ind = simulationDto.getFirstPortionModifiedIndex() + 1;
    LoanPortionDto previousPortion;
    LoanPortionDto portion;
    Calendar calendar = Calendar.getInstance();
    while (ind < (simulationDto.getPortions().size())) {
      previousPortion = simulationDto.getPortions().get(ind - 1);
      portion = simulationDto.getPortions().get(ind);
      if (!previousPortion.getPrincipal().equals(0.0)) {
        portion.setRestCapital(previousPortion.getRestCapital() - previousPortion.getPrincipal()
            + previousPortion.getInterestsCapitalization());

      } else {
        portion.setRestCapital(
            previousPortion.getRestCapital() + previousPortion.getInterestsCapitalization());
      }
      calendar.setTime(previousPortion.getRepaymentDate());
      int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
      calendar.set(Calendar.MONTH,
          calendar.get(Calendar.MONTH) + simulationDto.getLoan().getPeriodicity());
      calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      portion.setRepaymentDate(calendar.getTime());
      if (simulationDto.getLoan().isCapitalizedInterest()) {
        portion.setInterestsCapitalization(
            (portion.getRestCapital() * portion.getInterestRate() * 0.01) / 12);
        portion.setTotalRepayment(
            (ind == simulationDto.getPortions().size() - 1) ? portion.getRestCapital()
                + portion.getInterestsCapitalization() : 0.0);
        portion.setInterests(
            (ind == simulationDto.getPortions().size() - 1) ? portion.getTotalRepayment()
                - portion.getPrincipal() : 0.0);
        portion.setTotalInterests(
            (ind == simulationDto.getPortions().size() - 1) ? portion.getInterests()
                + portion.getInterestsCapitalization()
                : (portion.getRestCapital() * portion.getInterestRate() * 0.01) / 12);
      } else {
        portion.setInterests((portion.getRestCapital() * portion.getInterestRate() * 0.01) / 12);
        portion.setInterestsCapitalization(0.0);
        portion.setTotalRepayment(portion.getPrincipal() + portion.getInterests());
        portion.setTotalInterests(
            (portion.getRestCapital() * portion.getInterestRate() * 0.01) / 12);
      }
      loanUtilsService.updateLoanPortionLinkedReceivable(portion);
      portions.add(portion);
      ind++;
    }
    return portions;
  }

  public LoanPortionDto updateModifiedPortion(LoanSimulationVariationDto simulationDto, LoanPortionDto modifiedPortion) {
    double modifiedTotalInterests =
        (modifiedPortion.getRestCapital() * modifiedPortion.getInterestRate() * 0.01) / 12;
    if (Double.compare(modifiedTotalInterests, modifiedPortion.getTotalInterests()) != 0) {
      modifiedPortion.setInterests((simulationDto.getLoan().isCapitalizedInterest()) ? 0.0
          : (modifiedPortion.getRestCapital() * modifiedPortion.getInterestRate() * 0.01) / 12);
      modifiedPortion.setInterestsCapitalization((simulationDto.getLoan().isCapitalizedInterest()) ?
          (modifiedPortion.getRestCapital() * modifiedPortion.getInterestRate() * 0.01) / 12 : 0.0);
      modifiedPortion.setTotalInterests(modifiedTotalInterests);
    }
    modifiedPortion.setTotalRepayment(
        modifiedPortion.getPrincipal() + modifiedPortion.getInterests());
    if (simulationDto.getFirstPortionModifiedIndex() == simulationDto.getPortions().size() - 1
        && simulationDto.getLoan().isCapitalizedInterest()) {
      modifiedPortion.setTotalRepayment(
          modifiedPortion.getRestCapital() + modifiedPortion.getInterestsCapitalization());
      modifiedPortion.setInterests(
          modifiedPortion.getTotalRepayment() - modifiedPortion.getPrincipal());
      modifiedPortion.setTotalInterests(
          modifiedPortion.getInterests() + modifiedPortion.getInterestsCapitalization());
    }
    loanUtilsService.updateLoanPortionLinkedReceivable(modifiedPortion);
    return modifiedPortion;
  }

  @Override
  public List<LoanPortionDto> simulateLoanWithCapitalizedInterests(LoanDto loanDto) {
    int nbOfPortions = (int) Math.round(loanDto.getDuration() / loanDto.getPeriodicity());
    List<LoanPortionDto> portions = new ArrayList<>(nbOfPortions);
    LoanPortionDto portionDto;
    Calendar calendar = Calendar.getInstance();
    LoanPortionDto previousPortion = null;
    for (int i = 0; i < nbOfPortions; i++) {
      if (i != 0) {
        previousPortion = portions.get(i - 1);
      }
      portionDto = new LoanPortionDto();
      calendar.setTime((i == 0) ? loanDto.getFirstPayDate() : previousPortion.getRepaymentDate());
      if (i != 0) {
        int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) + loanDto.getPeriodicity());
        calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      }
      portionDto.setRepaymentDate(calendar.getTime());
      portionDto.setRestCapital((i == 0) ? loanDto.getAmount()
          : previousPortion.getRestCapital() + previousPortion.getInterestsCapitalization());
      portionDto.setPrincipal((i == nbOfPortions - 1) ? loanDto.getAmount() : 0.0);
      portionDto.setInterestRate(loanDto.getRatePercentage());
      if (i != 0) {
        portionDto.setPeriodCoeff(Double.valueOf(loanDto.getPeriodicity()));
      } else {
        calendar.setTime(portionDto.getRepaymentDate());
        Calendar signCalendar = Calendar.getInstance();
        signCalendar.setTime(loanDto.getSignatureDate());
        if (calendar.get(Calendar.DAY_OF_MONTH) == signCalendar.get(Calendar.DAY_OF_MONTH)) {
          int yearDifference = calendar.get(Calendar.YEAR) - signCalendar.get(Calendar.YEAR);
          double monthDiff =
              (yearDifference * 12 + calendar.get(Calendar.MONTH)) - signCalendar.get(
                  Calendar.MONTH);
          portionDto.setPeriodCoeff(monthDiff);
        } else {
          calendar.add(Calendar.MONTH, loanDto.getPeriodicity());
          long PreviousDiffInMillies = Math.abs(
              portionDto.getRepaymentDate().getTime() - loanDto.getSignatureDate().getTime());
          long previousDiff = TimeUnit.DAYS.convert(PreviousDiffInMillies, TimeUnit.MILLISECONDS);
          long NextDiffInMillies = Math.abs(
              calendar.getTime().getTime() - portionDto.getRepaymentDate().getTime());
          long nextDiff = TimeUnit.DAYS.convert(NextDiffInMillies, TimeUnit.MILLISECONDS);
          double coeff = ((double) previousDiff / nextDiff) * loanDto.getPeriodicity();
          portionDto.setPeriodCoeff(coeff);
        }
      }
      double interests = (portionDto.getRestCapital() * loanDto.getRatePercentage() * 0.01) / (12
          / portionDto.getPeriodCoeff());
      portionDto.setTotalInterests(interests);
      portionDto.setInterestsCapitalization(interests);
      portionDto.setTotalRepayment((i == nbOfPortions - 1) ? portionDto.getRestCapital()
          + portionDto.getInterestsCapitalization() : 0.0);
      portionDto.setInterests(
          (i == nbOfPortions - 1) ? portionDto.getTotalRepayment() - portionDto.getPrincipal()
              : 0.0);
      if (!loanDto.isCapitalizedInterest()) {
        portionDto.setInterests(interests);
        portionDto.setInterestsCapitalization(0.0);
        portionDto.setTotalRepayment(portionDto.getPrincipal() + portionDto.getInterests());
      }
      portions.add(portionDto);
    }
    return portions;
  }


}
