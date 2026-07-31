import { AfterViewInit, Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { AboutCompanyState, Deal, SubmittedForm, TableFilterConfig, NotificationStatusEnum } from 'models-lib';
import { isNil } from 'lodash';
import { AboutCompanyComponent } from 'company-deal-lib';
import { CustomAboutDealComponent } from '../../../pipeline/components/deal-details/profile/custom-about-deal/custom-about-deal.component';
import { CustomAboutCompanyComponent } from '../../../pipeline/components/custom-about-company/custom-about-company.component';
import { CompanyService } from '../../services/company.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AboutTheCompanyService } from '../../../pipeline/services/about-the-company.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-edit-company-details',
  templateUrl: './edit-company-details.component.html',
  styleUrls: ['./edit-company-details.component.css'],
})
export class EditCompanyDetailsComponent implements OnInit {
  @Input() data: any = {};

  @Output() companyUpdated: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Output() spinnerLoading = new EventEmitter<any>();

  @ViewChild('customAboutCompanyComponent') customAboutCompanyComponent: CustomAboutCompanyComponent;

  inputValidationState = {
    isValidCompanyName: true,
    isValidShortName: true,
    isValidAlias: true,
    isValidAddress: true,
    isValidFRBusinessDesc: true,
    isValidFRIndShareholding: true,
    isValidIdentYear: true,
  };
  oldCompanyName: string;
  oldCompanyShortName: string;
  aboutCompanyComponent: any;
  convertedDeals: Deal[] = [];
  state: AboutCompanyState = new AboutCompanyState();
  filterConfig: TableFilterConfig = new TableFilterConfig();
  sectorNames = '';
  isDuplicatedShortName: boolean = false;
  @Input() deal: any;
  yesNoOptions = [];
  translationData: any;
  constructor(
    private companyService: CompanyService,
    private globalMessageService: GlobalMessageService,
    private aboutTheCompanyService: AboutTheCompanyService,
    private translate: TranslateService,
  ) {
    this.translationData = this.translate.instant('COMPANY');

    this.yesNoOptions = [
      { label: this.translationData.HAS_GRANT_YES, value: true },
      { label: this.translationData.HAS_GRANT_NO, value: false },
    ];
  }

  ngOnInit(): void {
    this.getCompanyName();
  }

  getCompanyName() {
    this.oldCompanyName = this.data.company.name;
    this.oldCompanyShortName = this.data.company.shortName;
  }

  get associatedDealDatas(): any {
    return {
      isFillMandatoryMode: this.data.isFillMandatoryMode,
      convertedDeals: this.data.company.deals,
      filterConfig: this.filterConfig,
      deal: this.deal,
      sectorNames: this.sectorNames,
    };
  }

  cancel() {
    this.closeEvent.emit();
  }

  setAboutCompanyComponent() {
    this.aboutCompanyComponent = this.customAboutCompanyComponent.aboutCompanyComponent;
  }
  saveCompany() {
    this.setAboutCompanyComponent();
    this.aboutCompanyComponent.formRenderer1?.validSave();
    this.aboutCompanyComponent.formRenderer2?.validSave();
    this.aboutCompanyComponent.formRenderer3?.validSave();
    this.aboutCompanyComponent.formRenderer4?.validSave();
    this.aboutCompanyComponent.formRenderer5?.validSave();

    this.aboutCompanyComponent.getCompanyProfileFields();
    this.aboutCompanyComponent.state.submitted = true;
    if (!this.aboutCompanyComponent.validateCompanyProfile()) {
      return;
    }
    if (!this.aboutCompanyComponent.validCustomFields) {
      return;
    }
    if (!this.aboutCompanyComponent.company.submittedForm) {
      this.aboutCompanyComponent.company.submittedForm = new SubmittedForm();
    }
    //this.customAboutCompanyComponent.company.companyOwner = this.aboutCompanyComponent.owner;
    this.aboutCompanyComponent.company.companyOwners = [...this.aboutCompanyComponent.owners];
    this.companyService
      .checkCompanyNameOrShortNameExistence({
        name:
          this.oldCompanyName?.toLowerCase() == this.aboutCompanyComponent.company.name.toLowerCase()
            ? null
            : this.aboutCompanyComponent.company.name,
        shortName:
          this.oldCompanyShortName?.toLowerCase() == this.aboutCompanyComponent.company.shortName.toLowerCase()
            ? null
            : this.aboutCompanyComponent.company.shortName,
      })
      .subscribe((res) => {
        this.state.isDuplicateName = res.isDuplicatedName;
        this.isDuplicatedShortName = res.isDuplicatedShortName;
        if (!this.aboutCompanyComponent.validSave() && !this.aboutCompanyComponent.isFillMandatoryMode) {
          console.log('not valid save');
          return;
        }
        const hasCodeInjection = !(
          this.inputValidationState.isValidAddress &&
          this.inputValidationState.isValidAlias &&
          this.inputValidationState.isValidCompanyName &&
          this.inputValidationState.isValidFRBusinessDesc &&
          this.inputValidationState.isValidFRIndShareholding &&
          this.inputValidationState.isValidIdentYear &&
          this.inputValidationState.isValidShortName
        );
        if (hasCodeInjection) {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Some fields may contain code injection',
            'Code Injection',
          );
          return;
        }

        this.aboutCompanyComponent.extractCompanyKeyDates();
        console.log('custom keyfigures ');
        if (isNil(this.data.data.deal)) {
          this.companyService.updateCompany(this.aboutCompanyComponent.company).subscribe((res) => {
            this.aboutCompanyComponent.company.convertToCompany(res);
            this.aboutCompanyComponent.company.countriesOfOperations = [];
            this.aboutCompanyComponent.getCompanyKeyDate();
            this.companyUpdated.emit('save');
          });
        } else {
          // alert('B');
          this.aboutTheCompanyService
            .saveCompany(this.aboutCompanyComponent.company, this.data.data.deal.id)
            .subscribe((res) => {
              this.aboutCompanyComponent.company.convertToCompany(res);
              this.aboutCompanyComponent.getCompanyKeyDate();
              this.companyUpdated.emit('save');
            });
        }
      });
  }
  updateSpinnerState(newValue) {
    // this.spinnerLoading = newValue;
    this.spinnerLoading.emit(newValue);
  }
}
