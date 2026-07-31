import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { APSValuation } from '../../../models/APSValuation';
import { TableColumn } from '../../../../utils/models/table-column';
import { STableConfig } from 'models-lib';
import { EsgService } from 'src/app/esg/services/esg.service';
import { WindowConfig, WindowService } from 'window-lib';
import { ApsPredictionValidationComponent } from '../aps-prediction-validation/aps-prediction-validation.component';

@Component({
  selector: 'app-asprisks-and-opportunities',
  templateUrl: './aps-risks-and-opportunities.component.html',
  styleUrls: ['./aps-risks-and-opportunities.component.css'],
})
export class ApsRisksAndOpportunitiesComponent implements OnInit {
  @Input() data: { readOnly: boolean; apsValuation: APSValuation; dealId: number };
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  tableContent = [];
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
  };
  predictedAPSValuation: APSValuation;
  showProgressBar: boolean = false;
  isApsSelected: boolean = false;
  constructor(private windowService?: WindowService, private esgService?: EsgService) {}
  tableColumns: TableColumn[] = [
    new TableColumn('ESG.PERFORMANCE_STANDARD_LABEL', 'performanceStandard', 'performanceStandard'),
    new TableColumn('ESG.RISK', 'risk', 'risk'),
    new TableColumn('ESG.OPPORTUNITY', 'opportunity', 'opportunity'),
  ];

  ngOnInit(): void {
    this.setTableContent();
    this.setIsAPSSelected();
  }

  handleFroalaOutput(event: any) {}

  save() {
    let newAPSValuation: APSValuation = new APSValuation();
    newAPSValuation.socialAndEnvirAssess.risk = this.tableContent[0].risk;
    newAPSValuation.socialAndEnvirAssess.opportunity = this.tableContent[0].opportunity;

    newAPSValuation.labAndworkCond.risk = this.tableContent[1].risk;
    newAPSValuation.labAndworkCond.opportunity = this.tableContent[1].opportunity;

    newAPSValuation.pollPrevent.risk = this.tableContent[2].risk;
    newAPSValuation.pollPrevent.opportunity = this.tableContent[2].opportunity;

    newAPSValuation.commHealthSafeSec.risk = this.tableContent[3].risk;
    newAPSValuation.commHealthSafeSec.opportunity = this.tableContent[3].opportunity;

    newAPSValuation.landAquiAndInvolReset.risk = this.tableContent[4].risk;
    newAPSValuation.landAquiAndInvolReset.opportunity = this.tableContent[4].opportunity;

    newAPSValuation.bioConvAndSustNatResMan.risk = this.tableContent[5].risk;
    newAPSValuation.bioConvAndSustNatResMan.opportunity = this.tableContent[5].opportunity;

    newAPSValuation.indigenousPeoples.risk = this.tableContent[6].risk;
    newAPSValuation.indigenousPeoples.opportunity = this.tableContent[6].opportunity;

    newAPSValuation.culturalHeritage.risk = this.tableContent[7].risk;
    newAPSValuation.culturalHeritage.opportunity = this.tableContent[7].opportunity;

    this.dataChangeEvent.emit(newAPSValuation);
    this.closeEvent.emit();
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }
  get tableContentList() {
    return this.tableContent.filter((col) => col.display);
  }
  setTableContent() {
    this.tableContent = [
      {
        display: this.data.apsValuation.socialAndEnvirAssess?.picked,
        performanceStandard: 'PS1 : Social and environmental assessment and management systems',
        risk: this.data.apsValuation.socialAndEnvirAssess?.risk,
        opportunity: this.data.apsValuation.socialAndEnvirAssess?.opportunity,
      },
      {
        display: this.data.apsValuation.labAndworkCond?.picked,
        performanceStandard: 'PS2 : Labor and working conditions',
        risk: this.data.apsValuation.labAndworkCond?.risk,
        opportunity: this.data.apsValuation.labAndworkCond?.opportunity,
      },
      {
        display: this.data.apsValuation.pollPrevent?.picked,
        performanceStandard: 'PS3 : Pollution prevention and abatement',
        risk: this.data.apsValuation.pollPrevent?.risk,
        opportunity: this.data.apsValuation.pollPrevent?.opportunity,
      },
      {
        display: this.data.apsValuation.commHealthSafeSec?.picked,
        performanceStandard: 'PS4 : Community health, safety and security',
        risk: this.data.apsValuation.commHealthSafeSec?.risk,
        opportunity: this.data.apsValuation.commHealthSafeSec?.opportunity,
      },
      {
        display: this.data.apsValuation.landAquiAndInvolReset?.picked,
        performanceStandard: 'PS5 : Land acquisition and involuntary resettlement',
        risk: this.data.apsValuation.landAquiAndInvolReset?.risk,
        opportunity: this.data.apsValuation.landAquiAndInvolReset?.opportunity,
      },
      {
        display: this.data.apsValuation.bioConvAndSustNatResMan?.picked,
        performanceStandard: 'PS6 : Biodiversity conversations and sustainable natural resource',
        risk: this.data.apsValuation.bioConvAndSustNatResMan?.risk,
        opportunity: this.data.apsValuation.bioConvAndSustNatResMan?.opportunity,
      },
      {
        display: this.data.apsValuation.indigenousPeoples?.picked,
        performanceStandard: 'PS7 : Indigenous peoples',
        risk: this.data.apsValuation.indigenousPeoples?.risk,
        opportunity: this.data.apsValuation.indigenousPeoples?.opportunity,
      },
      {
        display: this.data.apsValuation.culturalHeritage?.picked,
        performanceStandard: 'PS8 : Cultural heritage',
        risk: this.data.apsValuation.culturalHeritage?.risk,
        opportunity: this.data.apsValuation.culturalHeritage?.opportunity,
      },
    ];
  }

  autoFillAPSFieldsUsingAi(): void {
    const windowConfig: WindowConfig = {
      width: 1200,
      title: 'APS risks and opportunities prediction approval',
    };
    let data = { readOnly: this.data.readOnly, apsValuation: this.data.apsValuation, dealId: this.data.dealId };
    this.windowService.openWindow(ApsPredictionValidationComponent, data, windowConfig).then((apsValuation) => {
      apsValuation.onDataChange.subscribe((res: APSValuation) => {
        this.data.apsValuation.socialAndEnvirAssess.risk = res.socialAndEnvirAssess?.risk;
        this.data.apsValuation.socialAndEnvirAssess.opportunity = res.socialAndEnvirAssess?.opportunity;

        this.data.apsValuation.labAndworkCond.risk = res.labAndworkCond?.risk;
        this.data.apsValuation.labAndworkCond.opportunity = res.labAndworkCond?.opportunity;

        this.data.apsValuation.pollPrevent.risk = res.pollPrevent?.risk;
        this.data.apsValuation.pollPrevent.opportunity = res.pollPrevent?.opportunity;

        this.data.apsValuation.commHealthSafeSec.risk = res.commHealthSafeSec?.risk;
        this.data.apsValuation.commHealthSafeSec.opportunity = res.commHealthSafeSec?.opportunity;

        this.data.apsValuation.landAquiAndInvolReset.risk = res.landAquiAndInvolReset?.risk;
        this.data.apsValuation.landAquiAndInvolReset.opportunity = res.landAquiAndInvolReset?.opportunity;

        this.data.apsValuation.bioConvAndSustNatResMan.risk = res.bioConvAndSustNatResMan?.risk;
        this.data.apsValuation.bioConvAndSustNatResMan.opportunity = res.bioConvAndSustNatResMan?.opportunity;

        this.data.apsValuation.indigenousPeoples.risk = res.indigenousPeoples?.risk;
        this.data.apsValuation.indigenousPeoples.opportunity = res.indigenousPeoples?.opportunity;

        this.data.apsValuation.culturalHeritage.risk = res.culturalHeritage?.risk;
        this.data.apsValuation.culturalHeritage.opportunity = res.culturalHeritage?.opportunity;

        this.setTableContent();
      });
    });
  }

  setIsAPSSelected(): void {
    for (let aps of this.tableContent) {
      if (aps.display === true) {
        this.isApsSelected = true;
        break;
      }
    }
  }
}
