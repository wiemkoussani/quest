package com.africinvest.erp.domain.deliverable;

import jakarta.persistence.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;
import org.json.JSONArray;
import org.json.JSONObject;

@Entity
@BatchSize(size = 20)
@Audited
@Getter
@Setter
public class TemplateInstance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationTime;

  @Column(columnDefinition = "TEXT")
  private String representation;

  @ManyToOne
  private Template template;

  public String formulaExpressionParse() {
    String newRepresentation = "";
    JSONObject representationJsonObject = new JSONObject(representation);
    JSONArray components = representationJsonObject.getJSONArray("components");
    for (int i = 0; i < components.length(); i++) {
      JSONArray fields = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fields.length(); j++) {
        if (fields.getJSONObject(j).has("properties")) {

          JSONObject properties = fields.getJSONObject(j).getJSONObject("properties");
          if (properties.has("hasFormula")) {
            if (properties.getBoolean("hasFormula") == true) {
              JSONObject formula = properties.getJSONObject("formula");
              JSONArray formulaMembers = formula.getJSONArray("formulaMembers");
              for (int k = 0; k < formulaMembers.length(); k++) {
                if (formulaMembers.getJSONObject(k).getString("key").contains("DECIMAL")) {
                  formula.put("formulaExpression", formula.getString("formulaExpression")
                      .replaceAll(formulaMembers.getJSONObject(k).getString("key"),
                          formulaMembers.getJSONObject(k).getString("label")));
                }
              }
              properties.put("formula", formula);
              fields.getJSONObject(j).put("properties", properties);


            }
          }
        }
      }
      components.getJSONObject(i).put("components", fields);

    }
    representationJsonObject.put("components", components);

    newRepresentation = representationJsonObject.toString();

    return newRepresentation;
  }
}
