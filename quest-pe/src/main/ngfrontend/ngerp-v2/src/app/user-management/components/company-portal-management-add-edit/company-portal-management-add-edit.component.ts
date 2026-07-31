import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Company, NotificationStatusEnum } from 'models-lib';
import { UsersService } from '../../services/users.services';
import { isNil } from 'lodash';
import { CompanyportalmanagmentService } from '../../services/company-portal-management.services';
import { SearchService } from 'src/app/utils/services/search.service';
import { SelectItem } from 'primeng/api';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { Observable } from 'rxjs';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
@Component({
  selector: 'app-company-portal-management-add-edit',
  templateUrl: './company-portal-management-add-edit.component.html',
  styleUrls: ['./company-portal-management-add-edit.component.css'],
})
export class CompanyPortalManagementAddEditComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  company: Company;
  alreadyExists: Boolean = false;
  isVisibleSelectedCompany: Boolean = false;
  validmail: Boolean = false;
  submitted: Boolean = false;
  readOnly: Boolean = false;
  alreadyExistsUserName: Boolean = false;

  oldCompanyUserName: String = '';

  rowsOptions: SelectItem[] = [
    { label: 'Company', value: 'COMPANY' },
    { label: 'Sicar', value: 'SICAR' },
  ];
  selectedType: string;
  searchMethode: (word: string) => Observable<any>;
  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private globalMessageService: GlobalMessageService,
    private usersServices: UsersService,
    private companyportalmanagmentService: CompanyportalmanagmentService,
    public searchService: SearchService,
  ) {
    super(sharedService);
    this.company = new Company();
  }

  ngOnInit() {
    if (!isNil(this.data)) {
      this.readOnly = true;
      this.isVisibleSelectedCompany = true;
      this.company = this.data.company;
      this.company.userName = this.data.company.login;
      this.oldCompanyUserName = this.company.userName;
      if (!isNil(this.data.company.type) && this.data.company.type.value == 'SICAR') {
        this.selectedType = 'SICAR';
        this.searchService.searchSicarCompanies(this.data.company.company).subscribe((res) => {
          this.company.company = res[0];
        });
      } else {
        this.selectedType = 'COMPANY';
        this.searchService.searchDealCompanies(this.data.company.company).subscribe((res) => {
          this.company.company = res[0];
        });
      }
    }
  }

  validateUserName() {
    this.alreadyExistsUserName = false;
    if (this.company.userName != null && this.oldCompanyUserName != this.company.userName) {
      if (this.company.userName.length > 0) {
        this.companyportalmanagmentService.companyPortalUsernameValidation(this.company.userName).subscribe((res) => {
          this.alreadyExistsUserName = res.alreadyExists;
        });
      }
    }
  }

  determineSearchFunction() {
    if (this.selectedType == 'SICAR') {
      return this.searchService.searchSicarCompanies;
    }
    return this.searchService.searchDealCompanies;
  }

  chooseType() {
    this.searchMethode = this.determineSearchFunction();
    this.submitted = false;
    this.isVisibleSelectedCompany = true;
    this.company.company = '';
  }
  setCompanyPortalUsername() {
    this.company.userName = this.data.company.login;
  }

  validateEmail() {
    if (this.company.email != null) {
      if (this.company.email.length > 0) {
        this.usersServices.emailValidation(this.company.email).subscribe((res) => {
          this.alreadyExists = res.alreadyExists;
        });
      }
    }
  }

  validateMail() {
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    this.validmail = re.test(String(this.company.email).toLowerCase());
    return re.test(String(this.company.email).toLowerCase());
  }

  validSave(): boolean {
    return (
      !isNil(this.company.firstName) &&
      !isNil(this.company.lastName) &&
      !isNil(this.company.userName) &&
      !isNil(this.company.company) &&
      !isNil(this.selectedType) &&
      !this.alreadyExists &&
      !this.alreadyExistsUserName &&
      this.validateMail()
    );
  }

  addCompany(invalidForm: Boolean) {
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
    this.company.login = this.company.userName;
    this.companyportalmanagmentService.postCompanyUser(this.company).subscribe(
      (res) => {
        console.log('user saved successfully.');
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
}
