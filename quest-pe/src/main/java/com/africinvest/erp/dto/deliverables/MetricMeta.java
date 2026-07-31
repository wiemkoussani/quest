package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.Template;
import lombok.Getter;
import lombok.Setter;
import org.json.JSONObject;

@Getter
@Setter
public class MetricMeta {

  private Template template;
  private JSONObject metricObject;
}
