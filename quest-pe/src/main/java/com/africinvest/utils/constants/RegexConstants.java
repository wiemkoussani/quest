package com.africinvest.utils.constants;

public final class RegexConstants {

  private RegexConstants() {
  }

  public static final String CONTAINS_UPPERCASE = ".*[A-Z].*";

  public static final String CONTAINS_LOWERCASE = ".*[a-z].*";

  public static final String CONTAINS_NUMBER = ".*[0-9].*";

  public static final String ONLY_ALPHANUMERIC_AND_SPACE = "[a-zA-Z0-9 ]*";

  public static final String EMAIL = "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$";

  public static final String JDBC_URL = "jdbc:[^:]+://([^:/?#]+)(?::(\\d+))?/([^?]+)(?:\\?(.*))?";

  public static final String METHOD_SIGNATURE = "^(\\w+)(\\()(\\w+(?:\\W+\\w+)*)(\\)).*";

  public static final String TEMPLATE_VARIABLE_PATTERN = "\\{\\{(.+?)\\}\\}";

  public static final String NEWLINE = "\n";

  public static final String EMPTY = "";

  public static final String EMAIL_DELIMITER = " and ";

  public static final String METRIC_KEY_SANITIZATION_PATTERN = "[^A-Za-z_]+";

  public static final String DOT_SPLIT = "\\.";

  public static final String USERNAME_PATTERN = "^[a-zA-Z0-9._@-]+$";

  public static final String KEY_VALUE_DELIMITER = ":";

  public static final String COMMA_WITH_OPTIONAL_WHITESPACE = ",\\s*";

  public static final String TEXT_IN_PARENTHESES = "\\([^()]*\\)";

  public static final String NON_ALPHANUMERIC = "[^a-zA-Z0-9]";

}
