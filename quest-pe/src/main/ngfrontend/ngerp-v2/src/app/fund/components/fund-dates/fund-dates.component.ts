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
  CustomForm,
  CustomTabView,
  EntityEnum,
  Fund,
  NotificationStatusEnum,
  NotificationTypeEnum,
  SubModuleScopeEnum,
} from 'models-lib';
import { FundProfileService } from '../../services/fund-profile.service';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { FundState } from '../../models/fund-state';
import { Observable } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'app-fund-dates',
  templateUrl: './fund-dates.component.html',
  styleUrls: ['./fund-dates.component.css'],
})
export class FundDatesComponent extends AuditComponent implements OnInit {
  @ViewChild('email', { read: ViewContainerRef, static: true }) emailContainerRef: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  fund: Fund = new Fund();
  fundState: FundState;
  customForm: CustomForm;
  validCustomFields: boolean = true;
  customTabView: CustomTabView;
  EndCommPeriodInvalid: boolean;
  FundTermDescInvalid: boolean;
  EndFollowOnDescInvalid: boolean;

  constructor(
    private fundProfileService: FundProfileService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    public featureToggleService: FeatureToggleService,
    private notificationService: NotificationService,
    private sharedAuditService: SharedAuditService,
    private formBuilderService: FormBuilderService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedAuditService);

    this.fundState = new FundState();
  }

  async ngOnInit() {
    this.getCustomForm();
    await this.getFund();
    console.log(this.fund);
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

  validSave(invalidForm): boolean {
    let isValid: boolean;
    isValid = this.validCustomFields;
    if (isValid && invalidForm) {
      isValid = false;
    }
    return isValid;
  }

  setpreLiquidationOpeningDate() {
    this.fund.preLiquidationOpeningDateFixed = true;
  }

  saveFundDates(invalidForm) {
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
  hasUpdateAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }
  getFundId(): number | null {
    if (this.data != null && this.data.fund != null) {
      return this.data.fund.id;
    }
    return null;
  }
}
