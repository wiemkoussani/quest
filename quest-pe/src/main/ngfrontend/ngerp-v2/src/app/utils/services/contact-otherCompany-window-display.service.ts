import { EventEmitter, Injectable } from '@angular/core';
import { NotificationStatusEnum, WindowDisplayDirectiveConfiguration, AfricInvestEntityDto } from 'models-lib';
import { ADD_COMPANY_CONFIG } from '../components/add-company/company.config';
import { INTRO_CONFIG_COMPANY, INTRO_CONFIG_CONTACT, WindowConfigService, WindowService } from 'window-lib';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { SUMMARIZED_CONTACT_CONFIG } from '../components/add-summarized-contact/summarized-contact.config';
import { AddSummarizedContactComponent } from '../components/add-summarized-contact/add-summarized-contact.component';
import { AddUserProfileComponent } from '../../profile/components/add-user-profile/add-user-profile.component';
import { ADD_MEDIUM, ADD_USER_PROFILE_CONFIG } from '../../profile/profile.config';
import { AddCompanyProfileComponent } from '../../profile/components/add-company-profile/add-company-profile.component';
import { TranslateService } from '@ngx-translate/core';
import { GlobalMessageService } from './global-message.service';

@Injectable({
  providedIn: 'root',
})
export class ContactOtherCompanyWindowDisplayService {
  dataInput: WindowDisplayDirectiveConfiguration;
  entity: any;
  relatedEntity: any;
  entityChange: EventEmitter<any> = new EventEmitter();
  componentName: any;

  constructor(
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  onclick() {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    if (this.dataInput.type == 'OTHER_COMPANY') {
      this.windowService
        .openWindowDeprecated(
          AddCompanySummaryComponent,
          { category: { category: 'OTHER', value: 'Other' }, isQuickAddOtherCompany: true },
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
        )
        .then((otherCompanyWindow) => {
          otherCompanyWindow.onDataChange.subscribe((company) => {
            let entry: any = {};
            entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
            this.dataInput.complexity == 'Multiple' ? this.handleMultipleEntries(entry) : this.entityChange.emit(entry);
          });
        });
    }

    if (this.dataInput.type == 'CONTACT') {
      let data = null;
      let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
      windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
      if (this.relatedEntity) {
        let africinvestEntityDto: AfricInvestEntityDto = new AfricInvestEntityDto();
        africinvestEntityDto.id = this.relatedEntity.id;
        africinvestEntityDto.name = this.relatedEntity.name;
        data = { employedBy: africinvestEntityDto };
      }
      this.windowService
        .openWindowDeprecated(
          AddSummarizedContactComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CONTACT),
        )
        .then((window) => {
          window.onDataChange.subscribe((contact) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Contact has been saved successfully',
              'Success',
            );
            let entry: any = {};
            entry = { id: contact.id, name: `${contact.firstName} ${contact.lastName}`, type: 'CONTACT' };
            this.dataInput.complexity == 'Multiple' ? this.handleMultipleEntries(entry) : this.entityChange.emit(entry);
          });
        });
    }

    if (this.dataInput.type == 'USER_PROFILE') {
      this.windowService
        .openWindowDeprecated(
          AddUserProfileComponent,
          null,
          this.windowConfigService.createConfig(ADD_USER_PROFILE_CONFIG, this.componentName.ADD_USER_PROFILE),
        )
        .then((window) => {
          window.onDataChange.subscribe((userProfile) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'User profile  has been saved successfully',
              'Success',
            );
            let entry: any;
            entry = userProfile;
            this.dataInput.complexity == 'Multiple' ? this.handleMultipleEntries(entry) : this.entityChange.emit(entry);
          });
        });
    }

    if (this.dataInput.type == 'COMPANY_PROFILE') {
      this.windowService
        .openWindowDeprecated(
          AddCompanyProfileComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_COMPANY_PROFILE),
        )
        .then((window) => {
          window.onDataChange.subscribe((companyProfile) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Company profile  has been saved successfully',
              'Success',
            );
            let entry: any;
            entry = companyProfile;
            this.dataInput.complexity == 'Multiple' ? this.handleMultipleEntries(entry) : this.entityChange.emit(entry);
          });
        });
    }

    if (this.dataInput.type == 'INVESTOR_COMPANY') {
      this.windowService
        .openWindowDeprecated(
          AddCompanySummaryComponent,
          { category: { category: 'INVESTOR', value: 'Investor' }, isQuickAddOtherCompany: true },
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_INVESTOR_COMPANY),
        )
        .then((investorCompanyWindow) => {
          investorCompanyWindow.onDataChange.subscribe((company) => {
            let entry: any = {};
            entry = { id: company.id, name: company.name, companyType: company.companyType, type: 'INVESTOR_COMPANY' };
            this.dataInput.complexity == 'Multiple' ? this.handleMultipleEntries(entry) : this.entityChange.emit(entry);
          });
        });
    }

    if (this.dataInput.type == 'DEAL_COMPANY') {
      this.windowService
        .openWindowDeprecated(
          AddCompanySummaryComponent,
          {
            category: { category: 'DEAL', value: 'Deal' },
            isQuickAddDealCompany: true,
            isQuickAddOtherCompany: false,
            addedFromDeal: true,
          },
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_DEAL_COMPANY),
        )
        .then((dealCompanyWindow) => {
          dealCompanyWindow.onDataChange.subscribe((company) => {
            this.dataInput.complexity == 'Multiple'
              ? this.handleMultipleEntries(company)
              : this.entityChange.emit(company);
          });
        });
    }
  }
  handleMultipleEntries(entry) {
    this.entity = [...this.entity, entry];
    this.entityChange.emit(this.entity);
  }
}
