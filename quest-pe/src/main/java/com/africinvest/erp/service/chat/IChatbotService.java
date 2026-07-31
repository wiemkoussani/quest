package com.africinvest.erp.service.chat;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.sql.SQLException;

public interface IChatbotService {

  String processUserQuestion(String userQuestion) throws SQLException, JsonProcessingException;
}
