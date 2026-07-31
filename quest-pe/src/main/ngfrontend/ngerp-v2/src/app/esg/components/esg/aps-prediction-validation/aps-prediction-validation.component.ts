import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import {NotificationStatusEnum, STableConfig} from 'models-lib';
import { APSValuation } from 'src/app/esg/models/APSValuation';
import { EsgService } from 'src/app/esg/services/esg.service';
import { TableColumn } from 'src/app/utils/models/table-column';
import {GlobalMessageService} from "../../../../utils/services/global-message.service";

@Component({
  selector: 'app-aps-prediction-validation',
  templateUrl: './aps-prediction-validation.component.html',
  styleUrls: ['./aps-prediction-validation.component.css'],
})
export class ApsPredictionValidationComponent implements OnInit {
  @Input() data: { readOnly: boolean; apsValuation: APSValuation; dealId: number };
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  tableContent = [];
  apsValuation: APSValuation;
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
  };
  showProgressBar: boolean = true;
  tableColumns: TableColumn[] = [
    new TableColumn('ESG.PERFORMANCE_STANDARD_LABEL', 'performanceStandard', 'performanceStandard'),
    new TableColumn('ESG.RISK', 'risk', 'risk'),
    new TableColumn('ESG.OPPORTUNITY', 'opportunity', 'opportunity'),
  ];

  constructor(
      private globalMessageService: GlobalMessageService,
      private esgService?: EsgService
  ) {

  }

  get tableContentList() {
    return this.tableContent.filter((col) => col.display);
  }

  ngOnInit(): void {
    this.autoFillAPSFieldsUsingAi();
  }

  autoFillAPSFieldsUsingAi(): void {
    this.esgService
      .getGptPredictedAPSRisksAndOpportunities(this.data.dealId, this.data.apsValuation)
      .subscribe({
      next: (res) => {
        this.apsValuation = res;
        this.setTableContent();
        this.showProgressBar = false;
      },
          error: (error) => {
            this.showProgressBar = false;
            this.showErrorWithNotification(error);

          }

    });
  }

  setTableContent() {
    this.tableContent = [
      {
        display: this.apsValuation.socialAndEnvirAssess?.picked,
        performanceStandard: 'PS1 : Social and environmental assessment and management systems',
        risk: this.apsValuation.socialAndEnvirAssess?.risk,
        opportunity: this.apsValuation.socialAndEnvirAssess?.opportunity,
      },
      {
        display: this.apsValuation.labAndworkCond?.picked,
        performanceStandard: 'PS2 : Labor and working conditions',
        risk: this.apsValuation.labAndworkCond?.risk,
        opportunity: this.apsValuation.labAndworkCond?.opportunity,
      },
      {
        display: this.apsValuation.pollPrevent?.picked,
        performanceStandard: 'PS3 : Pollution prevention and abatement',
        risk: this.apsValuation.pollPrevent?.risk,
        opportunity: this.apsValuation.pollPrevent?.opportunity,
      },
      {
        display: this.apsValuation.commHealthSafeSec?.picked,
        performanceStandard: 'PS4 : Community health, safety and security',
        risk: this.apsValuation.commHealthSafeSec?.risk,
        opportunity: this.apsValuation.commHealthSafeSec?.opportunity,
      },
      {
        display: this.apsValuation.landAquiAndInvolReset?.picked,
        performanceStandard: 'PS5 : Land acquisition and involuntary resettlement',
        risk: this.apsValuation.landAquiAndInvolReset?.risk,
        opportunity: this.apsValuation.landAquiAndInvolReset?.opportunity,
      },
      {
        display: this.apsValuation.bioConvAndSustNatResMan?.picked,
        performanceStandard: 'PS6 : Biodiversity conversations and sustainable natural resource',
        risk: this.apsValuation.bioConvAndSustNatResMan?.risk,
        opportunity: this.apsValuation.bioConvAndSustNatResMan?.opportunity,
      },
      {
        display: this.apsValuation.indigenousPeoples?.picked,
        performanceStandard: 'PS7 : Indigenous peoples',
        risk: this.apsValuation.indigenousPeoples?.risk,
        opportunity: this.apsValuation.indigenousPeoples?.opportunity,
      },
      {
        display: this.apsValuation.culturalHeritage?.picked,
        performanceStandard: 'PS8 : Cultural heritage',
        risk: this.apsValuation.culturalHeritage?.risk,
        opportunity: this.apsValuation.culturalHeritage?.opportunity,
      },
    ];
  }

  accept() {
    this.dataChangeEvent.emit(this.apsValuation);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }

  private showErrorWithNotification(error: any) {
    const errorMessage = error.error?.message || error.statusText || 'Unknown error occurred';
    this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        errorMessage,
    )
    console.error('Error:', errorMessage);
  }
}
