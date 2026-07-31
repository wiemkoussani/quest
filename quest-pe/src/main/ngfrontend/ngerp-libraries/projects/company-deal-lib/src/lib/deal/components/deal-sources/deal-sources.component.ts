import { Component, ElementRef, EventEmitter, Inject, Input, OnInit, Output, Renderer2 } from '@angular/core';
import {
  AuditComponent,
  CustomSearchEntityEnum,
  SharedAuditServiceInterface,
  WindowDisplayConfiguration,
} from 'utils-lib';
import { DealServiceInterface } from '../../../interfaces/deal-service.interface';
import { SearchServiceInterface } from '../../../interfaces/search-service.interface';
import { DealSource } from 'models-lib';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';

@Component({
  selector: 'lib-deal-sources',
  templateUrl: './deal-sources.component.html',
  styleUrls: ['./deal-sources.component.css'],
})
export class DealSourcesComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  dealSource: DealSource = new DealSource();
  submitted: boolean = false;
  parameters: any;
  componentName: any;
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  searchingList: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.INVESTOR,
    CustomSearchEntityEnum.USER,
    CustomSearchEntityEnum.FUND,
  ];

  constructor(
    @Inject('SearchService') public searchService: SearchServiceInterface,
    @Inject('DealService') private dealService: DealServiceInterface,
    @Inject('TranslateService') public translateService: any,
    @Inject('FeatureToggleService')
    public featureToggleService: FeatureToggleServiceInterface,
    @Inject('SharedAuditService') sharedService: SharedAuditServiceInterface,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }
  ngOnInit(): void {
    this.translateService.get('HOME').subscribe((res) => {
      this.componentName = res;
    });
    if (this.data.parameters != null) {
      this.parameters = this.data.parameters;
      this.selectDefaultValue();
    } else {
      this.getDealSourcesParameters();
    }
    this.dealSource = this.data.dealSource;
  }

  getDealSourcesParameters() {
    this.dealService.getDealSourceParameters().subscribe((res) => {
      this.parameters = res;
      this.selectDefaultValue();
    });
  }

  selectDefaultValue() {
    this.parameters.forEach((parameter) => {
      if (parameter.defaultValue) {
        this.dealSource.sourceType = parameter;
      }
    });
  }

  save() {
    this.submitted = true;
    if (this.dealSource.source == undefined) {
      return;
    }
    if (this.data.dealId != null) {
      this.dealService.saveDealSource(this.data.dealId, this.dealSource).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    } else {
      this.dataChangeEvent.emit(this.dealSource);
      this.closeEvent.emit();
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
