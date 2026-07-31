import { ConfirmationDialogService, WindowConfig, ConfirmationDialogMsgContainerComponent } from 'window-lib';
import { Component, OnInit, Input, Output, EventEmitter, Renderer2, ElementRef } from '@angular/core';
import { Investor } from '../../models/investor';
import { isNil } from 'lodash';
import { InvestorporatlmanagmentService } from '../../services/investorportalmanagment.services';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-investor-prtal-management-add-edit',
  templateUrl: './investor-prtal-management-add-edit.component.html',
  styleUrls: ['./investor-prtal-management-add-edit.component.css'],
})
export class InvestorPrtalManagementAddEditComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  searchingList: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.INVESTOR];

  alreadyExists: boolean = false;
  submitted: boolean = false;
  investor: Investor = new Investor();
  validmail: Boolean = false;
  alreadyExistsUserName: Boolean = false;
  editPortalMode: boolean = false;

  constructor(
    sharedService: SharedAuditService,
    private confirmationDialogService: ConfirmationDialogService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private investorporatlmanagmentService: InvestorporatlmanagmentService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    if (!isNil(this.data)) {
      this.investor = this.data.investor;
      console.log(this.investor);

      this.editPortalMode = this.data.editPortalMode;
      this.investor.userName = this.data.investor.login;
      this.investorporatlmanagmentService.getFoundInvestors(this.data.investor.investor).subscribe((res) => {
        this.investor.investor = res[0];
      });
    }
  }

  setInvestorPortalUserName() {
    this.investor.userName = this.data.investor.login;
  }

  validateEmail() {
    if (this.investor.email != null) {
      if (this.investor.email.length > 0) {
        this.investorporatlmanagmentService.emailValidation(this.investor.email).subscribe((res) => {
          this.alreadyExists = res.alreadyExists;
        });
      }
    }
  }

  validateMail() {
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    this.validmail = re.test(String(this.investor.email).toLowerCase());
    return re.test(String(this.investor.email).toLowerCase());
  }

  validateUserName() {
    if (this.investor.userName != null) {
      if (this.investor.userName.length > 0) {
        this.investorporatlmanagmentService
          .investorPortalUsernameValidation(this.investor.userName)
          .subscribe((res) => {
            this.alreadyExistsUserName = res.alreadyExists;
          });
      }
    }
  }

  validSave(): boolean {
    console.log(this.investor);
    return (
      !isNil(this.investor.firstName) &&
      !isNil(this.investor.lastName) &&
      !isNil(this.investor.userName) &&
      this.investor.investors.length > 0 &&
      !this.alreadyExists &&
      !this.alreadyExistsUserName &&
      this.validateMail()
    );
  }

  saveInvestor(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave()) {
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
    this.investor.login = this.investor.userName;
    this.investorporatlmanagmentService.postInvestorUser(this.investor).subscribe(
      (res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        console.log(`An error occurred while saving.${error}`);
      },
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  sendNewCredentials() {
    console.log(this.investor);
    let config: WindowConfig;
    config = new WindowConfig(500, 200);
    config.sendNewCredentials = true;
    config.title = 'CONFIRM';
    this.confirmationDialogService
      .displayConfirmModal(
        `Do you want really to send new credentials to ${this.investor.firstName} ${this.investor.lastName}`,
      )
      .subscribe(() => {
        this.investorporatlmanagmentService.sendNewCredentials(this.investor).subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            `The user ${this.investor.firstName} ${this.investor.lastName} has received the new credentials`,
            'Email Sent',
          );
        });
      });
  }
}
