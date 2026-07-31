import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2 } from '@angular/core';
import { AuditComponent } from 'utils-lib';
import { FundProfileService } from '../../services/fund-profile.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { SearchService } from '../../../utils/services/search.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { NotificationService } from '../../../utils/services/notification.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { FundState } from '../../models/fund-state';
import { CustomForm, CustomTabView, EntityEnum, Fund, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { isNil } from 'lodash';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-fund-fiscal-data',
  templateUrl: './fund-fiscal-data.component.html',
  styleUrl: './fund-fiscal-data.component.css',
})
export class FundFiscalDataComponent extends AuditComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  fund: Fund = new Fund();
  employmentRatioList: any[] = [];
  taxRatioList: any[] = [];
  offCatalogMaxEmploymentRatioList: any[] = [];
  freeMaxEmploymentRatioList: any[] = [];
  ocaMaxEmploymentRatioList: any[] = [];
  ocaCatalogMaxEmploymentRatioList: any[] = [];
  fundParameters: any;
  fundState: FundState;
  customForm: CustomForm;
  customTabView: CustomTabView;
  validCustomFields: boolean = true;

  constructor(
    public searchService: SearchService,
    public featureToggleService: FeatureToggleService,
    private sharedAuditService: SharedAuditService,
    private fundProfileService: FundProfileService,
    private globalMessageService: GlobalMessageService,
    private notificationService: NotificationService,
    private formBuilderService: FormBuilderService,
  ) {
    super(sharedAuditService);
    this.fundState = new FundState();
  }

  ngOnInit() {
    this.getFunfParameters();
    this.getFund();
    this.getCustomForm();
  }

  getFunfParameters() {
    this.fundProfileService.getParameters().subscribe((res) => {
      this.fundParameters = { ...res };
      this.employmentRatioList = this.fundParameters?.employmentRatio;
      this.taxRatioList = this.fundParameters?.taxRatio;
      this.offCatalogMaxEmploymentRatioList = this.fundParameters?.offCatalogMaxEmploymentRatioParam;
      this.freeMaxEmploymentRatioList = this.fundParameters?.freeMaxEmploymentRatioParam;
      this.ocaMaxEmploymentRatioList = this.fundParameters?.ocaMaxEmploymentRatioParam;
      this.ocaCatalogMaxEmploymentRatioList = this.fundParameters?.ocaCatalogMaxEmploymentRatioParam;
    });
  }

  async getFund() {
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      console.log(this.data.fund);
      this.fundState.editMode = true;
      await this.getFundFromSource(this.data.fund.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.fund = { ...res };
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

  getCustomForm() {
    if (this.customTabView?.id != null) {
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
  }

  hasUpdateAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }
  validSave(): boolean {
    return this.validCustomFields;
  }
  saveFundDates() {
    this.fundState.submitted = true;
    if (!this.validSave()) {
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
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.FUND,
        );
      },
    );
  }
  cancel() {
    if (this.fundState.editMode) {
      this.fundProfileService.getFund(this.data.fund.id).subscribe((res) => {
        this.fund = { ...res };
        this.closeEvent.emit();
      });
    } else {
      this.closeEvent.emit();
    }
  }
  getFundId(): number | null {
    if (this.data != null && this.data.fund != null) {
      return this.data.fund.id;
    }
    return null;
  }
}
