import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { EntityEnum, Fund, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { FundProfileService } from '../../services/fund-profile.service';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { FundState } from '../../models/fund-state';
import { Observable } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'app-overlap-other-funds',
  templateUrl: './overlap-other-funds.component.html',
  styleUrls: ['./overlap-other-funds.component.css'],
})
export class OverlapOtherFundsComponent extends AuditComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  fund: Fund = new Fund();
  fundState: FundState;
  funds: any[];
  FundSearchEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.FUND];

  constructor(
    private fundProfileService: FundProfileService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    public featureToggleService: FeatureToggleService,
    private notificationService: NotificationService,
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedAuditService);

    this.fundState = new FundState();
    this.funds = [];
  }

  ngOnInit() {
    this.getFund();
  }
  async getFund() {
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      this.fundState.editMode = true;
      await this.getFundFromSource(this.data.fund.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.fund = { ...res };
          if (!isNil(this.fund.fundOwners))
            this.fund.fundOwners.forEach((fundOwner) => {
              fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
            });
          this.setOverlapOtherFunds();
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
  setOverlapOtherFunds() {
    this.fund.otherFund.map((fund) => {
      this.funds.push(fund);
    });
  }
  addFund() {
    let fund: any = {
      fund: null,
      description: null,
      invalid: false,
    };
    this.funds.push(fund);
  }
  deleteOverleapFund(fund, index) {
    if (this.funds.length > 1) {
      this.funds.splice(index, 1);
    } else if (this.funds.length == 1) {
      this.funds = [];
      //this.addFund();
    }
  }
  saveOverLapOtherFund(invalidForm: boolean) {
    this.fundState.submitted = true;
    if (invalidForm) {
      return;
    }
    this.fund.otherFund = [...this.funds];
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
      this.funds = [];
      this.fundProfileService.getFund(this.data.fund.id).subscribe((res) => {
        this.fund = { ...res };
        this.setOverlapOtherFunds();
        this.closeEvent.emit();
      });
    } else {
      this.closeEvent.emit();
    }
  }
  invalidOverlapFundsDescriptions(): boolean {
    let aux: boolean = false;
    this.funds.map((fund) => {
      if (fund.invalid) {
        aux = true;
      }
    });
    return aux;
  }
  hasUpdateAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }
}
