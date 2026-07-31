import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Company } from '../../models/company';
import { isNil } from 'lodash';
import { SearchService } from 'src/app/utils/services/search.service';
import { NotificationStatusEnum, AboutCompanyState } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ProfilesService } from '../../services/profiles.service';
import { ParametersService } from 'src/app/utils/services/parameters.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { DealCompanyOverviewService } from '../../../pipeline/services/deal-company-overview.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';

@Component({
  selector: 'app-add-company-profile',
  templateUrl: './add-company-profile.component.html',
  styleUrls: ['./add-company-profile.component.css'],
})
export class AddCompanyProfileComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  company: Company = new Company();
  submitted: Boolean = false;
  offices: any[];
  office: any;
  sectors = [];
  state: AboutCompanyState = new AboutCompanyState();
  groupIndustry: any[] = [];
  primarySectors = [];
  sectorsParams = [];
  constructor(
    public dealOverviewService: DealCompanyOverviewService,
    public featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public searchService: SearchService,
    private parameterService: ParametersService,
    private globalMessageService: GlobalMessageService,
    private permissionService: PermissionService,
    private profileServices: ProfilesService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.getCompanyParameters();
    if (!isNil(this.data)) {
      this.company = this.data.company;
      this.getCompanyInput();
    }
    this.getPrimarySectors();
  }
  getPrimarySectors() {
    this.primarySectors = this.parameterStorageService.dealOverviewParameters['sectors'];
    this.updateSector();
  }
  updateSector() {
    let sector: any[] = [];
    let groupIndustry: any[] = [];
    let industry: any[] = [];
    let subIndustry: any[] = [];
    this.primarySectors.forEach((element) => {
      if (this.company.sector.find((el) => el.id == element.id)) {
        sector.push(element);
        if (element.groupIdustries != undefined) {
          element.groupIdustries.forEach((child) => {
            if (this.company.groupIndustry.find((el) => el.id == child.id)) {
              groupIndustry.push(child);
            }
            child.industries.forEach((indus) => {
              if (this.company.industry.find((el) => el.id == indus.id)) {
                industry.push(indus);
              }
              indus.subIdustries.forEach((subIndusty) => {
                if (this.company.subIndustry.find((el) => el.id == subIndusty.id)) {
                  subIndustry.push(subIndusty);
                }
              });
            });
          });
        }
      }
    });
    this.company.sector = sector;
    this.company.groupIndustry = groupIndustry;
    this.company.industry = industry;
    this.company.subIndustry = subIndustry;
  }
  unSelectSector() {
    let newIndustries: any[] = [];
    this.company.sector.forEach((element) => {
      element.groupIdustries.forEach((indus) => {
        if (this.company.groupIndustry.find((el) => el.id == indus.id)) {
          newIndustries.push(indus);
        }
      });
    });
    this.company.groupIndustry = newIndustries;
  }
  getSectors() {
    this.sectorsParams = [];
    this.primarySectors.map((sec) => {
      this.sectorsParams.push(sec);
    });
  }

  getGroupIndustry() {
    this.groupIndustry = [];
    console.log('companysector==>', this.company.sector);
    this.company.sector.map((sec) => {
      sec.groupIdustries.map((element) => {
        this.groupIndustry.push(element);
      });
    });
    this.groupIndustry = [...this.groupIndustry];
  }
  getCompanyParameters() {
    this.offices = this.parameterStorageService.companyParameters.offices;
  }

  getCompanyInput() {
    this.data.company.sectors.map((sector) => {
      delete sector.parent;
      this.sectors.push(sector);
    });
    this.company.sectors = this.data.company.sectors;
  }

  save(invalidForm: Boolean) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }

    if (!this.validCompanySave()) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields Are Required',
        'Code Injection',
      );
      return;
    }

    this.profileServices.addCompanyProfile(this.company).subscribe(
      (res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Problem occured during the save',
          'error',
        );
      },
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  validCompanySave() {
    if (
      this.company.funds.length == 0 &&
      this.company.countries.length == 0 &&
      isNil(this.company.office) &&
      ((this.featureToggleService.isApplicable('SECTORS_MODE.GICS_SECTOR') && this.company.sectors.length == 0) ||
        (this.featureToggleService.isApplicable('SECTORS_MODE.PRIMARY_SECONDARY_SECTOR') &&
          this.company.sector.length == 0 &&
          this.company.groupIndustry.length == 0))
    ) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields Are Required',
        'Please enter one other field with the name  ',
      );
      return false;
    }
    return !isNil(this.company.name);
  }
  onClearFunds() {
    this.company.funds = [];
  }
}
