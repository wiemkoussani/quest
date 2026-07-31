package com.africinvest.utils;

import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.utils.constants.RegexConstants;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class IdentifierComparator implements Comparator<String> {

  private static final String AT_ENTRY = "At Entry";
  private static final String AT_EXIT = "At Exit";

  private final OrderedParameterRepository orderedParameterRepository;

  public IdentifierComparator(OrderedParameterRepository orderedParameterRepository) {
    this.orderedParameterRepository = orderedParameterRepository;
  }

  @Override
  public int compare(String firstIdentifier, String secondIdentifier) {
    if ((firstIdentifier == null || secondIdentifier == null) || firstIdentifier.equals(secondIdentifier)) {
      return 0;
    } else {
      if (firstIdentifier.equals(AT_ENTRY) || secondIdentifier.equals(AT_ENTRY)) {
        return (firstIdentifier.equals(AT_ENTRY)) ? 1 : -1;
      } else if (firstIdentifier.equals(AT_EXIT) || secondIdentifier.equals(AT_EXIT)) {
        return (firstIdentifier.equals(AT_EXIT)) ? -1 : 1;
      } else {
        Fragments firstFragments = generateFragmentsFromIdentifier(firstIdentifier);
        Fragments secondFragments = generateFragmentsFromIdentifier(secondIdentifier);
        if (firstFragments.getYear() == null && secondFragments.getYear() == null) {
          return 0;
        }
        if (firstFragments.getYear() == null) {
          return 1;
        }
        if (secondFragments.getYear() == null) {
          return -1;
        }
        return compareFragments(firstFragments, secondFragments);
      }
    }
  }

  private int compareFragments(Fragments firstFragments, Fragments secondFragments) {
    if (firstFragments.getYear() < secondFragments.getYear()) {
      return -1;
    } else if (firstFragments.getYear() > secondFragments.getYear()) {
      return 1;
    }
    if (firstFragments.getYear().equals(secondFragments.getYear()) && "yearly".equals(
        firstFragments.getType())) {
      if (firstFragments.getScenario() == null || secondFragments.getScenario() == null) {
        return -1;
      }
      if ("yearly".equals(secondFragments.getType())) {
        if (firstFragments.getType().equals(secondFragments.getType())
            && (!"calendar".equals(firstFragments.getType())
            || !"calendar".equals(secondFragments.getType()))) {
          OrderedParameter firstScenario = orderedParameterRepository.findScenariosByCodeSearch(
              firstFragments.getScenario(), ParameterTypeEnum.DELIVERABLE_SCENARIO).get(0);
          OrderedParameter secondScenario = orderedParameterRepository.findScenariosByCodeSearch(
              secondFragments.getScenario(), ParameterTypeEnum.DELIVERABLE_SCENARIO).get(0);
          return -1 * Integer.compare(firstScenario.getRank(), secondScenario.getRank());
        }
      }
      return -1;
    }
    if (firstFragments.getYear().equals(secondFragments.getYear()) && "yearly".equals(
        secondFragments.getType())) {
      if (firstFragments.getType().equals("yearly")) {
        if (firstFragments.getScenario() == null || secondFragments.getScenario() == null) {
          return -1;
        }
        if (firstFragments.getType().equals(secondFragments.getType())
            && (firstFragments.getType() != "calendar"
            || secondFragments.getType() != "calendar")) {
          OrderedParameter firstScenario = orderedParameterRepository.findScenariosByCodeSearch(
              firstFragments.getScenario(), ParameterTypeEnum.DELIVERABLE_SCENARIO).get(0);
          OrderedParameter secondScenario = orderedParameterRepository.findScenariosByCodeSearch(
              secondFragments.getScenario(), ParameterTypeEnum.DELIVERABLE_SCENARIO).get(0);

          return -1 * Integer.valueOf(firstScenario.getRank())
              .compareTo(Integer.valueOf(secondScenario.getRank()));
        }
      }
      return 1;
    }
    if (firstFragments.getYear().equals(secondFragments.getYear())
        && secondFragments.getType() == "yearly") {
      return 1;
    }

    if (firstFragments.getYear().equals(secondFragments.getYear())
        && firstFragments.getType() == "yearly"
        && (secondFragments.getType() == "halfYearly" && secondFragments.getMonths()
        .contains(12))) {
      return -1;
    }
    if (secondFragments.getYear().equals(firstFragments.getYear())
        && secondFragments.getType() == "yearly"
        && (firstFragments.getType() == "halfYearly" && firstFragments.getMonths().contains(12))) {
      return 1;
    }
    if (firstFragments.getYear().equals(secondFragments.getYear())
        && firstFragments.getType() == "yearly"
        && (secondFragments.getType() == "quarter" && secondFragments.getMonths().contains(12))) {
      return -1;
    }
    if (firstFragments.getYear().equals(secondFragments.getYear())
        && secondFragments.getType() == "yearly"
        && (firstFragments.getType() == "quarter" && firstFragments.getMonths().contains(12))) {
      return 1;
    }
    if (firstFragments.getYear().equals(secondFragments.getYear())
        && (secondFragments.getType() == "halfYearly" && secondFragments.getMonths().contains(12))
        && (firstFragments.getType() == "quarter" && firstFragments.getMonths().contains(12))) {
      return 1;
    }
    if (firstFragments.getYear().equals(secondFragments.getYear())
        && (firstFragments.getType() == "halfYearly" && firstFragments.getMonths().contains(12))
        && (secondFragments.getType() == "quarter" && secondFragments.getMonths().contains(12))) {
      return -1;
    }

    if (!firstFragments.getYear().equals(secondFragments.getYear())) {
      return -1 * firstFragments.getYear().compareTo(secondFragments.getYear());
    } else {
      boolean equal = false;
      for (Integer elt : firstFragments.getMonths()) {
        if (secondFragments.getMonths().contains(elt)) {
          equal = true;
          break;
        }
      }
      if (!equal) {
        if (firstFragments.getMonths().size() > 1 && secondFragments.getMonths().size() > 1) {
          return (firstFragments.getMonths().get(0) < secondFragments.getMonths().get(0)) ? -1 : 1;
        } else {

          return (firstFragments.getMonths().get(firstFragments.getMonths().size() - 1)
              < secondFragments
              .getMonths().get(secondFragments.getMonths().size() - 1)) ? -1 : 1;
        }

      } else {

        if (firstFragments.getMonths().size() > secondFragments.getMonths().size()) {
          return -1;
        }
        if (secondFragments.getMonths().size() > firstFragments.getMonths().size()) {
          return 1;
        }

        if (firstFragments.getMonths().get(firstFragments.getMonths().size() - 1)
            == secondFragments.getMonths()
            .get(secondFragments.getMonths().size() - 1)) {

          if (firstFragments.getType() == "halfYearly"
              || secondFragments.getType() == "halfYearly") {
            if (firstFragments.getType() == "quarter"
                && secondFragments.getType() == "halfYearly") {
              return 1;
            }
            if (firstFragments.getType() == "halfYearly"
                && secondFragments.getType() == "quarter") {
              return -1;
            }
            if (firstFragments.getType() == "month" && secondFragments.getType() == "halfYearly") {
              return 1;
            }
            if (firstFragments.getType() == "halfYearly" && secondFragments.getType() == "month") {
              return -1;
            }
            if (firstFragments.getType() == "calendar"
                && secondFragments.getType() == "halfYearly") {
              return 1;
            }
            if (firstFragments.getType() == "halfYearly"
                && secondFragments.getType() == "calendar") {
              return -1;
            }
          }

          if (firstFragments.getType() == "quarter" || secondFragments.getType() == "quarter") {
            if (firstFragments.getType() == "quarter" && secondFragments.getType() == "month") {
              return -1;
            }
            if (firstFragments.getType() == "month" && secondFragments.getType() == "quarter") {
              return 1;
            }
            if (firstFragments.getType() == "quarter" && secondFragments.getType() == "calendar") {
              return -1;
            }
            if (firstFragments.getType() == "calendar" && secondFragments.getType() == "quarter") {
              return 1;
            }
          }
          if (firstFragments.getType() == "month" || secondFragments.getType() == "month") {
            if (firstFragments.getType() == "month" && secondFragments.getType() == "calendar") {
              return -1;
            }
            if (firstFragments.getType() == "calendar" && secondFragments.getType() == "month") {
              return 1;
            }
          }

          if (((firstFragments.getType() != null && secondFragments.getType() != null) && firstFragments.getType()
              .equals(secondFragments.getType()))
              && (firstFragments.getType() != "calendar"
              || secondFragments.getType() != "calendar")) {
            if (firstFragments.getScenario() == null || secondFragments.getScenario() == null) {
              return -1;
            }
            OrderedParameter firstScenario = orderedParameterRepository.findScenariosByCodeSearch(
                firstFragments.getScenario(), ParameterTypeEnum.DELIVERABLE_SCENARIO).get(0);
            OrderedParameter secondScenario = orderedParameterRepository.findScenariosByCodeSearch(
                secondFragments.getScenario(), ParameterTypeEnum.DELIVERABLE_SCENARIO).get(0);

            return -1 * Integer.valueOf(firstScenario.getRank())
                .compareTo(Integer.valueOf(secondScenario.getRank()));
          }

        }

        if (firstFragments.getDay() != null && secondFragments.getDay() != null) {
          if (!firstFragments.getDay().equals(secondFragments.getDay())) {
            return -1 * firstFragments.getDay().compareTo(secondFragments.getDay());
          }
        }
      }
    }
    if (firstFragments.getScenario() == null || secondFragments.getScenario() == null) {
      return -1;
    }
    OrderedParameter firstScenario = orderedParameterRepository
        .findScenariosByCodeSearch(firstFragments.getScenario(),
            ParameterTypeEnum.DELIVERABLE_SCENARIO).get(0);
    OrderedParameter secondScenario = orderedParameterRepository
        .findScenariosByCodeSearch(secondFragments.getScenario(),
            ParameterTypeEnum.DELIVERABLE_SCENARIO)
        .get(0);

    return -1 * Integer.valueOf(firstScenario.getRank())
        .compareTo(Integer.valueOf(secondScenario.getRank()));
  }

  private void setMonthsAndType(String periodPart, Fragments fragments) {
    if (periodPart.toLowerCase().contains("m")) {
      if (periodPart.toLowerCase().indexOf("m") == 2) { // like 10M, 11M, 12M
        fragments.getMonths().add(Integer.valueOf(periodPart.substring(0, 2)));
      } else {
        fragments.getMonths().add(Integer.valueOf(periodPart.substring(0, 1)));
      }
      fragments.setType("month");
    } else if (periodPart.toLowerCase().contains("q")) {
      Integer nbOfQuarter = Integer.valueOf(periodPart.substring(0, 1));
      for (int i = (3 * nbOfQuarter - 2); i <= (3 * nbOfQuarter); i++) {
        fragments.getMonths().add(i);
      }
      fragments.setType("quarter");
    } else if (periodPart.toLowerCase().contains("h")) {
      Integer nbOfHalf = Integer.valueOf(periodPart.substring(0, 1));
      for (int i = (6 * nbOfHalf - 5); i <= (6 * nbOfHalf); i++) {
        fragments.getMonths().add(i);
      }
      fragments.setType("halfYearly");
    } else if (periodPart.toLowerCase().contains("y")) {
      for (int i = 1; i <= 12; i++) {
        fragments.getMonths().add(i);
      }
      fragments.setType("yearly");
    } else {
      for (int i = 1; i <= 12; i++) {
        fragments.getMonths().add(i);
      }
      fragments.setType("yearly");
    }
  }

  private Fragments generateFragmentsFromIdentifier(String identifier) {
    Fragments fragments = new Fragments();
    String[] parts = identifier.split(RegexConstants.DOT_SPLIT);
    boolean isDate = identifier.contains("/");
    if (isDate) {
      int dateIndex = getDateIndex(parts);
      String[] dateParts = parts[dateIndex].split("/");
      fragments.setDay(Integer.valueOf(dateParts[0]));
      fragments.getMonths().add(Integer.valueOf(dateParts[1]));
      fragments.setYear(Integer.valueOf(dateParts[2]));
    } else {
      // isPeriod
      if (parts.length <= 2 || (parts.length == 3 && ("FY".equals(parts[0]) || "CY".equals(
          parts[0]))
          && parts[1].length() == 4)) {
        int yearIndex = (parts[0].length() == 4) ? 0 : 1;
        fragments.setYear(Integer.valueOf(parts[yearIndex]));
        setMonthsAndType(parts[0], fragments);
        int scenarioIndex = (parts[0].length() == 4) ? (parts.length == 1) ? -1 : 1
            : (parts.length == 3) ? 2 : -1;
        if (scenarioIndex != -1) {
          fragments.setScenario(parts[scenarioIndex]);
        }
      } else if (parts.length == 3 && parts[2].length() < 4) {
        fragments.setYear(Integer.valueOf(parts[1]));
        setMonthsAndType(parts[0], fragments);
        fragments.setScenario(parts[2]);
        if (fragments.getType() == null) {
          fragments.setType("calendar");
        }
      } else {
        fragments.setYear(Integer.valueOf(parts[getYearIndex(parts)]));
        setMonthsAndType(parts[getYearIndex(parts) - 1], fragments);
        int scenarioIndex = getYearIndex(parts) + 1;
        if (scenarioIndex < parts.length) {
          fragments.setScenario(parts[scenarioIndex]);
        }
      }
    }
    return fragments;
  }

  private int getDateIndex(String[] parts) {
    if (parts.length == 3) {
      return 1;
    } else if (parts.length == 1) {
      return 0;
    } else if (parts.length == 2) {
      if (parts[0].contains("/")) {
        return 0;
      } else {
        return 1;
      }
    } else {
      return -1;
    }
  }

  public int getYearIndex(String[] parts) {
    for (int i = 0; i < parts.length; i++) {
      if (isYear(parts[i])) {
        return i;
      }
    }
    return -1;
  }

  private boolean isYear(String item) {
    return item.matches("\\d{4}");
  }

  private class Fragments {

    private Integer day;
    private List<Integer> months;
    private Integer year;
    private String scenario;
    private String type;

    public Fragments() {
      this.months = new ArrayList<>();
    }

    public Integer getDay() {
      return day;
    }

    public void setDay(Integer day) {
      this.day = day;
    }

    public List<Integer> getMonths() {
      return months;
    }

    public void setMonths(List<Integer> months) {
      this.months = months;
    }

    public Integer getYear() {
      return year;
    }

    public void setYear(Integer year) {
      this.year = year;
    }

    public String getScenario() {
      return scenario;
    }

    public void setScenario(String scenario) {
      this.scenario = scenario;
    }

    public String getType() {
      return type;
    }

    public void setType(String type) {
      this.type = type;
    }
  }
}
