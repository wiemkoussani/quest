import { Component, Input, OnChanges, OnInit, QueryList, SimpleChanges, ViewChildren } from '@angular/core';
import { CdkDragDrop, moveItemInArray } from '@angular/cdk/drag-drop';

import { WindowConfigService, WindowService, INTRO_CONFIG_COMPLIANCE } from 'window-lib';
import { ComplianceEntity, ComplianceEntityField, Rule, RuleOperand } from 'models-lib';
import { RuleService } from '../../services/rule.service';
import { CriteriaSelectionComponent } from '../criteria-selection/criteria-selection.component';
import { RuleOperandValuesComponent } from '../rule-operand-values/rule-operand-values.component';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-rule-operand-list',
  templateUrl: './rule-operand-list.component.html',
  styleUrls: ['./rule-operand-list.component.css'],
})
export class RuleOperandListComponent implements OnInit, OnChanges {
  ruleOperandsList: RuleOperand[] = [];
  collectionOperators = [
    { label: 'Any', value: 'ANY' },
    { label: 'All', value: 'ALL' },
  ];
  @Input() rule: Rule;
  @Input() ruleEntity: ComplianceEntity;
  ruleEntityFields: ComplianceEntityField[] = [];
  @ViewChildren('value') values: QueryList<RuleOperandValuesComponent>;
  @ViewChildren('subrule') subRules: QueryList<RuleOperandListComponent>;

  constructor(
    private ruleService: RuleService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private languageService: LanguageService,
  ) {}

  get lang(): string {
    return this.languageService.lang;
  }
  ngOnChanges(changes: SimpleChanges): void {
    console.log(changes);
    console.log(this.rule.scope);
    if (this.rule.scope != null && this.rule.scope.id != null) {
      this.ruleService.getRuleEntityFields(this.rule.scope.id).subscribe((res) => {
        this.ruleEntityFields = res;
      });
    } else {
      this.ruleEntityFields = [];
    }
  }

  ngOnInit() {
    if (this.rule != null && this.rule != undefined) {
      this.ruleOperandsList = this.rule.operandsList;
    }
  }

  AddRuleOperand(selectedEntityField) {
    let newRuleOperand = new RuleOperand();
    newRuleOperand.nextOperandOperation = 'AND';
    newRuleOperand.field = selectedEntityField;
    newRuleOperand.operator = newRuleOperand.field.fieldOperators[0];
    this.ruleOperandsList.push(newRuleOperand);
    selectedEntityField = new ComplianceEntityField();
    if (newRuleOperand.field.collection && !this.specialField(newRuleOperand.field)) {
      newRuleOperand.collectionOperator = this.collectionOperators[0].value;
    }
    if (newRuleOperand.field.fieldType.includes('Boolean')) {
      newRuleOperand.values = [false];
    }
  }

  removeRuleOperand(ruleOperand: RuleOperand) {
    const index = this.ruleOperandsList.indexOf(ruleOperand);
    this.ruleOperandsList.splice(index, 1);
  }

  deleteSubRule(ruleOperand) {
    ruleOperand.subRule = null;
  }

  addSubRule(ruleOperand: RuleOperand) {
    console.log(ruleOperand);
    let subRule: Rule;
    if (ruleOperand.subRule == null) {
      if (ruleOperand.operator.typeIsOperator) {
        this.ruleService.getComplianceEntityUsingTypeIsName(ruleOperand.field.id, ruleOperand.values[0]).subscribe(
          (result) => {
            subRule = new Rule();
            subRule.scope = result;
            subRule.subRule = true;
            ruleOperand.subRule = subRule;
          },
          (error) => console.log(error),
        );
      } else if (ruleOperand.operator.followsRuleOperator) {
        this.ruleService.getComplianceEntityUsingClassPath(ruleOperand.field.fieldType).subscribe(
          (result) => {
            subRule = new Rule();
            subRule.scope = result;
            subRule.subRule = true;
            ruleOperand.subRule = subRule;
          },
          (error) => console.log(error),
        );
      }
    }
  }

  specialField(field: ComplianceEntityField) {
    return field.fieldType.includes('GICSParticipation');
  }

  openCriteriaWindow() {
    this.windowService
      .openWindow(CriteriaSelectionComponent, this.ruleEntityFields, {
        width: 500,
        tutoInfo: INTRO_CONFIG_COMPLIANCE.criteriaManagement,
        title: 'Add Criteria',
        centered: true,
      })
      .then((criteriaSelectionWindow) => {
        criteriaSelectionWindow.onDataChange.subscribe((fieldList: ComplianceEntityField[]) => {
          console.log(fieldList);
          fieldList.forEach((field) => this.AddRuleOperand(field));
        });
      });
  }

  dropOperand(event: CdkDragDrop<any>) {
    if (event.container === event.previousContainer) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
      return;
    }
  }

  public checkValidity(): boolean {
    let valid = true;
    this.values.forEach((ruleOperandValuesComponent) => {
      valid = ruleOperandValuesComponent.checkValidity() && valid;
    });
    this.subRules.forEach((ruleOperandListComponent) => {
      valid = ruleOperandListComponent.checkValidity() && valid;
    });
    return valid;
  }
}
