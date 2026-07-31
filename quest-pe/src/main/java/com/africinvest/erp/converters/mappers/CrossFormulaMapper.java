package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.enumerations.MonthEnum;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, componentModel = "spring")

public interface CrossFormulaMapper {


  default String quarterToMonth(String quarter) {
    if (quarter != null) {
      switch (quarter) {
        case "1Q":
          return monthEnumToString(MonthEnum.MARCH);
        case "2Q":
          return monthEnumToString(MonthEnum.JUNE);
        case "3Q":
          return monthEnumToString(MonthEnum.SEPTEMBER);
        case "4Q":
          return monthEnumToString(MonthEnum.DECEMBER);
        default: {
          System.out.println("Unexisting quarter :" + quarter);
          break;
        }
      }
    }
    return null;
  }

  default String monthToQuarter(MonthEnum monthEnum) {
    String month = monthEnumToString((monthEnum));
    return stringMonthToQuarter(month);
  }

  default String monthToQuarter(String month) {
    return stringMonthToQuarter(month);
  }

  private String stringMonthToQuarter(String month) {
    if (month != null) {
      switch (month) {
        case "January":
        case "February":
        case "March":
          return "1Q";
        case "April":
        case "May":
        case "June":
          return "2Q";
        case "July":
        case "August":
        case "September":
          return "3Q";
        case "October":
        case "November":
        case "December":
          return "4Q";
        default: {
          System.out.println("Unexisting month value :" + month);
          break;
        }
      }
    }
    return null;
  }

  private String monthEnumToString(MonthEnum monthEnum) {
    return monthEnum.toString().substring(0, 1).toUpperCase() + monthEnum.toString().substring(1)
        .toLowerCase();
  }

  private String formatMonthValue(String value) {
    return value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
  }

  default String dateToMonth(MetricTemplateInstance client) {
    Date date = client.getDate();
    LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    int month = localDate.getMonthValue();
    return monthEnumToString(MonthEnum.values()[month - 1]);
  }

  default String quarterToHalfYear(String quarter) {
    if (quarter != null) {
      switch (quarter) {
        case "1Q":
        case "2Q":
          return "1H";
        case "3Q":
        case "4Q":
          return "2H";
        default: {
          System.out.println("Unsupported quarter :" + quarter);
          break;
        }
      }
    }
    return null;
  }

  default int quarterToInt(String quarter) {
    if (quarter != null) {
      switch (quarter) {
        case "1Q":
          return 0;
        case "2Q":
          return 1;
        case "3Q":
          return 2;
        case "4Q":
          return 3;
        default: {
          System.out.println("Unsupported quarter :" + quarter);
          break;
        }
      }
    }
    return -1;
  }

  default String intToQuarter(int quarter) {
    return switch (quarter) {
      case 0 -> "1Q";
      case 1 -> "2Q";
      case 2 -> "3Q";
      case 3 -> "4Q";
      default -> null;
    };
  }

  default int halfYearToInt(String halfYear) {
    if (halfYear != null) {
      return switch (halfYear) {
        case "1H" -> 0;
        case "2H" -> 1;
        default -> -1;
      };
    }
    return -1;
  }

  default String intToHalfYear(int halfYear) {
    return switch (halfYear) {
      case 0 -> "1H";
      case 1 -> "2H";
      default -> null;
    };
  }
}
