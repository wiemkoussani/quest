import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import {
  BankAccount,
  CustomForm,
  CustomTabView,
  DocumentInfo,
  EntityEnum,
  Fund,
  NotificationStatusEnum,
  NotificationTypeEnum,
  SubModuleScopeEnum,
  TeamManagement,
  WindowDisplayConfiguration,
} from 'models-lib';
import { FundProfileService } from '../../services/fund-profile.service';
import { isNil } from 'lodash';
import { FundParameters } from '../../models/fund-parameters';
import { SearchService } from '../../../utils/services/search.service';
import { FundState } from '../../models/fund-state';
import { OtherTeamService } from 'src/app/user-management/services/other-team.service';
import { Observable } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { UploadService } from '../../../utils/services/upload.service';
import { TranslateService } from '@ngx-translate/core';
import { InvestmentCashflowsService } from '../../../investment-cashflows/services/investment-cashflows.service';

@Component({
  selector: 'app-profile-fund',
  templateUrl: './profile-fund.component.html',
  styleUrls: ['./profile-fund.component.css'],
})
export class ProfileFundComponent extends AuditComponent implements OnInit {
  @ViewChild('email', { read: ViewContainerRef, static: true }) emailContainerRef: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  fund: Fund = new Fund();
  fundParameters: FundParameters;
  fundState: FundState;
  teams: TeamManagement[] = [];
  bankAccounts: BankAccount[] = [];

  isDuplicatedShortName: boolean = false;
  isDuplicatedName: boolean = false;
  validCustomFields: boolean = true;
  oldShortName: any;

  originalFundName: any = {
    fullName: null,
    shortName: null,
  };
  customForm: CustomForm;
  contactUserSearchEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT, CustomSearchEntityEnum.USER];
  investorCompaniesSearchEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.INVESTOR,
  ];
  CompanySearchEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.COMPANY];

  userSearchEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  contactCompanySearchEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.COMPANY,
  ];

  fundLogoPicture: string | ArrayBuffer;
  fundLogoDoc: DocumentInfo;
  isImageLoading: boolean;
  isLegalFormDescriptionInvalid = false;
  translateItems: any;
  customTabView: CustomTabView;
  hasRelatedCashflows: boolean;

  constructor(
    private translateService: TranslateService,
    private fundProfileService: FundProfileService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    private otherTeamService: OtherTeamService,
    public featureToggleService: FeatureToggleService,
    private notificationService: NotificationService,
    private sharedAuditService: SharedAuditService,
    private formBuilderService: FormBuilderService,
    private uploadService: UploadService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private cashflowService: InvestmentCashflowsService,
  ) {
    super(sharedAuditService);

    this.fundParameters = new FundParameters();
    this.fundState = new FundState();
    this.translateService.get('FUND').subscribe((res) => {
      this.translateItems = res;
    });
  }

  async ngOnInit() {
    this.getCustomForm();
    await this.getFund();
    this.getTeams();
    this.setParameters();
    this.getAllBankAccounts();
  }
  getCustomForm() {
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.getFundId()).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: null,
          fieldSets: [],
        };
      },
    );
  }
  async getFund() {
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      this.fundState.editMode = true;
      await this.getFundFromSource(this.data.fund.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.fund = { ...res };
          this.inithasRelatedCashflows();
          if (this.fund.fundLogo != null) {
            this.getImageFromService(this.fund.fundLogo.id);
          }
          this.originalFundName = {
            fullName: this.fund.name.toLowerCase(),
            shortName: this.fund.shortName.toLowerCase(),
          };
          if (!isNil(this.fund.fundOwners))
            this.fund.fundOwners.forEach((fundOwner) => {
              fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
            });
        });
    } else {
      this.fund.fundOwners = [{ ...this.notificationService.user }];
      if (!isNil(this.fund.fundOwners))
        this.fund.fundOwners.forEach((fundOwner) => {
          fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
        });
    }
  }
  getFundFromSource(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.fundProfileService.getFund(id);
    }
    return this.fundProfileService.getFundAtSpecificRevision(id, revisionId);
  }

  getTeams() {
    this.otherTeamService.getTeamList().subscribe((res) => {
      this.teams = [...res];
    });
  }

  setParameters() {
    this.fundProfileService.getParameters().subscribe((res) => {
      this.fundParameters = { ...res };
    });
    console.log(JSON.stringify(this.fundParameters));
  }

  validateExistence(isFullName: boolean) {
    console.log('validation');
    if (isFullName && !isNil(this.fund.name)) {
      this.originalFundName.fullName === this.fund.name.toLowerCase()
        ? (this.isDuplicatedName = false)
        : this.fundProfileService
            .checkFundNameExistence(this.fund.name)
            .subscribe((res) => (this.isDuplicatedName = res.result));
    } else if (!isNil(this.fund.shortName)) {
      this.originalFundName.shortName === this.fund.shortName.toLowerCase()
        ? (this.isDuplicatedShortName = false)
        : this.fundProfileService
            .checkFundShortNameExistence(this.fund.shortName)
            .subscribe((res) => (this.isDuplicatedShortName = res.result));
    }
  }

  nameChanged(event) {
    if (isNil(this.fund.shortName) || this.fund.shortName == this.oldShortName) {
      this.fund.shortName = event;
      this.validateExistence(false);
    }
    this.oldShortName = this.fund.name;
    this.validateExistence(true);
  }

  validSave(invalidForm): boolean {
    let isValid: boolean;
    let validRegion: boolean = this.fund.fundRegion.length != 0;
    let validName: boolean = !isNil(this.fund.name) ? this.fund.name.length != 0 : false;
    let validShortName: boolean = !isNil(this.fund.shortName) ? this.fund.shortName.length != 0 : false;
    let validJuridiction: boolean = !isNil(this.fund.juridiction) ? this.fund.juridiction.length != 0 : false;
    isValid =
      validRegion &&
      validName &&
      validShortName &&
      validJuridiction &&
      !isNil(this.fund.fundType) &&
      !isNil(this.fund.fundStatusParameter) &&
      !isNil(this.fund.currency) &&
      !isNil(this.fund.fundOwners) &&
      this.fund.fundOwners.length > 0 &&
      !this.isDuplicatedName &&
      !this.isDuplicatedShortName &&
      this.validCustomFields;
    if (isValid && invalidForm) {
      isValid = false;
    }
    return isValid;
  }

  saveFundProfile(invalidForm: boolean) {
    this.fundState.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.fundProfileService.saveFund(this.fund).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.FUND,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        let notifMessage = null;
        if (this.isLegalFormDescriptionInvalid) {
          notifMessage = this.translateItems.DESCRIPTION_TOO_LONG;
        }
        this.globalMessageService.NotificationPopupGeneratorCustomMessage(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.FUND,
          notifMessage,
        );
      },
    );
  }

  onClear(field: string) {
    switch (field) {
      case 'FundType': {
        this.fund.fundType = null;
        break;
      }
      case 'FundStatus': {
        this.fund.fundStatusParameter = null;
        break;
      }
      case 'Currency': {
        this.fund.currency = null;
        break;
      }
      case 'LegalForm': {
        this.fund.legalForm = null;
        break;
      }
    }
  }

  showLinkSection() {
    this.fundState.addLink = true;
  }

  saveLink() {
    this.fund.linkToDocument =
      this.fund.linkToDocument.length != 0
        ? this.fund.linkToDocument.startsWith('http://') || this.fund.linkToDocument.startsWith('https://')
          ? this.fund.linkToDocument
          : `http://${this.fund.linkToDocument}`
        : null;
    this.fundState.addLink = false;
  }

  cancel() {
    if (this.fundState.editMode) {
      this.fundProfileService.getFund(this.data.fund.id).subscribe((res) => {
        this.fund = { ...res };
        this.inithasRelatedCashflows();
        this.closeEvent.emit();
      });
    } else {
      this.closeEvent.emit();
    }
  }

  getAllBankAccounts() {
    this.fundProfileService.getAllBankAccounts().subscribe((res) => {
      this.bankAccounts = [...res];
    });
  }

  hasUpdateAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  canDisplayOwner(): boolean {
    return (
      isNil(this.data) || isNil(this.data.fund) || (!isNil(this.data) && !isNil(this.data.isOwner) && this.data.isOwner)
    );
  }

  getFundId(): number | null {
    if (this.data != null && this.data.fund != null) {
      return this.data.fund.id;
    }
    return null;
  }
  handleFundLogo(event) {
    this.fundLogoPicture = event?.croppedImage;
    this.fundLogoDoc = event?.imageDto;
    this.fund.fundLogo = this.fundLogoDoc;
    console.log('fund logo', this.fund);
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
        this.fundLogoPicture = reader.result;
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  onDescriptionChange(content: string) {
    const MAX_LENGTH = 255;
    if (content.length > MAX_LENGTH) {
      // this.fund.legalFormDescription = content.slice(0, 255);
      this.isLegalFormDescriptionInvalid = true;
    } else {
      this.isLegalFormDescriptionInvalid = false;
    }
  }
  isDescriptionSizeValid(legalFormDescription): boolean {
    return legalFormDescription?.length > 0 && 255 - legalFormDescription?.length > 0;
  }

  inithasRelatedCashflows() {
    this.cashflowService.existsByFundId(this.fund.id).subscribe((res: boolean) => {
      this.hasRelatedCashflows = res;
    });
  }
}
