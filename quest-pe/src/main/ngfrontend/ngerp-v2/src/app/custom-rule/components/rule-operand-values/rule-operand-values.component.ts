import { Component, Input, OnChanges, OnInit, SimpleChange, SimpleChanges } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { ComplianceEntityField, ComplianceOperator, RuleOperand } from 'models-lib';
import { RuleService } from '../../services/rule.service';

@Component({
  selector: 'app-rule-operand-values',
  templateUrl: './rule-operand-values.component.html',
  styleUrls: ['./rule-operand-values.component.css'],
})
export class RuleOperandValuesComponent implements OnInit, OnChanges {
  constructor(private ruleService: RuleService) {}
  ngOnChanges(changes: SimpleChanges): void {
    if (changes.operator == null || changes.operator.isFirstChange()) {
      return;
    }
    let oldOperator = changes.operator.previousValue;
    let newOperator = changes.operator.currentValue;
    this.resetValues(oldOperator, newOperator);
  }
  @Input() ruleOperand: RuleOperand;
  @Input() operator: ComplianceOperator;
  stringSuggestions: boolean;
  valid = true;
  suggestions: any = [];

  dates: any[] = [];
  datesList = [
    { label: 'TODAY', value: 'TODAY' },
    { label: 'Select From Calendar', value: 'calendar' },
  ];

  ngOnInit(): void {
    if (this.ruleOperand.field.fieldType.endsWith('.Date')) {
      this.ruleOperand.values.forEach((date) => {
        if (typeof date != 'string') this.dates.push(new Date(date));
        else this.dates.push(date);
      });
    }
    if (
      this.ruleOperand.operator != null &&
      (this.ruleOperand.operator.typeIsOperator || this.ruleOperand.field.enumField)
    ) {
      this.stringSuggestions = true;
    } else {
      this.stringSuggestions = false;
    }
    this.updateValues();
  }

  updateValues() {
    if (!(this.ruleOperand.values?.length > 0)) {
      return;
    }
    let valuedIds = this.ruleOperand.values.map((val) => val.id);
    if (this.ruleOperand.field.fieldTypeExtendsAfricinvest) {
      console.log('AFRICAINVEST');
      this.ruleService.getAfricinvestEntitiesByIds(valuedIds).subscribe(
        (result) => (this.ruleOperand.values = result),
        (error) => console.log(error),
      );
    } else if (this.ruleOperand.field.namedEntity) {
      let classPath = this.ruleOperand.field.fieldType;
      console.log('NONAFRICAINVEST');
      this.ruleService.getNonAfricinvestEntitiesByIds(classPath, valuedIds).subscribe(
        (result) => (this.ruleOperand.values = result),
        (error) => console.log(error),
      );
    }
  }

  public search(event) {
    console.log(this.suggestions);
    console.log(this.stringSuggestions);
    if (this.ruleOperand.operator.typeIsOperator) {
      this.suggestions = this.searchStrings(this.ruleOperand.field.possibleValues, event.query);
      console.log('TYPEIS');
      console.log(this.suggestions);
      this.stringSuggestions = true;
      return;
    }
    if (this.ruleOperand.field.enumField) {
      this.suggestions = this.searchStrings(this.ruleOperand.field.possibleValues, event.query);
      this.stringSuggestions = true;
      console.log('ENUM');
      return;
    }
    this.stringSuggestions = false;
    let fieldtypes =
      this.ruleOperand.field.entityFieldTypes.length == 0
        ? [this.ruleOperand.field.fieldType]
        : this.ruleOperand.field.entityFieldTypes;
    if (this.ruleOperand.field.fieldType.endsWith('.Parameter')) {
      this.ruleService.getParameters(event.query, this.ruleOperand.field.parameterTypes).subscribe(
        (result) => (this.suggestions = result),
        (error) => console.log(error),
      );
    } else if (this.ruleOperand.field.fieldTypeExtendsAfricinvest) {
      console.log('AFRICAINVEST');
      this.ruleService
        .getAfricinvestEntities(
          event.query,
          fieldtypes,
          this.ruleOperand.field.namedEntityWithString,
          this.ruleOperand.field.entityName,
          this.ruleOperand.field.filters,
        )
        .subscribe(
          (result) => (this.suggestions = result),
          (error) => console.log(error),
        );
    } else {
      console.log('NONAFRICAINVEST');
      this.ruleService
        .getNonAfricinvestEntities(
          event.query,
          fieldtypes,
          this.ruleOperand.field.namedEntityWithString,
          this.ruleOperand.field.entityName,
          this.ruleOperand.field.filters,
        )
        .subscribe(
          (result) => (this.suggestions = result),
          (error) => console.log(error),
        );
    }
  }
  searchStrings(stringList: string[], partialString: string): string[] {
    console.log(typeof partialString);
    console.log(partialString);
    return stringList.filter((value) => value.toLowerCase().includes(partialString.toLowerCase()));
  }
  updateDateValues(event, index) {
    console.log(this.dates);
    console.log(event);
    console.log(this.dates[index]);
    this.ruleOperand.values[index] = event.getTime() - event.getTimezoneOffset() * 60000;
  }
  namedField(field: ComplianceEntityField) {
    return field.namedEntity || field.fieldTypeExtendsAfricinvest || field.enumField;
  }
  resetValues(oldOperator: ComplianceOperator, newOperator: ComplianceOperator) {
    if (
      oldOperator.argumentCount == newOperator.argumentCount &&
      oldOperator.multiple == newOperator.multiple &&
      oldOperator.followsRuleOperator == newOperator.followsRuleOperator &&
      oldOperator.typeIsOperator == newOperator.typeIsOperator
    ) {
      return;
    }
    if (this.ruleOperand.field.fieldType.includes('Boolean')) {
      return;
    }
    this.ruleOperand.values = [];
    this.dates = [];
  }
  public checkValidity(): boolean {
    this.valid = this.validRuleOperand();
    return this.valid;
  }

  validRuleOperand() {
    let nonNullValues = this.ruleOperand.values.filter((v) => v != null && v !== '').length;
    if (this.ruleOperand.operator == null) {
      return false;
    }
    if (this.ruleOperand.operator.multiple) {
      return nonNullValues > 0;
    }
    return nonNullValues == this.operator.argumentCount;
  }
  changeDate(value, index) {
    if (value.value == 'calendar') {
      this.ruleOperand.values[index] = null;
    } else {
      this.ruleOperand.values[index] = value.value;
    }
  }
  getDate(index) {
    let value = this.ruleOperand.values[index];
    if (typeof value === 'string') {
      let valuesList = this.datesList.filter((element) => {
        return element.value == value;
      });
      if (valuesList.length != 0) return valuesList[0];
    } else {
      let valuesList = this.datesList.filter((element) => {
        return element.value == 'calendar';
      });
      if (valuesList.length != 0) return valuesList[0];
    }
  }
}
