import { Component, OnInit, Output, EventEmitter, Input } from '@angular/core';
import { CompanyDeal } from '../../../../models/company-deal';
import { SearchService } from '../../../../../utils/services/search.service';
import { isNil } from 'lodash';
import { AboutTheCompanyService } from '../../../../services/about-the-company.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NewDeal } from '../../../../../deal/components/add-deal/add-deal.component';
import { DealService } from '../../../../../deal/services/deal.service';
import { ConfirmationDialogService } from 'window-lib';

@Component({
  selector: 'app-company-deal',
  templateUrl: './company-deal.component.html',
  styleUrls: ['./company-deal.component.css'],
})
export class CompanyDealComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  newDeal: CompanyDeal = new CompanyDeal();
  dealTypes: any;
  investmentType: any;
  isConfidential: string = 'false';
  dealSubmitted: boolean = false;
  funds: any[];
  sourceTypes: any[];
  investmentTypes: any[] = [];
  companyId: number;
  emptyDealSize: boolean = false;
  isFollowOn: boolean;

  constructor(
    private aboutTheCompanyService: AboutTheCompanyService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private dealService: DealService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit() {
    this.companyId = this.data.companyId;
    this.dealTypes = this.dealService.getInvestmentTypesParameters().subscribe((res) => {
      this.dealTypes = res;
      if (!isNil(this.data.isFollowOn) && this.data.isFollowOn) {
        this.isFollowOn = true;
        this.newDeal.investmentEntities.firstInvestment.investmentEntity = this.data.firstInvestmentEntity;
        this.investmentType = this.dealTypes.find((type) => type.investmentType == 'FOLLOWONINV');
      }
    });
    this.getDealParameters();
  }

  getDealParameters() {
    this.aboutTheCompanyService.getSummarizedParameters(this.companyId).subscribe((res) => {
      res['investmentTypes']
        .filter((invType) => invType.investmentType == 'CROSSINV')
        .map((crossInvType) => {
          this.investmentTypes.push(crossInvType);
        });
      this.funds = res['funds'];
      this.sourceTypes = res['sourceTypes'];
    });
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  saveCompanyDeal(invalidForm: boolean) {
    this.dealSubmitted = true;
    if (!this.validDealSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.newDeal.investmentEntities.firstInvestment.investmentSize = this.newDeal.totalDealSize;
    this.newDeal.investmentEntities.investmentSize = this.newDeal.totalDealSize;
    this.newDeal.investmentType = this.investmentType;
    this.newDeal.confidential = this.isConfidential.toLowerCase() == 'true';
    if (this.isFollowOn) {
      let dealToBeSaved: NewDeal = new NewDeal();
      dealToBeSaved.company = this.data.company;
      dealToBeSaved.companySummary = this.data.company;
      dealToBeSaved.deal = this.newDeal;
      dealToBeSaved.deal.investments = this.newDeal.investmentEntities;
      this.dealService.saveNewCompanyAndDeal(dealToBeSaved).subscribe(
        (res) => {
          console.log(res);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Deal had been saved successfully',
            'Success',
          );
          this.newDeal.id = res.deal.id;
          this.newDeal.status = res.deal.status;
          console.log(this.newDeal);
          this.dataChangeEvent.emit(this.newDeal);
        },
        (error2) => {
          if (error2.status == 400)
            this.confirmationDialogService.displayAlertModal('Last saved workflow version is not full configured');
        },
      );
      this.closeEvent.emit();
    } else {
      this.dataChangeEvent.emit(this.newDeal);
      this.closeEvent.emit();
    }
  }

  validDealSave(): boolean {
    let followOnCondition =
      !isNil(this.investmentType) &&
      !isNil(this.newDeal.investmentEntities.firstInvestment.investmentEntity) &&
      !isNil(this.newDeal.totalDealSize);
    return this.isFollowOn
      ? followOnCondition
      : followOnCondition &&
        !isNil(this.isConfidential) &&
        !isNil(this.newDeal.sourceType) &&
        !isNil(this.newDeal.sourceName)
      ? this.newDeal.sourceName.length != 0
      : false;
  }

  cancel() {
    this.closeEvent.emit();
  }
}
