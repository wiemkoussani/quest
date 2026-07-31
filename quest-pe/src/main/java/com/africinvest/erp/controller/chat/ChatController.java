package com.africinvest.erp.controller.chat;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ChatEntityDto;
import com.africinvest.erp.dto.commons.ChatEntityGridDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.chat.IChatService;
import com.africinvest.erp.service.chat.IChatbotService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.sql.SQLException;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/chat")
@RequiredArgsConstructor
public class ChatController {

  private final IChatService chatService;
  private final IChatbotService chatbotService;


  @PostMapping(value = "/send-message")
  public ResponseEntity<ChatEntityGridDto> sendEmail(
      @Valid @RequestBody ChatEntityDto chatEntityDto) {
    ResponseEntity<ChatEntityGridDto> dto = null;
    if (chatEntityDto != null) {
      dto = new ResponseEntity<>(chatService.sendMessage(chatEntityDto),
          HttpStatus.CREATED);
    }
    return dto;
  }

  @RequestMapping(value = "/outbox-message")
  public ResponseEntity<ResultListWrapper<ChatEntityGridDto>> getOutboxMsgPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        chatService.getOutboxMsgPage(pageRequest, specificationConfig), HttpStatus.OK);

  }

  @RequestMapping(value = "/inbox-message")
  public ResponseEntity<List<ChatEntityGridDto>> getInboxMsg() {
    List<ChatEntityGridDto> msgs = chatService.getInboxMsg();
    return new ResponseEntity<>(msgs, HttpStatus.OK);
  }

  @PostMapping("/chatbot")
  public ResponseEntity<?> generateAnswerForUserQuestion(@RequestBody String userQuestion) throws JsonProcessingException, SQLException {
    return new ResponseEntity<>(chatbotService.processUserQuestion(userQuestion), HttpStatus.OK);
  }
}
