import {
  Component,
  ComponentRef,
  EventEmitter,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  Type,
  ViewChild,
} from '@angular/core';
import { FormElement, FormElementEditWindow, FormElementSchema, Formula } from '../../../../../../models/form-schema';
import { MetricTagService } from '../../../../../../services/template/metric-tag.service';
import { isUndefined, isNil } from 'lodash';
import { OverlayPanel } from 'primeng/overlaypanel';
import { MetricService } from 'src/app/deliverables/services/metric-service.service';

@Component({
  selector: 'app-metric-tag',
  templateUrl: './metric-tag.component.html',
  styleUrls: ['./metric-tag.component.css'],
})
export class MetricTagComponent implements OnInit, OnChanges, FormElement {
  _componentRef: ComponentRef<FormElement>;
  editWindowComponentType: Type<FormElementEditWindow> = null;
  schema: FormElementSchema = null;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  icon: string = '';
  definitions: any[];
  definition: any;
  data: any;
  @Output() onOpenEditWindow: EventEmitter<any> = new EventEmitter();
  @Output() onDeleteTemplateElement: EventEmitter<any> = new EventEmitter();
  @Output() onEditFormula: EventEmitter<any> = new EventEmitter();
  constructor(private metricTagService: MetricTagService) {}
  ngOnInit() {
    if (this._componentRef != null) {
      this.icon = this.metricTagService.getIconByType(this._componentRef.instance.schema.type);
      this.schema = this._componentRef.instance.schema;
      this.editWindowComponentType = this._componentRef.instance.editWindowComponentType;
      this.removeUnitsFromCurrency();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this._componentRef != null) {
      this.icon = this.metricTagService.getIconByType(this._componentRef.instance.schema.type);
      this.schema = this._componentRef.instance.schema;
      this.editWindowComponentType = this._componentRef.instance.editWindowComponentType;
      this.removeUnitsFromCurrency();
    }
  }

  removeUnitsFromCurrency() {
    let properties = this._componentRef.instance.schema?.properties;
    if (properties != null && properties.hasUnit && properties.unit?.nature === 'currency') {
      properties.unit.value = null;
    }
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
    if (type != null) return (type[0].toUpperCase() + type.slice(1).toLowerCase()).replace('_', ' ');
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
  setDefinition() {
    this.definitions =
      isNil(this.schema.data.definitions) ||
      (!isNil(this.schema.data.definitions) && this.schema.data.definitions.length == 0)
        ? null
        : this.schema.data.definitions;
    if (this.definitions != null) {
      this.definition = this.definitions.find((def) => def.definition != null && def.definition != '');
      if (this.definitions.filter((def) => def.definition != '').length > 1) {
        this.definition.multipleLang = true;
      }
      this.op.toggle(event);
    }
  }
  hasDefinition(): boolean {
    if (!isNil(this.schema.data))
      return !isNil(this.schema.data.definitions) ? this.schema.data.definitions.length > 0 : false;
    return false;
  }
  changeDefinitionLang(lang: 'EN' | 'FR') {
    const _def = this.definitions.find((def) => def.language == lang);
    if (_def != null && _def.definition != null && _def.definition != '') {
      this.definition = this.definitions.find((def) => def.language == lang);
    }
    if (this.definitions.filter((def) => def.definition != '').length > 1) {
      this.definition.multipleLang = true;
    }
  }
  toggle(event) {
    this.setDefinition();
  }
  emitEdit($event: MouseEvent) {
    $event.stopPropagation();
    this.onOpenEditWindow.emit();
  }

  emitEditFormula($event: MouseEvent) {
    if (this._componentRef.instance.schema.properties && this._componentRef.instance.schema.properties.hasFormula) {
      $event.stopPropagation();
      this.onEditFormula.emit();
    }
  }

  emitDelete($event: MouseEvent) {
    $event.stopPropagation();
    this.onDeleteTemplateElement.emit();
  }

  changeInvestorPortalVisibility() {
    if (!isNil(this._componentRef.instance.schema.investor)) {
      if (this._componentRef.instance.schema.investor.visible == 'false')
        this._componentRef.instance.schema.investor.visible = true;
      else if (this._componentRef.instance.schema.investor.visible == 'true') {
        this._componentRef.instance.schema.investor.visible = false;
        this._componentRef.instance.schema.investor.keyMetric = false;
      } else {
        if (this._componentRef.instance.schema.investor.visible == true) {
          this._componentRef.instance.schema.investor.keyMetric = false;
        }
        this._componentRef.instance.schema.investor.visible = !this._componentRef.instance.schema.investor.visible;
      }
    } else {
      this._componentRef.instance.schema.investor = { visible: true, keyMetric: false };
    }
  }
  changeCompanyPortalVisibility() {
    if (
      !isNil(this._componentRef.instance.schema.companyPortal) &&
      !isNil(this._componentRef.instance.schema.companyPortal.visible)
    ) {
      if (this._componentRef.instance.schema.companyPortal.visible == 'false')
        this._componentRef.instance.schema.companyPortal.visible = true;
      else if (this._componentRef.instance.schema.companyPortal.visible == 'true') {
        this._componentRef.instance.schema.companyPortal.visible = false;
      } else {
        this._componentRef.instance.schema.companyPortal.visible =
          !this._componentRef.instance.schema.companyPortal.visible;
      }
    } else {
      this._componentRef.instance.schema.companyPortal = { visible: true };
    }
  }

  changeInvestorPortalKeyMetricVisibility() {
    if (!isNil(this._componentRef.instance.schema.investor)) {
      if (this._componentRef.instance.schema.investor.keyMetric == 'false') {
        this._componentRef.instance.schema.investor.visible = true;
        this._componentRef.instance.schema.investor.keyMetric = true;
      } else if (this._componentRef.instance.schema.investor.keyMetric == 'true') {
        this._componentRef.instance.schema.investor.keyMetric = false;
      } else {
        if (this._componentRef.instance.schema.investor.keyMetric == false) {
          this._componentRef.instance.schema.investor.visible = true;
        }
        this._componentRef.instance.schema.investor.keyMetric = !this._componentRef.instance.schema.investor.keyMetric;
      }
    } else {
      this._componentRef.instance.schema.investor = { visible: true, keyMetric: true };
    }
  }
}
