import { Component, ComponentRef, OnInit, Type } from '@angular/core';
import { FormElement, FormElementEditWindow, FormElementSchema, Formula } from '../../../../../../models/form-schema';
import { MetricTagService } from '../../../../../../services/template/metric-tag.service';
import { isUndefined } from 'lodash';

@Component({
  selector: 'app-metric-tag',
  templateUrl: './metric-tag.component.html',
  styleUrls: ['./metric-tag.component.css'],
})
export class MetricTagComponent implements OnInit, FormElement {
  _componentRef: ComponentRef<FormElement>;
  editWindowComponentType: Type<FormElementEditWindow> = null;
  schema: FormElementSchema = null;
  icon: string = '';
  constructor(private metricTagService: MetricTagService) {}
  ngOnInit() {
    this.icon = this.metricTagService.getIconByType(this._componentRef.instance.schema.type);
    this.schema = this._componentRef.instance.schema;
    this.editWindowComponentType = this._componentRef.instance.editWindowComponentType;
  }
  isUndefined(field: any) {
    return isUndefined(field);
  }
  extractSuggestionList(suggestions: string[]) {
    if (suggestions != null) {
      const list = suggestions.map((value) => `<i class='fas fa-caret-right' style='color: #62696b'></i> ${value}`);
      return list.join('<br>');
    }
  }
  getTypeLabel(type: string): string {
    return (type[0].toUpperCase() + type.slice(1).toLowerCase()).replace('_', ' ');
  }
  getStyledFormula(formula: Formula): string {
    let response = formula.formulaExpression;
    formula.formulaMembers.forEach((member) => {
      response = response.replace(
        new RegExp(member.label, 'g'),
        `<span style="background-color: #e7e7e7;
    border-radius: 20px;
    font-weight: normal;
    padding: 5px 10px 5px 10px;
    font-size: 11px;
    margin: 5px;
    display: inline-block;"> ${member.label} </span>`,
      );
    });
    response = `<span class="horizontal-scroll" style="font-weight: bolder; font-size: 11px;"> ${response} </span>`;
    return response;
  }
}
