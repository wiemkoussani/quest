import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { ParametersService } from '../../../services/parameters.service';
import { Window } from 'window-lib';
import { SearchService } from '../../../../utils/services/search.service';
import { ComponentState } from '../../../../investment-cashflows/models/component-state';
import { AuditComponent, SearchDirective } from 'utils-lib';
import { CashflowFieldsState } from '../../../../investment-cashflows/models/cashflow-fields-state';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from '../../../../utils/services/global-message.service';
import { PositionFieldsConfiguration } from '../../../models/position/position-fields-configuration';
import { PositionFieldLink } from '../../../models/position/position-fields-link';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-add-cashflow-field-link',
  templateUrl: './add-cashflow-field-link.component.html',
  styleUrls: ['./add-cashflow-field-link.component.css'],
})
export class AddCashflowFieldLinkComponent extends Window implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  @ViewChild('searchDirective', { static: true }) schDirective: SearchDirective;
  instrumentType: string;
  positionFieldsData: PositionFieldsConfiguration[];
  cashflowFields: any[];
  cashflowFieldsByTransactionNature: any[];
  investementCashflowTypes: any[];
  transactionNature: any;
  cashflowField: any;
  submitted: boolean = false;
  state: ComponentState = new ComponentState();

  constructor(
    public parameterService: ParametersService,
    public searchService: SearchService,
    public globalMessageService: GlobalMessageService,
    private translate: TranslateService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.instrumentType = this.data.instrumentType;
    this.positionFieldsData = this.data.configurationData;
    this.getCashflowFieldsByInstrumentType(this.instrumentType);
  }

  getCashflowFieldsByInstrumentType(instrumentType) {
    this.parameterService.getCashflowFieldsByInstrumentType(instrumentType).subscribe((res) => {
      // this.parameterService.getCashflowParametersConfigurationByInstrumentType(instrumentType).subscribe((res) => {
      this.cashflowFields = res.cashflowFieldsConfiguration;
      this.updateCashflowFieldLabels();
      this.cashflowFieldsByTransactionNature = res.cashflowFieldsConfiguration;
      this.investementCashflowTypes = res.investementCashflowTypeDtos;
      this.transactionNature = this.investementCashflowTypes[0];
      this.removeAlreadySelectedCashflowFieldsByTransactionNature(this.transactionNature);
    });
  }
  updateCashflowFieldLabels() {
    this.cashflowFields.forEach((cashflow) => {
      if (cashflow.labelKey) {
        this.translate.get(cashflow.labelKey).subscribe((res) => {
          cashflow.label = res;
        });
      }
    });
  }

  removeAlreadySelectedCashflowFieldsByTransactionNature(transactionNature: any) {
    const labelsToRemove: string[] = this.positionFieldsData
      .filter((positionField) => positionField.transactionNature?.id === transactionNature?.id)
      .map((positionField) => positionField.cashflowField.label);
    this.cashflowFieldsByTransactionNature = this.cashflowFields.filter(
      (field) => !labelsToRemove.includes(field.label),
    );
    this.cashflowField = this.cashflowFieldsByTransactionNature[0];
  }

  onTransactionChange(event) {
    this.removeAlreadySelectedCashflowFieldsByTransactionNature(event);
  }

  onCashFlowChange(event) {}

  cancel() {
    this.closeEvent.emit();
  }

  validSave() {
    return this.transactionNature != null && this.cashflowField != null;
  }

  saveCategory() {
    this.state.submitted = true;
    if (!this.validSave()) {
      return;
    }
    let newPositionConfig = new PositionFieldsConfiguration();
    newPositionConfig.transactionNature = this.transactionNature;
    newPositionConfig.cashflowField = this.cashflowField;
    this.dataChangeEvent.emit(newPositionConfig);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Cashflow field saved',
      'Success',
    );
    this.cancel();
  }
}
