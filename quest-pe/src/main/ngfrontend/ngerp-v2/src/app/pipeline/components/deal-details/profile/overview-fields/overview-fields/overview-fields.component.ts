import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import {
  OverviewMainterms,
  WindowDisplayConfiguration,
  TagParameters,
  AfricinvestEntity,
  Document,
  InvestmentEntity,
} from 'models-lib';
import { CompanySize } from '../../../../../models/overview/company-size';
import { Multiples } from '../../../../../models/overview/multiples';
import { DealInfo } from '../../../../../models/overview/deal-info';
import { OverviewFieldsState } from '../../../../../models/overview-fields-state';
import { FeatureToggleService } from '../../../../../../utils/services/feature-toggle.service';
import { COMMITTEE_ADD_CONFIG } from '../../../../../../committee-meeting/committee-meeting.config';
import { AddOtherOperationTypeComponent } from '../../add-other-operation-type/add-other-operation-type.component';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';
import { isNil } from 'lodash';
import { SearchService } from '../../../../../../utils/services/search.service';
import { OverviewParameters } from '../../../../../models/overview-parameters';
import { CashInOut } from '../../../../../models/overview/cash-in-out';
import { MainInformations } from '../../../../../models/overview/main-informations';
import { CompanyProfile } from '../../../../../models/overview/company-profile';
import { AutoComplete } from 'primeng/autocomplete';
import { CompanyService } from '../../../../../../company/services/company.service';
import { noop } from 'rxjs';
import { SearchDirective, SMALL } from 'utils-lib';
import { UploadService } from '../../../../../../utils/services/upload.service';
import { PredominantSectorSelectionComponent } from 'company-deal-lib';
import { ActiveFundsService } from 'src/app/fund/services/active-funds.service';

@Component({
  selector: 'app-overview-fields',
  templateUrl: './overview-fields.component.html',
  styleUrls: ['./overview-fields.component.css'],
})
export class OverviewFieldsComponent implements OnInit {
  @Input() data: any = {};
  @Input() keys: any = {};
  @Input() overviewFieldsState: OverviewFieldsState;
  @Input() submitted: boolean;

  @Input() overviewMainTerms: OverviewMainterms;
  @Output() overviewMainTermsUpdated: EventEmitter<any> = new EventEmitter();
  @Output() invalidOverviewMainTermsSave: EventEmitter<any> = new EventEmitter();
  @Output() invalidCountryOfOperationPercentage: EventEmitter<any> = new EventEmitter();

  invalidFRInvThesis: boolean = false;
  invalidFRUseFund: boolean = false;
  invalidFRIdentRisk: boolean = false;

  @Input() companySize: CompanySize;
  @Output() companySizeUpdated: EventEmitter<any> = new EventEmitter();

  @Input() multiples: Multiples;
  @Output() multiplesUpdated: EventEmitter<any> = new EventEmitter();
  @Output() invalidMultiplesSave: EventEmitter<any> = new EventEmitter();

  invalidFRComment: boolean = false;

  @Input() dealInfo: DealInfo;
  @Output() dealInfoUpdated: EventEmitter<any> = new EventEmitter();
  @Output() invalidDealInfoSave: EventEmitter<any> = new EventEmitter();
  @ViewChild('schDirective', { static: false }) schDirective: SearchDirective;

  invalidComment: boolean = false;
  invalidReasonOfRejection: boolean = false;
  @Input() cashInOut: CashInOut;
  @Output() cashInOutUpdated: EventEmitter<any> = new EventEmitter();

  @Input() mainInformations: MainInformations;
  @Output() mainInformationsUpdated: EventEmitter<any> = new EventEmitter();

  @Input() companyProfile: CompanyProfile;
  @Output() companyProfileUpdated: EventEmitter<any> = new EventEmitter();
  @Output() invalidCompanyProfileSave: EventEmitter<any> = new EventEmitter();

  @Input() canUpdateOwnerField: boolean = false;
  @Input() showFundInChargeForCoinv: boolean = false;
  invalidFRCompanyDescription: boolean = false;

  isImageLoading: boolean;
  companyLogoPicture: string | ArrayBuffer;
  companyLogoDoc: Document;
  tagParam: TagParameters = new TagParameters();
  addedTags: number;
  @ViewChild('autoComplete') autoComplete: AutoComplete;
  isDuplicateName: boolean;
  isDuplicateShortName: boolean = false;
  editedCompanyName: any;
  editedCompanyShortName: any;
  showWebsiteSection: boolean;
  websiteLink: any;
  showDrpBoxLinkSection: boolean = false;
  dropboxLink: string;
  validSectorsPer: boolean = true;
  sectors: any[] = [];
  groupIndustry: any[] = [];
  subIndustry: any[] = [];
  industry: any[] = [];

  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  translateData: any;
  regex = new RegExp(' ', 'g');
  revenueTitle: string = 'COMPANY.REVENUE';
  ebitdaTitle: string = 'COMPANY.EBITDA';
  parameters: OverviewParameters = new OverviewParameters();
  isDuplicatedCompanyId: boolean = false;
  oldCompanyIdentifier: string = '';
  fundList: any[];

  investmentEntities: any[] = [];

  constructor(
    public featureToggleService: FeatureToggleService,
    private windowService: WindowService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    public searchService: SearchService,
    private companyService: CompanyService,
    private uploadService: UploadService,
    private confirmationDialogService: ConfirmationDialogService,
    private fundService: ActiveFundsService,
  ) {
    this.translateService.get('EDIT_DEAL_COMPANY_OVERVIEW').subscribe((res) => (this.translateData = res));
  }

  ngOnInit(): void {
    if (!isNil(this.data.revenueTitle)) this.revenueTitle = this.data.revenueTitle;
    if (!isNil(this.data.ebitdaTitle)) this.ebitdaTitle = this.data.ebitdaTitle;
    if (!isNil(this.data.parameters)) this.parameters = this.data.parameters;
    this.sortByPropertyName(this.parameters.countryHQ, 'name');
    if (!isNil(this.companyProfile)) this.editedCompanyName = this.companyProfile.name;
    if (!isNil(this.companyProfile)) this.editedCompanyShortName = this.companyProfile.shortName;
    this.websiteLink = this.companyProfile?.website != null ? this.companyProfile.website : '';
    this.getFundList();
    this.investmentEntities = [this.mainInformations.firstInvestmentEntity];
    if (this.mainInformations.coInvestmentEntities) {
      this.investmentEntities.push(...this.mainInformations.coInvestmentEntities);
    }
  }

  getFundList() {
    this.fundService.getFundList().subscribe((res) => {
      this.fundList = res;
    });
  }

  ngAfterViewInit() {
    this.getCompanyLogo();
  }

  sortByPropertyName<T>(items: T[], propertyName: keyof T): T[] {
    return items.sort((a, b) => {
      const aValue = a[propertyName];
      const bValue = b[propertyName];

      if (typeof aValue === 'string' && typeof bValue === 'string') {
        return aValue.trim().localeCompare(bValue.trim());
      }

      return 0;
    });
  }

  getCompanyLogo() {
    console.log(this.data.companyLogo);
    if (this.data.companyLogo != null && this.data.companyLogo.length === 1) {
      this.companyLogoDoc = this.data.companyLogo[0];
      this.getImageFromService(this.companyLogoDoc.id);
    }
  }

  getImageFromService(imgId: number) {
    if (imgId != null) {
      this.isImageLoading = true;
      this.uploadService.downloadFile(imgId).subscribe(
        (data) => {
          this.createImageFromBlob(data);
          this.isImageLoading = false;
        },
        (error) => {
          this.isImageLoading = false;
        },
      );
    }
  }

  createImageFromBlob(image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.companyLogoPicture = reader.result;
      },
      false,
    );
    if (image) {
      reader.readAsDataURL(image);
    }
  }

  updateOverviewMainTerms() {
    this.overviewMainTermsUpdated.emit(this.overviewMainTerms);
    this.invalidOverviewMainTermsSave.emit(this.invalidFRUseFund || this.invalidFRInvThesis || this.invalidFRIdentRisk);
  }

  emitInvalidCountryOfOperationPercentage(event) {
    this.invalidCountryOfOperationPercentage.emit(event);
  }

  updateCompanySize() {
    this.companySizeUpdated.emit(this.companySize);
  }

  updateMultiples() {
    this.multiplesUpdated.emit(this.multiples);
    this.invalidMultiplesSave.emit(this.invalidFRComment);
  }

  updateDealInfo() {
    this.dealInfoUpdated.emit(this.dealInfo);
    this.invalidDealInfoSave.emit(this.invalidComment || this.invalidReasonOfRejection);
  }

  updateCashInOut() {
    this.cashInOutUpdated.emit(this.cashInOut);
  }

  updateMainInformations() {
    this.mainInformationsUpdated.emit(this.mainInformations);
  }

  updateCompanyProfile() {
    this.companyProfileUpdated.emit(this.companyProfile);
    this.invalidCompanyProfileSave.emit({
      invalidFRCompanyDescription: this.invalidFRCompanyDescription,
      validSectorsPer: this.validSectorsPer,
      isDuplicateShortName: this.isDuplicateShortName,
    });
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onSelectOperationType(event) {
    if (event.value.type == 'OTHER') {
      const windowConfig = this.windowConfigService.createConfig(
        COMMITTEE_ADD_CONFIG,
        this.translateData.ADD_OTHER_OPERATION_TYPE,
      );

      this.dealInfo.operationType = null;
      this.windowService
        .openWindowDeprecated(AddOtherOperationTypeComponent, { type: 'OTHER_OPERATION_TYPE' }, windowConfig)
        .then((addWindow) => {
          addWindow.onDataChange.subscribe((res) => {
            this.dealInfo.operationType = res;
          });
        });
    }
  }
  /********* Company profile *********/

  transformTagToTagObject(event) {
    if (this.tagParam.newTag) {
      let item = new AfricinvestEntity();
      if (
        this.tagParam.newTag.startsWith('#') &&
        !this.tagParam.filteredTag.find((el) => el.name == this.tagParam.newTag) &&
        !this.companyProfile.tags.find((el) => el.name == this.tagParam.newTag)
      ) {
        item.name = this.tagParam.newTag;
        item.type = '5'; //{ id: null, name: this.relatedToParam.newTag, type: 5 };
        this.companyProfile.tags.push(item);
        if (this.companyProfile.tags.length - this.addedTags > 1) this.companyProfile.tags.pop();
        this.addedTags = this.companyProfile.tags.length;

        this.tagParam.newTag = null;
        this.autoComplete.multiInputEl.nativeElement.value = '';
      }
    }
  }

  search(event) {
    let aux: any[] = [];
    this.searchService.foundTags(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.tagParam.filteredTag = [...aux];
    });
    this.tagParam.newTag = event.query;
  }

  unSelectTag(event) {
    if (this.tagParam.tag && event.id == this.tagParam.tag.id) {
      let tbl: any[] = [];
      let tag = this.tagParam.tag;
      tag.type = this.tagParam.tag.type;
      tbl.push(tag);
      this.companyProfile.tags.map((entry) => {
        tbl.push(entry);
      });
      this.companyProfile.tags = [];
      this.companyProfile.tags = [...tbl];
    }
  }
  checkNameExistence() {
    if (this.companyProfile.name.length > 0)
      this.companyService.checkCompanyNameExistence(this.companyProfile.name).subscribe((res) => {
        this.isDuplicateName = res.result;
      });
  }
  verifyNameExistence() {
    this.companyProfile.name.toLowerCase() == this.editedCompanyName?.toLowerCase()
      ? (this.isDuplicateName = false)
      : this.checkNameExistence();
  }

  verifyShortNameExistence() {
    this.companyProfile.shortName.toLowerCase() == this.editedCompanyShortName?.toLowerCase()
      ? (this.isDuplicateShortName = false)
      : this.validateShortNameExistence();
  }

  validateShortNameExistence() {
    if (!isNil(this.companyProfile.shortName) && this.companyProfile.shortName.length > 0)
      this.companyService.checkCompanyShortNameExistence(this.companyProfile.shortName).subscribe((res) => {
        this.isDuplicateShortName = res.result;
      });
  }

  showLinkSection() {
    this.showWebsiteSection = true;
    this.websiteLink = this.companyProfile.website != null ? this.companyProfile.website : '';
  }

  saveLink() {
    this.companyProfile.website =
      this.websiteLink.length != 0
        ? this.websiteLink.startsWith('http://') || this.websiteLink.startsWith('https://')
          ? this.websiteLink
          : `http://${this.websiteLink}`
        : null;
    this.showWebsiteSection = false;
    this.updateCompanyProfile();
  }
  showDpBoxLinkSection() {
    this.showDrpBoxLinkSection = true;
    this.dropboxLink = this.companyProfile.dropboxLink != null ? this.companyProfile.dropboxLink : '';
  }

  saveDrpBoxLink() {
    this.companyProfile.dropboxLink =
      this.dropboxLink.length != 0
        ? this.dropboxLink.startsWith('http://') || this.dropboxLink.startsWith('https://')
          ? this.dropboxLink
          : `http://${this.dropboxLink}`
        : null;
    this.showDrpBoxLinkSection = false;
    this.updateCompanyProfile();
  }

  unSelectSector() {
    let newIndustries: any[] = [];
    this.companyProfile.sector.forEach((element) => {
      element.groupIdustries.forEach((indus) => {
        if (this.companyProfile.groupIndustry.find((el) => el.id == indus.id)) {
          newIndustries.push(indus);
        }
      });
    });
    this.companyProfile.groupIndustry = newIndustries;
  }
  getSectors() {
    this.sectors = [];
    this.parameters.sectors.map((sec) => {
      this.sectors.push(sec);
    });
  }
  getGroupIndustry() {
    this.groupIndustry = [];
    console.log('companysector==>', this.companyProfile.sector);
    this.companyProfile.sector.map((sec) => {
      sec.groupIdustries.map((element) => {
        this.groupIndustry.push(element);
      });
    });
    this.groupIndustry = [...this.groupIndustry];
  }

  getIndustries() {
    if (this.companyProfile.groupIndustry.length > 0) {
      this.industry = [];
      this.companyProfile.groupIndustry.map((sec) => {
        sec.industries.forEach((element) => {
          this.industry.push(element);
        });
      });
    }
  }

  getSubIndustry() {
    this.subIndustry = [];
    this.companyProfile.industry.map((sec) => {
      if (sec.subIdustries) {
        sec.subIdustries.forEach((element) => {
          this.subIndustry.push(element);
        });
      }
    });
  }

  updateSector() {
    let sector: any[] = [];
    let groupIndustry: any[] = [];
    let industry: any[] = [];
    let subIndustry: any[] = [];
    this.parameters.sectors.forEach((element) => {
      if (this.companyProfile.sector.find((el) => el.id == element.id)) {
        sector.push(element);
        if (element.groupIdustries != undefined) {
          element.groupIdustries.forEach((child) => {
            if (this.companyProfile.groupIndustry.find((el) => el.id == child.id)) {
              groupIndustry.push(child);
            }
            child.industries.forEach((indus) => {
              if (this.companyProfile.industry.find((el) => el.id == indus.id)) {
                industry.push(indus);
              }
              indus.subIdustries.forEach((subIndusty) => {
                if (this.companyProfile.subIndustry.find((el) => el.id == subIndusty.id)) {
                  subIndustry.push(subIndusty);
                }
              });
            });
          });
        }
      }
    });
    this.companyProfile.sector = sector;
    this.companyProfile.groupIndustry = groupIndustry;
    this.companyProfile.industry = industry;
    this.companyProfile.subIndustry = subIndustry;
    this.updateCompanyProfile();
  }
  searchName(event) {
    console.log(this.parameters);
    this.schDirective.syncSearch(event, this.parameters.operationTypes, 'value');
    this.schDirective.searchResults.push({ value: 'other', type: 'OTHER' });
  }

  handleCompanyLogo(event) {
    this.companyLogoPicture = event?.croppedImage;
    this.companyLogoDoc = event?.imageDto;
    this.companyProfile.companyLogo = this.companyLogoDoc;
  }
  selectPredominantSector(sectorsType: string) {
    let sectors: any[];
    let selectedSectorId: number;
    if (sectorsType == 'Primary Sectors') {
      console.log(this.companyProfile);
      sectors = this.companyProfile.sector;
      selectedSectorId = this.companyProfile.predominantPrimarySectorId;
    } else if (sectorsType == 'Secondary Sectors') {
      sectors = this.companyProfile.groupIndustry;
      selectedSectorId = this.companyProfile.predominantSecondarySectorId;
    }
    this.windowService
      .openWindow(
        PredominantSectorSelectionComponent,
        { sectors, selectedSectorId },
        this.windowConfigService.createConfig(SMALL, 'Predominant Sector Selection'),
      )
      .then((templateListEditMode) => {
        templateListEditMode.onDataChange.subscribe((res) => {
          if (sectorsType == 'Primary Sectors') {
            this.companyProfile.predominantPrimarySectorId = res.selectedSectorId;
          } else if (sectorsType == 'Secondary Sectors') {
            this.companyProfile.predominantSecondarySectorId = res.selectedSectorId;
          }
        });
      });
  }

  isPrimaryPredominantSector(sector: any) {
    return sector.id === this.companyProfile.predominantPrimarySectorId;
  }

  isSecondaryPredominantSector(sector: any) {
    return sector.id === this.companyProfile.predominantSecondarySectorId;
  }

  setPredominantPrimarySectorIdToNull() {
    const predominantSector = this.companyProfile.sector.find(
      (sector) => sector.id === this.companyProfile.predominantPrimarySectorId,
    );
    if (predominantSector === undefined) {
      this.companyProfile.predominantPrimarySectorId = null;
    }
  }

  setPredominantSecondarySectorIdToNull() {
    const predominantSector = this.companyProfile.groupIndustry.find(
      (sector) => sector.id === this.companyProfile.predominantSecondarySectorId,
    );
    if (predominantSector === undefined) {
      this.companyProfile.predominantSecondarySectorId = null;
    }
  }
  companyIdChanged(event) {
    if (event != '' && this.oldCompanyIdentifier != event && !isNil(event)) {
      this.companyService.checkCompanyIdExistence(event).subscribe((res) => {
        this.isDuplicatedCompanyId = res.result;
      });
    } else {
      this.isDuplicatedCompanyId = false;
      this.companyProfile.uniqueIdentifier = null;
    }
  }

  updateCompanyNameAndShortName(event) {
    const position: number = isNil(this.companyProfile.name) ? 0 : this.companyProfile.name.indexOf('-');

    if (position !== -1 && position !== 0)
      this.companyProfile.name =
        event == ''
          ? this.companyProfile.name.substring(0, position)
          : `${this.companyProfile.name.substring(0, position)}-${event}`;
    else if (position === 0) this.companyProfile.name = event == '' ? event : `-${event}`;
    else if (position === -1)
      this.companyProfile.name = event == '' ? this.companyProfile.name : `${this.companyProfile.name}-${event}`;

    const index: number = isNil(this.companyProfile.shortName) ? 0 : this.companyProfile.shortName.indexOf('-');

    if (index !== -1 && index !== 0)
      this.companyProfile.shortName =
        event == ''
          ? this.companyProfile.shortName.substring(0, index)
          : `${this.companyProfile.shortName.substring(0, index)}-${event}`;
    else if (index === 0) this.companyProfile.shortName = event == '' ? event : `-${event}`;
    else if (index === -1)
      this.companyProfile.shortName =
        event == '' ? this.companyProfile.shortName : `${this.companyProfile.shortName}-${event}`;

    this.validateShortNameExistence();
    this.checkNameExistence();
  }

  updateCompanyShortName() {
    const position: number = this.companyProfile.name.indexOf('-');

    if (position !== -1) {
      const index: number = this.companyProfile.shortName.indexOf('-');
      if (index !== -1)
        this.companyProfile.shortName =
          this.companyProfile.shortName.substring(0, index) + this.companyProfile.name.substring(position);
      else this.companyProfile.shortName = this.companyProfile.shortName + this.companyProfile.name.substring(position);
    } else {
      const index: number = this.companyProfile.shortName.indexOf('-');
      if (index !== -1) this.companyProfile.shortName = this.companyProfile.shortName.substring(0, index);
    }
  }

  updateCompanyName() {
    const position: number = this.companyProfile.shortName.indexOf('-');

    if (position !== -1) {
      const index: number = this.companyProfile.name.indexOf('-');
      if (index !== -1)
        this.companyProfile.name =
          this.companyProfile.name.substring(0, index) + this.companyProfile.shortName.substring(position);
      else this.companyProfile.name = this.companyProfile.name + this.companyProfile.shortName.substring(position);
    } else {
      const index: number = this.companyProfile.name.indexOf('-');
      if (index !== -1) this.companyProfile.name = this.companyProfile.name.substring(0, index);
    }
  }

  updateCompanyUniqueIdentifier() {
    const position: number = this.companyProfile.name.indexOf('-');

    if (position !== -1) this.companyProfile.uniqueIdentifier = this.companyProfile.name.substring(position + 1);
    else this.companyProfile.uniqueIdentifier = null;
    this.companyIdChanged(this.companyProfile.uniqueIdentifier);
  }

  updateInvestmentTicketFCY(event, investment) {
    investment.initialTicket = event;
    if (this.mainInformations.exchangeRate != null) {
      investment.initialTicketLcy = investment.initialTicket * this.mainInformations.exchangeRate;
    }
  }
  updateInvestmentTicketLCY(event, investment) {
    investment.initialTicketLcy = event;
    if (this.mainInformations.exchangeRate != null) {
      investment.initialTicket = investment.initialTicketLcy / this.mainInformations.exchangeRate;
    }
  }

  updateInvestmentInvestmentSizeLCY(event, investment) {
    investment.investmentSizeLcy = event;
    if (this.mainInformations.exchangeRate != null) {
      investment.investmentSize = investment.investmentSizeLcy / this.mainInformations.exchangeRate;
    }
  }
  updateInvestmentInvestmentSizeFCY(event, investment) {
    investment.investmentSize = event;
    if (this.mainInformations.exchangeRate != null) {
      investment.investmentSizeLcy = investment.investmentSize * this.mainInformations.exchangeRate;
    }
  }

  deleteInvestmentEntity(investment) {
    this.mainInformations.coInvestmentEntities = this.mainInformations.coInvestmentEntities.filter(
      (invest) => invest != investment,
    );
    this.investmentEntities = [
      this.mainInformations.firstInvestmentEntity,
      ...this.mainInformations.coInvestmentEntities,
    ];
    this.updateMainInformations();
  }
  addInvestmentEntity() {
    let investment = new InvestmentEntity();
    this.investmentEntities.push(investment);
    this.mainInformations.coInvestmentEntities.push(investment);
    this.updateMainInformations();
  }
}
