import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  AfterViewInit,
} from '@angular/core';
import { SpvService } from 'src/app/portfolio/services/spv.service';
import { Spv } from 'src/app/portfolio/models/spv';
import { BankAccount, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import saveAs from 'save-as';
import { isNil } from 'lodash';
import { SearchService } from '../../../../../utils/services/search.service';
import { Table } from 'primeng/table';
import { AuditComponent, CustomSearchEntityEnum, FilterService } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../../../utils/services/global-message.service';

@Component({
  selector: 'app-spv-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css'],
})
export class ProfileComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('kyc', { static: false }) kycTable: Table;
  @ViewChild('bank', { static: false }) bankTable: Table;

  @Input() data;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @ViewChild('bankForm', { static: true }) bankForm: any;
  spv: Spv;

  bankAccount: BankAccount;
  parameters: any = [];
  documentsBankAccount: any[] = [];
  documentsKyc: any[] = [];
  documentsKycForm: any[] = [];
  descriptionDocumentsKyc: Text;

  isDialogAddBankAccountDisplayed: boolean = false;
  isAddKycDocDisplayed: boolean = false;
  submittedBankAccount: boolean = false;
  submitted: boolean = false;

  titleDialogBankAccount: string;
  limitDocumentName: string = '35';
  kycFilterWord: string;
  kycFilterFields: any[] = ['documentName', 'description'];
  bankAccountFilterWord: string;
  bankAccountFilterFields: any[] = ['beneficiaryName', 'beneficiaryBank', 'accountNumber', 'adress', 'codeSWIFT'];
  isDuplicatedShortName: any;
  isDuplicatedLegalName: any;
  oldShortName: string;
  userEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  searchContactUsers: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER, CustomSearchEntityEnum.CONTACT];

  constructor(
    private spvService: SpvService,
    private cfr: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    private filterService: FilterService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }
  ngOnInit() {
    this.bankAccount = new BankAccount();
    this.spv = new Spv();
    if (this.data != null) {
      if (this.data.readOnly) {
        this.spv = this.data.entity;
      } else {
        this.spvService.getSvpDetails(this.data.id).subscribe((res) => {
          this.spv = res;
          console.log('spv', this.spv);
        });
      }
    }
    this.spvService.getParameters().subscribe((res) => {
      res.regions.map((param) =>
        this.parameters.push({
          id: param.id,
          name: param.name,
          subRegion: null,
          region: null,
        }),
      );
    });
  }

  ngAfterViewInit() {
    // Force lower z-index on dialog masks after they render
    this.adjustDialogZIndex();
  }

  private adjustDialogZIndex() {
    // Use MutationObserver to catch when dialogs are added to DOM
    const observer = new MutationObserver(() => {
      const masks = document.querySelectorAll('.spv-bank-mask, .spv-kyc-mask');
      masks.forEach((mask: HTMLElement) => {
        mask.style.setProperty('z-index', '1122', 'important');
      });

      const dialogs = document.querySelectorAll('.spv-bank-dialog, .spv-kyc-dialog');
      dialogs.forEach((dialog: HTMLElement) => {
        dialog.style.setProperty('z-index', '1123', 'important');
      });
    });

    observer.observe(document.body, {
      childList: true,
      subtree: true,
    });
  }

  // Bank Account methods
  addBankAccount() {
    this.submittedBankAccount = false;
    this.titleDialogBankAccount = 'Add Bank Account';
    this.bankForm.control.markAsUntouched();
    this.bankForm.control.markAsPristine();
    this.isDialogAddBankAccountDisplayed = true;

    this.bankAccount = new BankAccount();
    this.documentsBankAccount = [];
    this.bankAccount.adress = null;
  }

  editBankAccount(id) {
    this.titleDialogBankAccount = 'Edit Bank Account';
    this.bankForm.control.markAsUntouched();
    this.bankForm.control.markAsPristine();
    this.isDialogAddBankAccountDisplayed = true;

    this.bankAccount = new BankAccount();

    const index = this.spv.bankAccounts.findIndex((ba) => ba.id == id);
    this.bankAccount = JSON.parse(JSON.stringify(this.spv.bankAccounts[index]));
    this.documentsBankAccount = this.bankAccount.documents;
  }

  deleteBankAcc(bankAccountId: number) {
    this.spvService.removeBankAccount(bankAccountId).subscribe((res) => {
      const index = this.spv.bankAccounts.findIndex((ba) => ba.id == bankAccountId);
      this.spv.bankAccounts.splice(index, 1);
    });
  }
  hideDialogBankAccount() {
    this.isDialogAddBankAccountDisplayed = false;
    this.bankAccount.adress = null;
  }

  validBankAccountSave() {
    return (
      !isNil(this.bankAccount.beneficiaryName) &&
      !isNil(this.bankAccount.beneficiaryBank) &&
      !isNil(this.bankAccount.ibanNumber) &&
      this.bankAccount.beneficiaryName.length != 0 &&
      this.bankAccount.beneficiaryBank.length != 0
    );
  }

  submitBankAccount(id?: number, invalidForm?: boolean) {
    this.submittedBankAccount = true;
    if (!this.validBankAccountSave()) {
      console.log('invalid');
      return;
    }
    if (!isNil(invalidForm) && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.bankAccount.documents = this.documentsBankAccount;

    this.spvService.saveBankAccount(this.bankAccount).subscribe((res) => {
      console.log(id);
      if (id) {
        const index = this.spv.bankAccounts.findIndex((ba) => ba.id == this.bankAccount.id);
        this.spv.bankAccounts[index] = res;
      } else this.spv.bankAccounts.push(res);
    });
    this.hideDialogBankAccount();
  }

  // KYC documents methods
  addKycDocuments() {
    this.documentsKyc = this.spv.documents;
    this.isAddKycDocDisplayed = true;
  }
  hideKYCDocuments() {
    this.isAddKycDocDisplayed = false;
  }
  submitKYCDocuments(files: any[], invalidForm: boolean) {
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    files.forEach((value) => {
      value.description = this.descriptionDocumentsKyc;
      this.spvService.uploadFile(value).subscribe();
      this.documentsKyc.push(value);
    });
    this.documentsKycForm = [];
    this.descriptionDocumentsKyc = null;
    this.isAddKycDocDisplayed = false;
  }
  deleteKYCDocument(fileId: number) {
    const index = this.spv.documents.findIndex((d) => d.id == fileId);
    this.spv.documents.splice(index, 1);
  }

  validateExistence(isLegalName: boolean) {
    if (isLegalName ? !isNil(this.spv.legalName) : !isNil(this.spv.shortName)) {
      (isLegalName
        ? this.spvService.checkSpvLegalNameExistence(this.spv.legalName)
        : this.spvService.checkSpvShortNameExistence(this.spv.shortName)
      ).subscribe((res) => {
        isLegalName ? (this.isDuplicatedLegalName = res.result) : (this.isDuplicatedShortName = res.result);
      });
    }
  }

  nameChanged(event) {
    if (isNil(this.spv.shortName) || this.spv.shortName == this.oldShortName) {
      this.spv.shortName = event;
      this.validateExistence(false);
    }
    this.oldShortName = this.spv.shortName;
    this.validateExistence(true);
  }

  validSave() {
    return (
      !isNil(this.spv.legalName) &&
      !isNil(this.spv.shortName) &&
      this.spv.shortName.length != 0 &&
      this.spv.legalName.length != 0
    );
  }

  onSubmit(invalidForm: boolean) {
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
    this.spvService.saveSvp(this.spv).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.SPV,
        );
        this.closeEvent.emit();
        this.dataChangeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.SPV,
        );
      },
    );
  }

  onCancel() {
    this.closeEvent.emit();
  }

  downloadFile(fileId, fileName) {
    this.spvService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        '`Document had been downloaded`',
        'Success',
      );
    });
  }
  stripHtmlTag(strInputCode): string {
    if (strInputCode != null) return strInputCode.replace(/<\/?[^>]+(>|$)/g, '');
    return '';
  }

  filterDataPage(param) {
    let table: Table;
    let tab: any[];
    let emptyFilter: boolean = false;
    let filterFields: any[];
    let filterWord: string;
    switch (param) {
      case 'kyc': {
        table = this.kycTable;
        tab = this.spv.documents;
        emptyFilter = this.kycFilterWord.length == 0;
        filterFields = this.kycFilterFields;
        filterWord = this.kycFilterWord;
        break;
      }
      case 'bank account': {
        table = this.bankTable;
        tab = this.spv.bankAccounts;
        emptyFilter = this.bankAccountFilterWord.length == 0;
        filterFields = this.bankAccountFilterFields;
        filterWord = this.bankAccountFilterWord;
        break;
      }
    }
    if (!emptyFilter) {
      let duplicateEntries: any[] = table.first != 0 ? tab.slice(0, table.first) : [];
      let page: any[] = tab.slice(table.first, table.first + 3);
      let filteredObjects: any[] = this.filterService.filter(page, filterFields, filterWord);
      filteredObjects.map((entry) => {
        duplicateEntries.push(entry);
      });
      table.value = duplicateEntries;
      table.totalRecords = tab.length;
    } else {
      table.value = tab;
      table.totalRecords = tab.length;
    }
  }

  onPageChange(event, param) {
    let table: Table;
    let filterWord: string;
    let tab: any[];
    switch (param) {
      case 'kyc': {
        table = this.kycTable;
        tab = this.spv.documents;
        filterWord = this.kycFilterWord;
        break;
      }
      case 'bank account': {
        table = this.bankTable;
        tab = this.spv.bankAccounts;
        filterWord = this.bankAccountFilterWord;
        break;
      }
    }
    if (!isNil(filterWord)) {
      filterWord = null;
      table.value = tab;
      table.totalRecords = tab.length;
    }
  }

  uploadBankAccountDocsFinishedEvent($event) {
    console.log('finished');
    this.processUploadedFiles(this.documentsBankAccount);
  }

  uploadKycDocsFinishedEvent($event) {
    console.log('finished');
    this.processUploadedFiles(this.documentsKycForm);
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
