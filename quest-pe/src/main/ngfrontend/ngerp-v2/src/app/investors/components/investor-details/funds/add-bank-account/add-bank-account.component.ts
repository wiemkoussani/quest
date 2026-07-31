import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { InvestorsService } from '../../../../services/investors.service';
import { BankAccount, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { isUndefined, isNil } from 'lodash';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'add-bank-account',
  templateUrl: './add-bank-account.component.html',
  styleUrls: ['./add-bank-account.component.css'],
})
export class AddBankAccountComponent extends AuditComponent implements OnInit {
  fundRaisingList: any[] = [];
  fundsList: any[] = [];
  bankAccount: BankAccount = new BankAccount();
  submitted = false;
  isEditOperation: boolean = false;
  investorVehicle: any;
  investorVehicles: any[] = [];

  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private globalMessageService: GlobalMessageService,
    private investorsService: InvestorsService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    console.log(this.data);
    if (!isUndefined(this.data.account)) {
      this.bankAccount = { ...this.data.account };
      if (isNil(this.data.isGlobal)) this.bankAccount.fundRaising = this.bankAccount.fundRaising.fundName;
      this.investorVehicle = this.bankAccount.investorVehicle;
      this.isEditOperation = true;
    }
    if (isNil(this.data.isGlobal) && isNil(this.data.isInvestorVehicle)) this.getBankAccountParameters();
    else if (this.data.isInvestorVehicle) this.getVehicleBankAccountParameters();
    if (!isNil(this.data.investorId)) {
      this.investorsService
        .getVehiclesParameters(this.data.investorId)
        .subscribe((res) => (this.investorVehicles = res));
    }
  }

  getBankAccountParameters() {
    this.investorsService.getBankAccountParameters(this.data.investorId).subscribe((res) => {
      this.fundRaisingList = res.fundRaisings;
      res.fundRaisings.forEach((fr) => {
        const isRedundant = this.fundsList.some((existingFundName) => existingFundName.name === fr.fundName.name);
        if (!isRedundant) {
          this.fundsList.push(fr.fundName);
        }
      });
    });
  }

  getVehicleBankAccountParameters() {
    this.investorsService.getVehicleBankAccountParameters(this.data.id).subscribe((res) => {
      this.fundRaisingList = res.fundRaisings;
      res.fundRaisings.map((fr) => {
        this.fundsList.push(fr.fundName);
      });
    });
  }

  validSave(): boolean {
    return (
      (!isNil(this.bankAccount.fundRaising) || !isNil(this.data.isGlobal)) &&
      !isNil(this.bankAccount.beneficiaryName) &&
      this.bankAccount.beneficiaryName != '' &&
      !isNil(this.bankAccount.beneficiaryBank) &&
      this.bankAccount.beneficiaryBank != '' &&
      !isNil(this.bankAccount.ibanNumber)
    );
  }

  saveBankAccount(invalidForm: boolean) {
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
    if (!isNil(this.data.isGlobal)) {
      this.saveBankAccountGlobal(this.bankAccount);
    } else {
      let investorId: number =
        this.investorVehicle != null && isNil(this.data.isInvestorVehicle)
          ? this.investorVehicle.id
          : this.data.investorId;

      let fundRaisingClone = JSON.parse(JSON.stringify(this.bankAccount));

      this.fundRaisingList
        .filter((fr) => fr.fundName.id == this.bankAccount.fundRaising.id)
        .map((fr) => (fundRaisingClone.fundRaising = fr));
      this.investorsService.updateBankAccount(investorId, fundRaisingClone).subscribe(
        (ba) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.BANKACCOUNT,
          );
          this.investorsService.sendUpdateNotification();
          this.closeEvent.emit();
          this.dataChangeEvent.emit();
        },
        (error) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Error,
            NotificationTypeEnum.Save,
            EntityEnum.BANKACCOUNT,
          );
        },
      );
    }
  }

  saveBankAccountGlobal(bankAccount: any) {
    this.investorsService.saveBankAccount(this.bankAccount).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.BANKACCOUNT,
        );
        this.closeEvent.emit();
        this.dataChangeEvent.emit(res);
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.BANKACCOUNT,
        );
      },
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  uploadFinishedEvent($event) {
    console.log('finished');
    this.processUploadedFiles(this.bankAccount.documents);
  }

  private processUploadedFiles(files: any[]) {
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
