import { Component, OnInit, Input, AfterViewInit, Renderer2, ElementRef } from '@angular/core';
import { NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FundRaisingOpportunityService } from 'src/app/fund-raising-opportunity/services/fund-raising-opportunity.service';
import { FundRaisingOpportunity } from 'src/app/fund-raising-opportunity/models/fund-raising-opportunity';
import { isNil } from 'lodash';
import { AddSummarizedContactComponent } from 'src/app/utils/components/add-summarized-contact/add-summarized-contact.component';
import { AddCompanyComponent } from 'src/app/utils/components/add-company/add-company.component';
import { SearchService } from '../../../utils/services/search.service';
import { WindowConfigService, WindowService } from 'window-lib';
import { ADD_COMPANY_CONFIG } from '../../../utils/components/add-company/company.config';
import { SUMMARIZED_CONTACT_CONFIG } from '../../../utils/components/add-summarized-contact/summarized-contact.config';
import { FundRaisingParameters } from '../../models/fund-raising-parameters';
import { ComponentState } from '../../models/component-state';
import { AuditsService } from '../../../utils/services/audits.service';
import { AuditComponent, CustomSearchEntityEnum, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { InvestorsService } from '../../../investors/services/investors.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-fund-raising-profile',
  templateUrl: './fund-raising-profile.component.html',
  styleUrls: ['./fund-raising-profile.component.css'],
})
export class FundRaisingProfileComponent extends AuditComponent implements OnInit {
  parameters: FundRaisingParameters = new FundRaisingParameters();
  state: ComponentState = new ComponentState();
  FROpportunity: FundRaisingOpportunity = new FundRaisingOpportunity();
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  searchableEntitiesContact: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT];
  searchableEntitiesUser: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  searchEntitiesForDeal: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.FUND];
  searchEntitiesAll: CustomSearchEntityEnum[] = Object.values(CustomSearchEntityEnum);
  searchableEntitiesCompanyContact: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.COMPANY,
  ];
  originalFROpportunity: any = {};

  constructor(
    sharedService: SharedAuditService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private investorsService: InvestorsService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    console.log('data', this.data);
    this.initializeLeadContactDisplayField();
    this.setFROpportunity();
    this.getFundRaisingParameters();
  }

  setFROpportunity() {
    if (this.data.isInvestorVehicle || this.data.investorVehicleRelated) {
      this.FROpportunity.investorVehicle = this.data.investorVehicle;
      this.FROpportunity.investor = this.FROpportunity.investorVehicle.parentInvestor;
      this.originalFROpportunity.investorId = this.data.id;
    } else if (!isNil(this.data.investor)) {
      this.FROpportunity.investor = this.data.investor;
      this.originalFROpportunity.investorId = this.data.investor.id;
      this.FROpportunity.investorVehicle = this.data.investorVehicle;
    }
    if (!isNil(this.data.fundName)) {
      this.originalFROpportunity.fundNameId = this.data.fundName.id;
    }
    if (!isNil(this.data.fund)) {
      this.FROpportunity.fundName = this.data.fund;
    }
  }

  getFundRaisingParameters() {
    let res = this.parameterStorageService.fundRaisingsParameters;
    this.parameters.fundRaisingStatus = res['fundRaisingStatus'];
    this.parameters.temperature = res['temperature'];
    this.selectDefaultValues();
    this.changeInvestor(this.data.investor);
  }

  selectDefaultValues() {
    if (isNil(this.data.id)) {
      this.parameters.fundRaisingStatus.forEach((fundRaisingStatus: any) => {
        if (fundRaisingStatus.defaultValue) {
          this.FROpportunity.fundRaisingStatus = fundRaisingStatus;
        }
      });
    }
  }

  setName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  initializeLeadContactDisplayField() {
    this.FROpportunity.leadContacts.map((contact) => {
      contact.name = `${contact.firstName} ${contact.lastName}`;
    });
  }

  checkFRExistence() {
    if (
      this.originalFROpportunity.investorId == this.FROpportunity.investor?.id &&
      this.originalFROpportunity.fundNameId == this.FROpportunity.fundName?.id
    ) {
      this.state.fundInvestorCombinationExist = false;
      return;
    }
    if (
      !isNil(this.FROpportunity.fundName) &&
      !isNil(this.FROpportunity.investor) &&
      isNil(this.FROpportunity.investorVehicle)
    ) {
      this.fundRaisingOpportunityService
        .checkFundRaisingExistenceByFundIdAndInvestorId(this.FROpportunity.fundName.id, this.FROpportunity.investor.id)
        .subscribe((res) => {
          this.state.fundInvestorCombinationExist = res['exist'] == 1;
        });
    }

    if (
      !isNil(this.FROpportunity.fundName) &&
      !isNil(this.FROpportunity.investor) &&
      !isNil(this.FROpportunity.investorVehicle)
    ) {
      this.fundRaisingOpportunityService
        .checkFundRaisingExistenceByFundIdInvestorIdAndVehicleId(
          this.FROpportunity.fundName.id,
          this.FROpportunity.investor.id,
          this.FROpportunity.investorVehicle.id,
        )
        .subscribe((res) => {
          this.state.fundInvestorCombinationExist = res['exist'] == 1;
        });
    }
  }
  changeInvestor(event: any) {
    if (this.data.investorVehicleRelated) {
      this.parameters.vehicles = event.investorVehicle;
    } else {
      this.investorsService.getVehiclesParameters(event.id).subscribe((res) => (this.parameters.vehicles = res));
    }
  }

  changeInvestorVehicule(event: any) {
    this.FROpportunity.investorVehicle = null;
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  groupInvestors(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    let itemGroup: SelectItemGroup = {
      label: SearchableEntityEnum.INVESTOR,
      items: [],
    };
    for (let entity of serchResults) {
      itemGroup.items.push(entity);
    }
    if (itemGroup.items.length > 0) selectedItemGroups.push(itemGroup);
    return selectedItemGroups;
  }
}
