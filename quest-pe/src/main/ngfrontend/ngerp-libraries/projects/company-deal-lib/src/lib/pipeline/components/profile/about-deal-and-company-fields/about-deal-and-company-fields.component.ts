//Angular Dependencies
import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  Inject,
  Input,
  OnChanges,
  OnInit,
  Optional,
  Output,
  Renderer2,
  ViewChild,
} from '@angular/core';
import { isNil } from 'lodash';
import { noop, Observable, of } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { AutoComplete } from 'primeng/autocomplete';

//Models
import {
  AboutCompanyParameters,
  AboutCompanyState,
  AboutDealViewModel,
  AfricinvestEntity,
  CompanyDetails,
  DealCheckDto,
  DealDetails,
  DocumentInfo,
  InvestmentEntity,
  TableFilterConfig,
  TagParameters,
  TaskFormFields,
  WindowDisplayConfiguration,
} from 'models-lib';
import { CustomSearchEntityEnum, SMALL } from 'utils-lib';
import { WindowConfigService, WindowService } from 'window-lib';

import { PipelineServiceInterface } from '../../../../interfaces/pipeline-service.interface';
import { UploadServiceInterface } from '../../../../interfaces/upload-service.interface';
import { CompanyServiceInterface } from '../../../../interfaces/company-service.interface';
import { AboutDealAndCompanyFieldsServiceInterface } from '../../../../interfaces/about-deal-and-company-fields-service.interface';
import { SearchServiceInterface } from '../../../../interfaces/search-service.interface';
import { AboutTheCompanyServiceInterface } from '../../../../interfaces/about-the-company-service.interface';
import { FeatureToggleServiceInterface } from '../../../../interfaces/feature-toggle-service.interface';
import { ParameterStorageServiceInterface } from '../../../../interfaces/parameter-storage-service.interface';
import { DealServiceInterface } from '../../../../interfaces/deal-service.interface';
import { PredominantSectorSelectionComponent } from '../predominant-sector-selection/predominant-sector-selection.component';

@Component({
  selector: 'app-about-deal-and-company-fields',
  templateUrl: './about-deal-and-company-fields.component.html',
  styleUrls: ['./about-deal-and-company-fields.component.css'],
})
export class AboutDealAndCompanyFieldsComponent implements OnInit, AfterViewInit, OnChanges {
  @Input() data: any;
  @Input() dealDetails?: DealDetails = new DealDetails();
  @Input() aboutDealParameters: any;
  @Input() isReadOnly: boolean = false;
  @Input() editCompanyProfileMode: boolean = false;
  @Input() unfilledKeys: any = {};
  grantCompany = 'GRANT';

  @Output() dealUpdated: EventEmitter<any> = new EventEmitter();
  inputValidationState = {
    isValidSourceName: true,
    isValidFRInvThesis: true,
    isValidFRSrcCtxt: true,
    isValidFRUseFund: true,
    isValidFRIdentRisk: true,
    isValidFRSoughtTrans: true,
    isValidFRDescApprTrans: true,
    isValidFRComment: true,
    isValidCompanyName: true,
    isValidShortName: true,
    isValidAlias: true,
    isValidAddress: true,
    isValidFRBusinessDesc: true,
    isValidFRIndShareholding: true,
    isValidIdentYear: true,
  };

  totalByConfig: Map<string, any> = new Map();
  windowDisplayConfig: WindowDisplayConfiguration;
  viewModel: AboutDealViewModel = new AboutDealViewModel();
  equalInvestmentEntities: boolean = false;
  @Input() submitted: boolean = false;
  showDrpBoxLinkSection: boolean = false;
  dealCheckDto: DealCheckDto = new DealCheckDto();
  taskFormFields: TaskFormFields;
  iCAproval: any = [];
  subICApproval: any = [];
  isFillMandatoryMode = false;
  icApprovals: any[] = [];
  deal: any = [];
  dynamicDealMainTerm: any = [];
  taskId: number;
  viewMode: boolean = false;
  countriesOfOperations: any[] = [];
  isPrepared: boolean = false;
  contactList: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT];
  isOtherLegalForm: boolean = false;

  // about company inputs
  @ViewChild('autoComplete') autoComplete: AutoComplete;
  @Input() company?: CompanyDetails = new CompanyDetails();
  @Input() revisionId?: number;
  @Input() init = false;
  @Input() companyLogoPicture: string | ArrayBuffer;
  @Input() overviewFieldState: any;

  @Output() companyUpdated: EventEmitter<any> = new EventEmitter();

  aboutCompanyParameters: AboutCompanyParameters = new AboutCompanyParameters();
  filterConfig: TableFilterConfig = new TableFilterConfig();
  companyStatus: any;
  websiteLink: string;
  state: AboutCompanyState = new AboutCompanyState();
  isOwner: boolean = true;
  addedTags: number;
  isDuplicatedShortName: boolean = false;
  validCustomFields: boolean = true;
  dropboxLink: string;
  isImageLoading: boolean;
  companyLogoDoc: DocumentInfo;
  tagParam: TagParameters = new TagParameters();
  oldCompanyName: string;
  oldCompanyShortName: string;
  firstOldCompanyName: string = '';
  firstOldCompanyShortName: string = '';
  firstOldSelectedInvestmentEntityId: number;
  items: any[] = [];
  ctkdSectors: any = [];
  sectors: any[];
  groupIndustry: any[];
  invalidCountriesPer: boolean;
  governorates: any[] = [];
  delegations: any[] = [];

  autocompleteEntries: { [key: string]: any } = {};
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  constructor(
    @Inject('PipelineService') private pipelineService: PipelineServiceInterface,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    @Optional() @Inject('UploadService') private uploadService: UploadServiceInterface,
    @Inject('CompanyService') private companyService: CompanyServiceInterface,
    @Inject('DealService') private dealService: DealServiceInterface,
    @Optional()
    @Inject('AboutDealAndCompanyFieldsService')
    protected aboutDealAndCompanyFieldsService: AboutDealAndCompanyFieldsServiceInterface,
    @Inject('SearchService') public searchService?: SearchServiceInterface,
    @Inject('AboutTheCompanyService') private aboutCompanyService?: AboutTheCompanyServiceInterface,
    @Inject('FeatureToggleService') public featureToggleService?: FeatureToggleServiceInterface,
    @Inject('ParameterStorageService') private parameterStorageService?: ParameterStorageServiceInterface,
  ) {
    this.totalByConfig.set('Fcy', { firstValue: 'eqFcy', secondValue: 'quasiEqFcy', total: 0 });
    this.totalByConfig.set('Lcy', { firstValue: 'eqLcy', secondValue: 'quasiEqLcy', total: 0 });
    this.totalByConfig.set('CoFcy', { firstValue: 'coInvEqFcy', secondValue: 'coInvQuasiEqFcy', total: 0 });
    this.totalByConfig.set('CoLcy', { firstValue: 'coInvEqLcy', secondValue: 'coInvQuasiEqLcy', total: 0 });
    this.totalByConfig.set('FoFcy', { firstValue: 'eqFcy', secondValue: 'quasiEqFcy', total: 0 });
    this.totalByConfig.set('FoLcy', { firstValue: 'eqLcy', secondValue: 'quasiEqLcy', total: 0 });
    this.companyStatus = {
      IDENTIFIED: 'Identified Company',
      PIPELINE: 'Pipeline Company',
      IN_PORTFOLIO: 'In Portfolio Company',
      EXITED: 'Exited Company',
    };
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }
  ngOnChanges(): void {
    if (!this.init) {
      return;
    }
    this.initData();
    if (!isNil(this.data.relatedValidationTaskId) || !isNil(this.taskId)) {
      if (!isNil(this.dealDetails) && this.dealDetails.firstInvestmentEntity == null)
        this.dealDetails.firstInvestmentEntity = new InvestmentEntity();
      if (this.dealDetails?.dealOwners != null) {
        this.dealDetails.dealOwners.forEach((owner) => {
          owner.fullName = `${owner.firstName} ${owner.lastName}`;
        });
      }
      this.oldCompanyName = this.company.name;
      this.oldCompanyShortName = this.company.shortName;
      if (!isNil(this.company.companyOwners))
        this.company.companyOwners.forEach((owner) => {
          owner.name = `${owner.firstName} ${owner.lastName}`;
        });
    } else {
      this.initCompany();
      this.initDealDetails();
    }
    this.initCompanyAndDealParameters();
  }

  async ngOnInit() {
    await this.getCompanyParameters();
    this.intializeIsOtherLegalForm();
  }

  ngAfterViewInit(): void {
    if (!isNil(this.data.relatedValidationTaskId) || this.viewMode) {
      this.pipelineService.makeReadOnly(this['renderer'], this['elementRef']);
    }
  }

  initData() {
    this.taskId = this.data.taskId;
    this.viewMode = this.data.viewMode;
    this.isFillMandatoryMode = this.data.isFillMandatoryMode;
    this.isPrepared = true;
    this.countriesOfOperations = this.data.countriesOfOperations;
  }

  initDealDetails() {
    if (!isNil(this.data.deal)) {
      this.dealDetails = Object.assign(new DealDetails(), this.dealDetails);
      if (this.dealDetails?.dealOwners != null) {
        this.dealDetails.dealOwners.forEach((owner) => {
          owner.fullName = `${owner.firstName} ${owner.lastName}`;
        });
      }
      this.firstOldSelectedInvestmentEntityId = isNil(this.firstOldSelectedInvestmentEntityId)
        ? this.dealDetails.firstInvestmentEntity?.investmentEntity?.id
        : this.firstOldSelectedInvestmentEntityId;
    }
  }

  isCoInvestedDeal() {
    return !isNil(this.dealDetails.investmentType) ? this.dealDetails.investmentType.investmentType == 'COINV' : false;
  }

  createFullName = (o: any): any => {
    o.fullName = `${o.firstName} ${o.lastName}`;
    return o;
  };

  initCompanyAndDealParameters() {
    this.aboutDealParameters.investmentRange = this.parameterStorageService.dealOverviewParameters.investmentRange;
  }

  showSpvButton(): boolean {
    return !isNil(this.dealDetails.spv);
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  showDropBoxLinkSection() {
    this.showDrpBoxLinkSection = true;
    this.viewModel.dropboxLink = this.company.dropboxLink != null ? this.company.dropboxLink : '';
  }

  saveDropBoxLink(event) {
    this.company.dropboxLink =
      this.viewModel.dropboxLink.length != 0
        ? this.viewModel.dropboxLink.startsWith('http://') || this.viewModel.dropboxLink.startsWith('https://')
          ? this.viewModel.dropboxLink
          : `http://${this.viewModel.dropboxLink}`
        : null;
    this.showDrpBoxLinkSection = false;
    this.sendCompanyData(event);
  }

  changeInvestmentEntity() {
    console.log('changeInvestmentEntity');
    if (
      !isNil(this.dealDetails.firstInvestmentEntity.investmentEntity) &&
      !isNil(this.dealDetails.secondInvestmentEntity.investmentEntity)
    ) {
      this.equalInvestmentEntities =
        this.dealDetails.firstInvestmentEntity.investmentEntity.id ==
        this.dealDetails.secondInvestmentEntity.investmentEntity.id;
    }
  }

  calculateTotal = (firstOperator: number, secondOperator: number): number => {
    return (!isNil(firstOperator) ? firstOperator : 0) + (!isNil(secondOperator) ? secondOperator : 0);
  };

  getTotal(operation: string, followOnTotal?: boolean) {
    console.log(operation);

    this.totalByConfig.get(operation).total = this.calculateTotal(
      (followOnTotal ? this.dealDetails.followOnDeal : this.dealDetails)[this.totalByConfig.get(operation).firstValue],
      (followOnTotal ? this.dealDetails.followOnDeal : this.dealDetails)[this.totalByConfig.get(operation).secondValue],
    );
  }

  verifyDealNameExistence() {
    this.isCoInvestedDeal() ? this.checkCoInvDealExistence() : this.checkInitInvDealExistence();
  }

  checkCoInvDealExistence() {
    this.dealDetails.firstInvestmentEntity.investmentEntity.id == this.data.deal.fund.id &&
    this.dealDetails.secondInvestmentEntity.investmentEntity.id == this.data.deal.cofund.id
      ? (this.viewModel.isDuplicate = false)
      : this.checkDuplicateDeal();
  }

  checkInitInvDealExistence() {
    this.dealDetails.firstInvestmentEntity.investmentEntity.id == this.data.deal.fund?.id
      ? (this.viewModel.isDuplicate = false)
      : this.checkDuplicateDeal();
  }

  checkDuplicateDeal() {
    this.dealCheckDto.name = this.data.deal.company?.name;
    this.dealCheckDto.shortName = this.data.deal.company?.shortName;
    this.dealCheckDto.firstInvestmentId = this.dealDetails.firstInvestmentEntity.investmentEntity.id;
    this.dealCheckDto.secondInvestmentId = !isNil(this.data.deal.cofund)
      ? this.dealDetails.secondInvestmentEntity.investmentEntity.id
      : null;
    this.dealCheckDto.isCoInvestment = this.data.deal?.investmentType?.investmentType == 'COINV';
    if (
      this.dealDetails.statusOpportunity != 'REVALIDATION' ||
      this.dealDetails.firstInvestmentEntity.investmentEntity.id != this.firstOldSelectedInvestmentEntityId
    ) {
      this.aboutCompanyService
        .checkDealNameExistence(this.dealCheckDto)
        .pipe(switchMap((res) => of(res['result'])))
        .subscribe((res) => {
          this.viewModel.isDuplicate = res;
        });
    }
  }

  async getCompanyParameters() {
    let res = this.parameterStorageService.companyParameters;
    this.aboutCompanyParameters.monitoringCategories = res['monitoringCategories'];
    this.aboutCompanyParameters.financialSectors = res['financialSectors'];
    this.aboutCompanyParameters.africinvestSectors = res['africinvestSectors'];
    this.aboutCompanyParameters.OfficesInCharge = res['offices'];
    this.aboutCompanyParameters.countryHQ = this.getCountryHQ(res['countries']);
    this.aboutCompanyParameters.countryHQ.sort((a, b) => a.name.localeCompare(b.name));
    this.aboutCompanyParameters.eandsCategories = res['eAndsCategories'];
    this.aboutCompanyParameters.legalForms = res['legalForms'];
    this.aboutCompanyParameters.businessModelType = res['businessModelType'];
    this.aboutCompanyParameters.sectors = res['sectors'];
    this.aboutCompanyParameters.companyTypes =
      this.company?.category == 'OTHER' ? res['otherTypes'] : res['investorTypes'];
    res['currencies']
      .filter((ccy) => ccy.active == true)
      ?.map((currency) => this.aboutCompanyParameters.currencies.push(currency));
    this.initializeCompanySector();
    this.governorates = res['governorates'];
    this.getDelegationFromSelectedGovernorate();
  }

  initializeCompanySector() {
    this.company?.companySector?.map((sector, index) => {
      let sectorParam = this.aboutCompanyParameters.sectors.find((elt) => elt.id == sector.id);
      if (sectorParam != undefined) this.company.companySector[index] = sectorParam;
    });
  }

  getCountryHQ(countries: any): any[] {
    let cntryHq: any[] = [];
    countries.map((region) => {
      if (region.active) {
        if (region.subRegions.length != 0) {
          region.subRegions.map((subRegion) => {
            if (subRegion.active) {
              if (subRegion.countries.length != 0) {
                subRegion.countries.map((country) => {
                  if (country.active) {
                    cntryHq.push(country);
                  }
                });
              }
            }
          });
        }
      }
    });
    return cntryHq;
  }

  async initCompany() {
    this.oldCompanyName = this.company.name;
    this.oldCompanyShortName = this.company.shortName;

    this.firstOldCompanyName = this.firstOldCompanyName == '' ? this.company.name : this.firstOldCompanyName;
    this.firstOldCompanyShortName =
      this.firstOldCompanyShortName == '' ? this.company.shortName : this.firstOldCompanyShortName;

    if (!isNil(this.company.companyOwners))
      this.company.companyOwners.forEach((owner) => {
        owner.name = `${owner.firstName} ${owner.lastName}`;
      });
    this.addedTags = this.company.tags.length;
  }

  getCompanyAtSpecificRevision(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.companyService.getCompany(id);
    }
    return this.companyService.getCompanyAtSpecificRevision(id, revisionId);
  }

  getCompanyLogo() {
    if (this.company.companyLogo != null) {
      this.getImageFromService(this.company.companyLogo.id);
    }
  }

  getImageFromService(imgId: number, id?: number) {
    if (imgId != null) {
      this.isImageLoading = true;
      this.uploadService.downloadFile(imgId).subscribe(
        (data) => {
          this.createImageFromBlob(data);
          this.isImageLoading = false;
          if (imgId && id) {
            this.createImageFromBlob(data, id);
          }
        },
        (error) => {
          this.isImageLoading = false;
        },
      );
    }
  }
  createImageFromBlob(image: Blob, id?: number) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.companyLogoPicture = reader.result;
        if (id) {
          this.imageEntry[id] = reader.result;
        }
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  handleCompanyLogo(event) {
    this.companyLogoPicture = event?.croppedImage;
    this.companyLogoDoc = event?.imageDto;
    if (this.data?.data?.documentSource) {
      this.companyLogoDoc.documentSource = this.data.data.documentSource;
    }
    this.company.companyLogo = this.companyLogoDoc;
    this.sendCompanyData(null);
  }

  updateSectorTree(event) {
    this.ctkdSectors = [];
    this.ctkdSectors.push({ event, type: 'add' });
  }
  unSelectSector() {
    let newIndustries: any[] = [];
    this.company.companySector.forEach((element) => {
      element.groupIdustries.forEach((indus) => {
        if (this.company.groupIndustry.find((el) => el.id == indus.id)) {
          newIndustries.push(indus);
        }
      });
    });
    this.company.groupIndustry = newIndustries;
  }

  removeFromSectorTree(event) {
    this.ctkdSectors = [];
    this.ctkdSectors.push({ event, type: 'remove' });
  }

  getSectors() {
    this.sectors = [];
    this.aboutCompanyParameters.sectors.map((sec) => {
      this.sectors.push(sec);
    });
  }

  getGroupIndustry() {
    this.groupIndustry = [];
    this.company.companySector.map((sec) => {
      sec.groupIdustries.map((element) => {
        this.groupIndustry.push(element);
      });
    });
    this.groupIndustry = [...this.groupIndustry];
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
      this.company.tags.map((entry) => {
        tbl.push(entry);
      });
      this.company.tags = [];
      this.company.tags = [...tbl];
    }
  }
  transformTagToTagObject() {
    if (this.tagParam.newTag) {
      let item = new AfricinvestEntity();
      if (
        this.tagParam.newTag.startsWith('#') &&
        !this.tagParam.filteredTag.find((el) => el.name == this.tagParam.newTag) &&
        !this.company.tags.find((el) => el.name == this.tagParam.newTag)
      ) {
        item.name = this.tagParam.newTag;
        item.type = 'TAG';
        this.company.tags.push(item);
        if (this.company.tags.length - this.addedTags > 1) this.company.tags.pop();
        this.addedTags = this.company.tags.length;

        this.tagParam.newTag = null;
        this.autoComplete.multiInputEl.nativeElement.value = '';
      }
    }
  }

  showWebSiteLinkSection() {
    this.state.showWebsiteSection = true;
    this.websiteLink = this.company.website != null ? this.company.website : '';
  }

  saveWebSiteLink() {
    this.company.website =
      this.websiteLink.length != 0
        ? this.websiteLink.startsWith('http://') || this.websiteLink.startsWith('https://')
          ? this.websiteLink
          : `http://${this.websiteLink}`
        : null;
    this.state.showWebsiteSection = false;
    this.companyUpdated.emit(this.company);
  }

  verifyCompanyNameExistence($event) {
    if (this.company.statusOpportunity != 'REVALIDATION' || this.company.name != this.firstOldCompanyName)
      this.validateNameExistence($event);
  }

  verifyCompanyShortNameExistence(isName: boolean) {
    if (this.company.statusOpportunity != 'REVALIDATION' || this.company.shortName != this.firstOldCompanyShortName)
      this.validateSortNameExistence(isName);
  }

  updateCompanyShortName() {
    const position: number = this.company.name.indexOf('-');

    if (position !== -1) {
      const index: number = this.company.shortName.indexOf('-');
      if (index !== -1)
        this.company.shortName = this.company.shortName.substring(0, index) + this.company.name.substring(position);
      else this.company.shortName = this.company.shortName + this.company.name.substring(position);
    } else {
      const index: number = this.company.shortName.indexOf('-');
      if (index !== -1) this.company.shortName = this.company.shortName.substring(0, index);
    }
  }

  updateCompanyName() {
    const position: number = this.company.shortName.indexOf('-');

    if (position !== -1) {
      const index: number = this.company.name.indexOf('-');
      if (index !== -1)
        this.company.name = this.company.name.substring(0, index) + this.company.shortName.substring(position);
      else this.company.name = this.company.name + this.company.shortName.substring(position);
    } else {
      const index: number = this.company.name.indexOf('-');
      if (index !== -1) this.company.name = this.company.name.substring(0, index);
    }
  }
  validateNameExistence(event) {
    if (isNil(this.company.shortName) || this.company.shortName.toLowerCase() == this.oldCompanyName.toLowerCase())
      this.company.shortName = event;
    this.oldCompanyName = this.company.name;
    if (event != '') {
      if (this.company.name.length > 0)
        this.companyService.checkCompanyNameExistence(this.company.name).subscribe((res) => {
          this.state.isDuplicatedCompanyName = res.result;
          if (!this.editCompanyProfileMode) this.validateSortNameExistence(false);
        });
    }
  }

  validateSortNameExistence(isName: boolean) {
    if (
      isName
        ? !isNil(this.company.name) && this.company.name != ''
        : !isNil(this.company.shortName) && this.company.shortName != ''
    ) {
      (isName
        ? this.companyService.checkCompanyNameExistence(this.company.name)
        : this.companyService.checkCompanyShortNameExistence(this.company.shortName)
      ).subscribe((res) => {
        console.log(res);

        isName ? (this.state.isDuplicatedCompanyName = res.result) : (this.state.isDuplicatedShortName = res.result);
      });
    }
  }
  sendDealData(event) {
    this.dealUpdated.emit(this.dealDetails);
  }

  sendCompanyData(event) {
    this.companyUpdated.emit(this.company);
  }
  sendCompanyDataWhenDelegationChange(event) {
    if (event === '') {
      this.company.fullAddress.delegation = null;
    }
    this.companyUpdated.emit(this.company);
  }
  sendCompanyDataWhenGovernorateChange(event) {
    if (event === '') {
      this.company.fullAddress.governorate = null;
    }
    this.companyUpdated.emit(this.company);
  }

  sendCompanyDataForCompanyNameOrShortName(event, isName: boolean) {
    isName ? this.updateCompanyShortName() : this.updateCompanyName();

    const position: number = this.company.name.indexOf('-');

    if (position !== -1) this.company.uniqueIdentifier = this.company.name.substring(position + 1);
    else this.company.uniqueIdentifier = null;

    this.companyUpdated.emit(this.company);
  }

  changeCountriesOfOperation(event) {
    this.company.countriesOfOperations = this.countriesOfOperations;
    this.sendCompanyData(event);
  }
  selectPredominantSector(sectorsType: string) {
    let sectors: any[];
    let selectedSectorId: number;
    if (sectorsType == 'Primary Sectors') {
      sectors = this.company.companySector;
      selectedSectorId = this.company.predominantPrimarySectorId;
    } else if (sectorsType == 'Secondary Sectors') {
      sectors = this.company.groupIndustry;
      selectedSectorId = this.company.predominantSecondarySectorId;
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
            this.company.predominantPrimarySectorId = res.selectedSectorId;
          } else if (sectorsType == 'Secondary Sectors') {
            this.company.predominantSecondarySectorId = res.selectedSectorId;
          }
        });
      });
  }

  isPrimaryPredominantSector(sector: any) {
    return sector.id === this.company.predominantPrimarySectorId;
  }

  isSecondaryPredominantSector(sector: any) {
    return sector.id === this.company.predominantSecondarySectorId;
  }

  setPredominantPrimarySectorIdToNull() {
    const predominantSector = this.company.companySector.find(
      (sector) => sector.id === this.company.predominantPrimarySectorId,
    );
    if (predominantSector === undefined) {
      this.company.predominantPrimarySectorId = null;
    }
  }

  setPredominantSecondarySectorIdToNull() {
    const predominantSector = this.company.groupIndustry.find(
      (sector) => sector.id === this.company.predominantSecondarySectorId,
    );
    if (predominantSector === undefined) {
      this.company.predominantSecondarySectorId = null;
    }
  }

  intializeIsOtherLegalForm() {
    if (this.data.company.otherLegalForm !== null && this.data.company.otherLegalForm !== undefined) {
      this.isOtherLegalForm = true;
    }
  }

  setOtherLegalForm(event) {
    if (event.value == 'Other') {
      this.isOtherLegalForm = true;
    } else {
      this.isOtherLegalForm = false;
      this.company.otherLegalForm = null;
    }
  }

  resetCashOutAmount(event) {
    if (event === false) this.dealDetails.cashOutAmount = null;
  }
  resetCashIntAmount(event) {
    if (event === false) this.dealDetails.cashInAmount = null;
  }
  getDelegationFromSelectedGovernorate() {
    console.log(this.delegations);
    if (this.company?.fullAddress?.governorate) {
      const selectedGovernorate = this.governorates.find(
        (governorate) => governorate.name === this.company?.fullAddress?.governorate.name,
      );
      if (selectedGovernorate) {
        this.delegations = selectedGovernorate.delegations;
      }
    } else {
      this.delegations = [];
    }
  }
  getDescriptionCompany(id: any) {
    let description = '';
    const details = this.autocompleteEntries[id].extraDetails;
    const type = this.autocompleteEntries[id].category;
    if (type) {
      description += type;
    }
    if (details?.companySector) {
      description += `\t \u2022 \t${details.companySector}`;
    }
    return description;
  }
  processAutoCompleteEntry(entry: any) {
    const { type, extraDetails, id } = entry;
    if (this.autocompleteEntries.hasOwnProperty(id)) {
      return;
    }
    this.autocompleteEntries[id] = entry;
    this.loadImages(id, extraDetails, type);
    this.getCountries(id, extraDetails);
  }

  loadImages(id: any, data: any, type: any) {
    if (type === 'COMPANY') {
      this.getImage(id, data?.companyLogo);
    } else if (type === 'CONTACT') {
      this.getImage(id, data?.profilePicture || data?.businessCard);
    } else if (type === 'USER') {
      this.getImage(id, data?.image);
    }
  }

  getImage(id: any, logoId: any) {
    if (logoId) this.getImageFromService(id, logoId);
  }

  getCountries(id: any, extraDetails: any) {
    const countryName = extraDetails?.country?.replace(/\s+/g, '_');
    if (countryName) this.countryEntry[id] = `assets/img/countryFlag/${countryName}.png`;
  }

  log(o: any) {
    console.log(o);
  }
}
