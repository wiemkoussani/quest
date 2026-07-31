package com.africinvest.erp.apiClients.ZoomAPI;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ZoomMeeting {

  private String id;
  private String topic;
  @JsonProperty("start_time")
  private String startTime;
  private long duration;
  private String timezone;
  @JsonProperty("join_url")
  private String joinUrl;
}
