import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { AutoComplete } from 'primeng/autocomplete';

import { isNil } from 'lodash';
import { Rule, ComplianceEntity, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { RuleService } from '../../services/rule.service';
import { WindowConfigService, WindowService } from 'window-lib';
import { NotificationService } from '../../../utils/services/notification.service';
import { RuleOperandListComponent } from '../rule-operand-list/rule-operand-list.component';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'app-add-rule',
  templateUrl: './add-rule.component.html',
  styleUrls: ['./add-rule.component.css'],
})
export class AddRuleComponent implements OnInit {
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;

  @ViewChild('operandList') operandList: RuleOperandListComponent;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  rule: Rule = new Rule();
  ruleEntities: ComplianceEntity[] = [];
  ruleEntitiesSuggestions: ComplianceEntity[] = [];
  data: any;
  submitted = false;

  constructor(
    private globalMessageService: GlobalMessageService,
    private ruleService: RuleService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private notificationService: NotificationService,
  ) {}

  searchRuleScope(searchTerm: string) {
    console.log(searchTerm);
    this.ruleEntitiesSuggestions = [
      ...this.ruleEntities.filter((entity) => entity.name.toLowerCase().includes(searchTerm.toLowerCase())),
    ];
  }

  ngOnInit(): void {
    console.log(this.data);

    this.ruleService.getRuleEntityList().subscribe((res) => {
      this.ruleEntities = res;
      this.ruleEntitiesSuggestions = res;
      console.log(this.ruleEntities);
    });

    if (!isNil(this.data)) this.rule = this.data;
  }

  validSave(invalidForm: boolean): boolean {
    console.log(this.rule.description);
    let isValid = !isNil(this.rule.label);

    if (!isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    isValid = this.operandList.checkValidity() && isValid;
    return isValid;
  }
  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.updateSortRank(this.rule);
    if (this.rule.subRule == false) {
      this.rule.user = this.notificationService.user;
      this.ruleService.saveRule(this.rule).subscribe(
        (res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.RULE,
          );
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
        },
        (error) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Error,
            NotificationTypeEnum.Save,
            EntityEnum.RULE,
          );
        },
      );
    } else {
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Save,
        EntityEnum.RULE,
      );
      this.rule.subRule = true;
      this.dataChangeEvent.emit(this.rule);
      this.closeEvent.emit();
    }
  }

  updateSortRank(rule: Rule) {
    for (let i = 0; i < rule.operandsList.length; i++) {
      rule.operandsList[i].sortRank = i;
      console.log(rule.operandsList[i]);
      if (rule.operandsList[i].subRule != null) {
        console.log('UPDATE SUBRULE');
        this.updateSortRank(rule.operandsList[i].subRule);
      }
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  hasOperands() {
    return this.rule.operandsList.length > 0;
  }
}
