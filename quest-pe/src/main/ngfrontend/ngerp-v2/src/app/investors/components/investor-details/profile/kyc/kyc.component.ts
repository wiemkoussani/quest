import {
  AfterViewInit,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { InvestorsService } from '../../../../services/investors.service';
import { AppConstants, AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { FileUploader } from 'ng2-file-upload';
import { isNil } from 'lodash';
import { SearchService } from '../../../../../utils/services/search.service';
import { RevisionsListComponent } from '../../../../../utils/components/revisions-list/revisions-list.component';
import { ModuleLoadService } from '../../../../../utils/services/module-load.service';

import {
  CustomSectionDetails,
  CustomTabView,
  EntityAuditEnum,
  CustomForm,
  SubModuleScopeEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
} from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { AuditsService } from '../../../../../utils/services/audits.service';
import { FormBuilderService } from 'src/app/custom-form/services/form-builder.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ConfirmationDialogService, INTRO_CONFIG_INVESTOR, WindowConfigService, WindowService } from 'window-lib';
import { AddKycOwnerComponent } from '../add-kyc-owner/add-kyc-owner.component';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';

const URL = `${AppConstants.BASE_URL}/files/upload`;

@Component({
  selector: 'profile-kyc',
  templateUrl: './kyc.component.html',
  styleUrls: ['./kyc.component.css'],
})
export class ProfileKycComponent extends AuditComponent implements OnInit {
  public uploader: FileUploader = new FileUploader({ url: URL });
  public hasBaseDropZoneOver: boolean = false;

  @ViewChild('newOwnerPerc', { static: true }) percentageInput: ElementRef;
  @ViewChild('revisionModule', { read: ViewContainerRef, static: false }) revisionModuleContainerRef: ViewContainerRef;

  revisionsComponent: RevisionsListComponent;
  id: number;
  beneficialOwners: any[] = [];
  kycRiskParameters: any[] = [];
  // kyc: KycInvestor = new KycInvestor();
  kyc: any = {};
  cols: any[] = [];
  limit: number = 35;
  displayAdd: boolean = false;
  newOwner: any = {};
  usPersonValid: boolean = false;
  percentageValid: boolean = true;
  selectedName: any;
  submitted: boolean = false;
  saveBtnClicked: boolean = false;
  hasUpdateAccess: boolean;
  @Output() close: EventEmitter<any> = new EventEmitter<any>();
  isVisible: boolean = true;
  validCustomFields: boolean = true;
  customForm: CustomForm;
  remainingPercentage: number = 100;
  searchingList: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.INVESTOR,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.USER,
    CustomSearchEntityEnum.FUND,
  ];
  customSection: CustomSectionDetails;
  customTabView: CustomTabView;
  constructor(
    sharedService: SharedAuditService,
    public searchService: SearchService,
    private investorsService: InvestorsService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    private moduleLoadService: ModuleLoadService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private auditsService: AuditsService,
    public featureToggleService: FeatureToggleService,
    private formBuilderService: FormBuilderService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    this.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Kyc',
    );
    this.initilize();
    this.syncKycDocuments();
    this.getKYCParameters();
    this.cols = [
      { field: 'name', header: 'Name' },
      { field: 'owned', header: '% Owned', width: '80px' },
      { field: 'usPerson', header: 'US Person', width: '80px' },
      { field: '', header: '', width: '80px' },
    ];
    console.log('kyc init ', this.kyc);
  }

  async initilize() {
    this.getCustomForm();
    if (this.data.isDeleted) {
      await this.getDeletedKYC();
    } else if (this.data.readOnly && !this.data.isInvestorVehicle) {
      this.beneficialOwners = this.data.entity.kyc.benificialOwners;
      this.kyc = this.data.entity.kyc;
      this.kyc.benificialOwners = this.beneficialOwners;
      this.insertRevisionModule(this.kyc);
    } else {
      if (this.data.isInvestorVehicle) await this.getInvestorVehicleKYC();
      else await this.getInvestorKYC();
    }
  }
  updateRamainingPercentageValue() {
    this.remainingPercentage = 100;
    this.kyc.benificialOwners.forEach((owner) => (this.remainingPercentage = this.remainingPercentage - owner.owned));
  }
  getCustomForm() {
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.id).subscribe(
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

  getInvestorKYC() {
    this.investorsService.getInvestorKYC(this.id).subscribe((res) => {
      this.beneficialOwners = [...res.benificialOwners];
      this.kyc = res;
      this.syncKycDocuments();
      this.kyc.benificialOwners = this.beneficialOwners;
      this.insertRevisionModule(this.kyc);
      this.updateRamainingPercentageValue();
    });
  }
  getInvestorVehicleKYC() {
    if (!this.data.readOnly) {
      this.investorsService.getInvestorVehicleKYC(this.id).subscribe((res) => {
        this.beneficialOwners = res.benificialOwners;
        this.kyc = res;
        this.syncKycDocuments();
        this.kyc.benificialOwners = this.beneficialOwners;
        this.insertRevisionModule(this.kyc);
        this.updateRamainingPercentageValue();
      });
    } else {
      this.investorsService.getInvestorVehicleKYCRevision(this.id, this.data.revisionId).subscribe((res) => {
        this.beneficialOwners = res.benificialOwners;
        this.kyc = res;
        this.syncKycDocuments();
        this.kyc.benificialOwners = this.beneficialOwners;
        this.insertRevisionModule(this.kyc);
        console.log(this.kyc);
      });
    }
  }

  setBeneficialOwners() {
    this.isVisible = false;
    this.beneficialOwners = this.kyc.benificialOwners;
  }

  getKYCParameters() {
    this.investorsService.getKYCParmeters().subscribe((res) => (this.kycRiskParameters = res));
  }

  validatePercentage(event) {
    if (this.percentageInput.nativeElement.value.length !== 0) {
      this.percentageValid =
        this.remainingPercentage - event >= 0 &&
        parseInt(this.percentageInput.nativeElement.value, 10) <= 100 &&
        0 <= parseInt(this.percentageInput.nativeElement.value, 10);
    }
  }

  validSave(): boolean {
    return !isNil(this.newOwner.name) && this.usPersonValid && this.percentageValid;
  }

  onSubmit(operation: string, invalidForm?: boolean) {
    this.saveBtnClicked = true;
    switch (operation) {
      case 'kyc': {
        if (invalidForm) {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Some fields may contain code injection',
            'Code Injection',
          );
          return;
        }
        if (!this.validCustomFields) {
          return;
        }
        this.kyc.benificialOwners = this.beneficialOwners;
        if (this.data.isInvestorVehicle) {
          this.investorsService.updateVehicleKYC(this.kyc, this.id).subscribe(
            (res) => {
              this.kyc.id = res.id;
              this.globalMessageService.NotificationPopupGenerator(
                NotificationStatusEnum.Success,
                NotificationTypeEnum.Edit,
                EntityEnum.KYC,
              );
            },
            (error1) => {
              this.globalMessageService.NotificationPopupGenerator(
                NotificationStatusEnum.Error,
                NotificationTypeEnum.Edit,
                EntityEnum.DOCUMENT,
              );
            },
          );
        } else {
          this.investorsService.updateKYC(this.kyc, this.id).subscribe(
            (res) => {
              this.kyc.id = res.id;
              this.globalMessageService.NotificationPopupGenerator(
                NotificationStatusEnum.Success,
                NotificationTypeEnum.Edit,
                EntityEnum.KYC,
              );
            },
            (error1) => {
              this.globalMessageService.NotificationPopupGenerator(
                NotificationStatusEnum.Error,
                NotificationTypeEnum.Edit,
                EntityEnum.DOCUMENT,
              );
            },
          );
        }

        break;
      }
      case 'owner': {
        this.submitted = true;
        if (!this.validSave()) {
          return;
        }

        this.beneficialOwners.push(this.newOwner);
        this.displayAdd = false;
        this.resetAll();
        this.updateRamainingPercentageValue();
        break;
      }
    }
  }

  resetAll() {
    this.percentageValid = true;
    this.usPersonValid = false;
    this.selectedName = null;
    this.newOwner = {};
  }

  resetFields() {
    if (this.data.isInvestorVehicle) this.getInvestorVehicleKYC();
    else this.getInvestorKYC();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  private insertRevisionModule(kycInvestor) {
    console.log('kyc');
    console.log(kycInvestor);
    var data = { entity: kycInvestor, entityName: EntityAuditEnum.KYC };
    //this.windowService.openWindow(RevisionsListComponent, data, this.windowConfigService.extendWithDynamicTitle(REVISIONS_LIST_CONFIG, title)).then(() => {});
    this.moduleLoadService.loadModule(RevisionsListComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(RevisionsListComponent);
      const component = factory.create(this.revisionModuleContainerRef.parentInjector);
      component.instance.data = data;
      console.log(data);
      this.revisionsComponent = component.instance;
      this.revisionModuleContainerRef.insert(component.hostView);
    });
  }

  private async getDeletedKYC() {
    this.investorsService.getDeletedInvestorKYC(this.data.entity.id, this.data.revisionId).subscribe((res) => {
      this.beneficialOwners = res.benificialOwners;
      this.kyc = res;
      this.syncKycDocuments();
      this.kyc.benificialOwners = this.beneficialOwners;
      this.insertRevisionModule(this.kyc);
      console.log('getDeletedKYC');
      console.log(this.kyc);
    });
  }
  editOwner(owner) {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.manageBeneficialOwner;
    this.windowService
      .openWindowDeprecated(
        AddKycOwnerComponent,
        { kyc: this.kyc, newOwner: owner, id: this.id, isReadOnlyAccessRights: this.data.isReadOnlyAccessRights },
        this.windowConfigService.createConfig(windowConf, 'Edit kyc owner'),
      )
      .then((window) => {
        window.onDataChange.subscribe(async (res: any) => {
          if (this.data.isInvestorVehicle) await this.getInvestorVehicleKYC();
          else await this.getInvestorKYC();
        });
      });
  }

  addOwner() {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.manageBeneficialOwner;
    this.windowService
      .openWindowDeprecated(
        AddKycOwnerComponent,
        { kyc: this.kyc, id: this.id },
        this.windowConfigService.createConfig(windowConf, 'Add kyc owner'),
      )
      .then((window) => {
        window.onDataChange.subscribe(async (res: any) => {
          if (this.data.isInvestorVehicle) await this.getInvestorVehicleKYC();
          else await this.getInvestorKYC();
        });
      });
  }

  deleteOwner(ownerToRemove) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this owner ?').subscribe(() => {
      this.investorsService.deleteKYCOwners(ownerToRemove.id).subscribe(async (res) => {
        if (this.data.isInvestorVehicle) await this.getInvestorVehicleKYC();
        else await this.getInvestorKYC();
      });
    });
  }
  isOwnerDeletable() {
    return !this.data?.isReadOnlyAccessRights;
  }
  private syncKycDocuments(): void {
    const documents = this.kyc?.documents || this.data?.documents || [];

    this.kyc.documents = documents;
    this.data.documents = documents;
  }
  uploadFinishedEvent($event) {
    console.log('finished');
    this.syncKycDocuments();
    this.processUploadedFiles(this.kyc.documents);
  }

  private processUploadedFiles(files: any[] = []) {
    files.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
