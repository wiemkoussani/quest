import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  Input,
  ComponentFactoryResolver,
  Output,
  EventEmitter,
} from '@angular/core';
import { FundRaisingProfileComponent } from '../fund-raising-profile/fund-raising-profile.component';
import { isNil } from 'lodash';
import { FundRaisingOpportunityService } from 'src/app/fund-raising-opportunity/services/fund-raising-opportunity.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';

@Component({
  selector: 'app-fund-raising-dialog',
  templateUrl: './fund-raising-dialog.component.html',
  styleUrls: ['./fund-raising-dialog.component.css'],
})
export class FundRaisingDialogComponent implements OnInit {
  @ViewChild('content', { read: ViewContainerRef, static: true }) contentContainer: ViewContainerRef;
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  FrProfileComponent: FundRaisingProfileComponent;

  constructor(
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
  ) {}

  ngOnInit() {
    this.contentContainer.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(FundRaisingProfileComponent);
    const component = factory.create(this.contentContainer.parentInjector);
    component.instance.data = this.data;
    //{ fundRaisingRelated: this.data.fundRaisingRelated, investorRelated: this.data.investorRelated };
    if (!isNil(this.data.investor)) {
      component.instance.data.investor = this.data.investor;
    }
    this.FrProfileComponent = component.instance;
    this.contentContainer.insert(component.hostView);
  }

  save() {
    this.FrProfileComponent.state.submitted = true;
    if (!this.validSave()) {
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Error,
        NotificationTypeEnum.Save,
        EntityEnum.FUNDRAISING,
      );
      return;
    }
    this.fundRaisingOpportunityService.saveFundRaisingOpportunity(this.FrProfileComponent.FROpportunity).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.FUNDRAISING,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.FUNDRAISING,
        );
      },
    );
  }

  validSave(): boolean {
    const hasValidState = !this.FrProfileComponent.state.fundInvestorCombinationExist;
    const hasFundRaisingStatus = !isNil(this.FrProfileComponent.FROpportunity.fundRaisingStatus);
    const hasRequiredDetails =
      !isNil(this.FrProfileComponent.FROpportunity.fundName) &&
      !isNil(this.FrProfileComponent.FROpportunity.amount);
    const hasRelatedData =
      this.isDataRelated('investorRelated') ||
      this.isDataRelated('fundRaisingRelated') ||
      this.isDataRelated('fundRelated');
    const hasInvestor = !isNil(this.FrProfileComponent.FROpportunity.investor);
    const hasInvestorVehicle =
      this.isDataRelated('isInvestorVehicle') &&
      !isNil(this.FrProfileComponent.FROpportunity.investorVehicle);
    let valid =
      hasValidState &&
      hasFundRaisingStatus &&
      ((hasRelatedData && hasInvestor) || hasInvestorVehicle) &&
      hasRequiredDetails;
    return valid;
  }

  private isDataRelated(key: string): boolean {
    return !isNil(this.data[key]) && this.data[key];
  }

  cancel() {
    this.closeEvent.emit();
  }
}
