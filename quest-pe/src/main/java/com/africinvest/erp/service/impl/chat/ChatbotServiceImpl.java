package com.africinvest.erp.service.impl.chat;

import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.chat.IChatbotService;
import com.africinvest.utils.prompt.OpenAiPrompt;
import com.africinvest.utils.constants.RegexConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatbotServiceImpl implements IChatbotService {

  private final IAiChatService<OpenAiTextRequestDto> openAiApiService;
  private final JdbcTemplate jdbcTemplate;


  public ChatbotServiceImpl(IAiChatService<OpenAiTextRequestDto> openAiApiService, JdbcTemplate jdbcTemplate) {
    this.openAiApiService = openAiApiService;
    this.jdbcTemplate = jdbcTemplate;
  }

  private String getTablesNamesList() {
    String sqlQuery = "SELECT table_name FROM information_schema.tables " +
        "WHERE table_schema = 'quest_si' " +
        "AND RIGHT(table_name, 3) != 'AUD'" +
        "AND table_rows > 0 " +
        "AND table_name NOT LIKE '%FundRaising_Copy%'";
//        +
//        "AND table_name NOT LIKE '%Sharehold%'";
    List<String> tableNames = jdbcTemplate.queryForList(sqlQuery, String.class);
    return String.join(", ", tableNames);
  }

  private String predictTables(String userQuestion) throws JsonProcessingException {
    String tablesListWithoutAud = getTablesNamesList();
    String systemPrompt = OpenAiPrompt.chatbotPredictTablesSystemPrompt.formatted(tablesListWithoutAud);
    String userPrompt = "User question: " + userQuestion;
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    String response = openAiApiService.sendRequest(request);
    System.out.println("predictTables function:");
    System.out.println(response);
    // Adapt predicted tables to match the actual table names' cases
    List<String> actualTableNames = Arrays.asList(tablesListWithoutAud.split(RegexConstants.COMMA_WITH_OPTIONAL_WHITESPACE));
    Map<String, String> tableNameMap = actualTableNames.stream()
        .collect(Collectors.toMap(String::toLowerCase, Function.identity()));

    String adaptedResponse = Arrays.stream(response.split(RegexConstants.COMMA_WITH_OPTIONAL_WHITESPACE))
        .map(predictedTable -> tableNameMap.getOrDefault(predictedTable.trim().toLowerCase(), predictedTable))
        .collect(Collectors.joining(", "));

//    return adaptedResponse.concat(", AfricinvestEntitySummary");
    return adaptedResponse;
  }


  private String extractPredictedTablesDescription(String predictedTables) throws SQLException, JsonProcessingException {
    String[] predictedTablesList = predictedTables.split(",");
    for (int i = 0; i < predictedTablesList.length; i++) {
      predictedTablesList[i] = predictedTablesList[i].trim();
    }
    Map<String, String[]> tableDescriptions = new HashMap<>();

//    DatabaseMetaData metaData = jdbcTemplate.getDataSource().getConnection().getMetaData();
    DatabaseMetaData metaData = DataSourceUtils.getConnection(jdbcTemplate.getDataSource()).getMetaData();
    for (String tableName : predictedTablesList) {
      ResultSet columnsResultSet = metaData.getColumns(null, null, tableName, null);
      String[] columns = extractColumns(columnsResultSet);
      tableDescriptions.put(tableName, columns);
      columnsResultSet.close();
    }

    return new ObjectMapper().writeValueAsString(tableDescriptions);
  }

  private String[] extractColumns(ResultSet columnsResultSet) throws SQLException {
    List<String> columns = new ArrayList<>();
    while (columnsResultSet.next()) {
      String columnName = columnsResultSet.getString("COLUMN_NAME");
      columns.add(columnName);
    }
    return columns.toArray(new String[0]);
  }

  private String predictQuery(String tmpDb, String userQuestion) throws JsonProcessingException {
    String systemPrompt = OpenAiPrompt.chatbotPredictQuerySystemPrompt.formatted(tmpDb);
    String userPrompt = "User question: " + userQuestion;
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    String response = openAiApiService.sendRequest(request);
    if (response.startsWith("```") || response.endsWith("```")) {
      response = response.replace("`", "");
      response = response.replace("sql", "");
    }

    return response.replace("\n", " ");
  }

  private String executeQuery(String sqlQuery) throws SQLException {
    List<Map<String, Object>> rows = jdbcTemplate.queryForList(sqlQuery);
    StringBuilder result = new StringBuilder();

    for (Map<String, Object> row : rows) {
      for (Map.Entry<String, Object> entry : row.entrySet()) {
        String columnName = entry.getKey();
        Object value = entry.getValue();
        if (value != null) {
          result.append(columnName).append(": ").append(value).append(", ");
        } else {
          result.append(columnName).append(": ").append("null").append(", ");
        }
      }
      result.append("\n"); // Add a newline after each row
    }
    return !result.isEmpty() ? result.toString().trim() : "null";
  }


  private String generateAnAnswer(String queryOutput, String tmpDb, String userQuestion, String sqlQuery) throws JsonProcessingException {
    String systemPrompt = OpenAiPrompt.generateAnswerSystemPrompt;
    String userPrompt = OpenAiPrompt.chatbotGenerateAnAnswerUserPrompt.formatted(tmpDb, userQuestion, sqlQuery, queryOutput
    );
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    String response = openAiApiService.sendRequest(request);
    System.out.println("formulateAnAnswer function:");
    System.out.println(response);
    return response;
  }

  private boolean isSelectQuery(String query) {
    return query.trim().toLowerCase().startsWith("select");
  }

  @Override
  @Transactional
  public String processUserQuestion(String userQuestion) throws SQLException, JsonProcessingException {

    String predictedTables = predictTables(userQuestion);
    System.out.println("predictedTables : ");
    System.out.println(predictedTables);

    String predictedTablesDescription = extractPredictedTablesDescription(predictedTables);
    System.out.println("predictedTablesDescription : ");
    System.out.println(predictedTablesDescription);

    String predictedQuery = predictQuery(predictedTablesDescription, userQuestion);
    System.out.println("predictQuery function:");
    System.out.println(predictedQuery);

    if (!isSelectQuery(predictedQuery)) {
      return "Your question generates an operation that could modify data, which is not allowed for security reasons.";
    }

    String queryOutput = "";
    try {
      queryOutput = executeQuery(predictedQuery);
      System.out.println("queryOutput");
      System.out.println(queryOutput);
    } catch (Exception e) {
      System.out.println("Sql error in the predicted Query , Re predicting Query ...");
      String rePredictedQuery = predictQuery(predictedTablesDescription, userQuestion);
      System.out.println(rePredictedQuery);
      queryOutput = executeQuery(rePredictedQuery);
      System.out.println("queryOutput");
      System.out.println(queryOutput);
    }

    String answer = generateAnAnswer(queryOutput, predictedTablesDescription, userQuestion, predictedQuery);

    return answer;
  }
}
