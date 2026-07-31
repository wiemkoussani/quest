import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { CompanyDetails, CompanyKeyDate } from 'models-lib';
import { AuditComponent } from 'utils-lib';
import { AboutTheCompanyService } from '../../services/about-the-company.service';
import { SearchService } from '../../../utils/services/search.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AboutCompanyComponent } from 'company-deal-lib';

@Component({
  selector: 'app-custom-about-company',
  templateUrl: './custom-about-company.component.html',
  styleUrls: ['./custom-about-company.component.css'],
})
export class CustomAboutCompanyComponent extends AuditComponent implements OnInit {
  @Input() data: any = {};

  @Output() companyUpdated: EventEmitter<any> = new EventEmitter();
  @Output() updatedCompanyData: EventEmitter<any> = new EventEmitter();
  @Output() updatedDealData: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Output() spinnerLoading = new EventEmitter<any>();

  @ViewChild('aboutCompanyComponent') aboutCompanyComponent: AboutCompanyComponent;

  company: CompanyDetails = new CompanyDetails();
  owner: any; //Company Owner
  companyStatus: any;

  companyKeyDates: CompanyKeyDate[] = [];

  init = false;

  constructor(
    sharedService: SharedAuditService,
    protected aboutTheCompanyService: AboutTheCompanyService,
    public searchService: SearchService,
    public featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {}
  updateCompany(event) {
    this.updatedCompanyData.emit(event);
  }
  updateSpinnerState(newValue) {
    // this.spinnerLoading = newValue;
    this.spinnerLoading.emit(newValue);

  }
}
