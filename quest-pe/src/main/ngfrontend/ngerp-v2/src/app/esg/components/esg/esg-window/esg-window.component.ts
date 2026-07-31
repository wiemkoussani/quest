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
  ViewContainerRef,
} from '@angular/core';
import { VisitHistoryOptionsComponent } from '../visit-history-options/visit-history-options.component';
import { EnhancementsOptionsComponent } from '../enhancements-options/enhancements-options.component';
import { RiskRatingsOptionsComponent } from '../risk-ratings-options/risk-ratings-options.component';
import { CertificationsOptionsComponent } from '../certifications-options/certifications-options.component';
import { Table } from 'primeng/table';
import { Observable, Subscription } from 'rxjs';
import { Location } from 'src/app/esg/models/location';
import { RiskRating } from 'src/app/esg/models/risk-rating';
import { Enhancement } from 'src/app/esg/models/enhancement';
import { VisitHistory } from 'src/app/esg/models/visit-history';
import { Incident } from 'src/app/esg/models/incident';
import { EsgService } from 'src/app/esg/services/esg.service';
import { Certification } from 'src/app/esg/models/certification';
import { FicheESG } from 'src/app/esg/models/fiche-esg';
import { IncidentsOptionsComponent } from '../incidents-options/incidents-options.component';
import { FicheEsgParameter } from 'src/app/esg/models/fiche-esg-parameter';
import { Asdg } from 'src/app/esg/models/asdg';
import { Aps } from 'src/app/esg/models/aps';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  INTRO_CONFIG_PORTFOLIO,
  Util,
  WindowConfig,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { SearchService } from '../../../../utils/services/search.service';
import { isNil } from 'lodash';
import { AuditComponent, FilterService, SearchableEntityEnum } from 'utils-lib';
import { SiteLocation } from 'src/app/esg/models/site-location';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { RiskLevels } from 'src/app/esg/models/risk-levels';
import { AddSiteComponent } from '../../add-site/add-site.component';
import {
  ESG_STATS_CONFIG,
  SHAREHOLDING_STATS_CONFIG,
  VISIT_HISTORY_STATS_CONFIG,
} from 'src/app/shareholding/shareholder.config';
import { saveAs } from 'file-saver';
import { TranslateService } from '@ngx-translate/core';
import {
  CustomForm,
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  NotificationStatusEnum,
  STableConfig,
  SubModuleScopeEnum,
  TableColumn,
  CustomSectionDetails,
  CustomTabView,
} from 'models-lib';
import { RevisionsListComponent } from '../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../utils/config/audits.config';
import { EDIT_ACTION_PLAN_DIALOG_CONFIG } from '../esg-config';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { AuditsService } from '../../../../utils/services/audits.service';
import { APSValuation } from 'src/app/esg/models/APSValuation';
import { ApsRisksAndOpportunitiesComponent } from '../asprisks-and-opportunities/aps-risks-and-opportunities.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { FormBuilderService } from 'src/app/custom-form/services/form-builder.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableColumnEsgInitializer } from '../../../services/table-columun-esg-initializer.service';
import { TableColumnEditorBackendService } from '../../../../table/services/table-column-editor-backend.service';
import { UploadService } from 'src/app/utils/services/upload.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-esg-window',
  templateUrl: './esg-window.component.html',
  styleUrls: ['./esg-window.component.css'],
})
export class EsgWindowComponent extends AuditComponent implements OnInit {
  subscription: Subscription;
  @ViewChild('certification', { read: ViewContainerRef, static: true }) certificationContainerRef: ViewContainerRef;
  @ViewChild('enhancement', { read: ViewContainerRef, static: true }) enhancementContainerRef: ViewContainerRef;
  @ViewChild('incident', { read: ViewContainerRef, static: true }) incidentContainerRef: ViewContainerRef;
  @ViewChild('riskRating', { read: ViewContainerRef, static: true }) riskRatingContainerRef: ViewContainerRef;
  @ViewChild('visitHistory', { read: ViewContainerRef, static: true }) visitHistoryContainerRef: ViewContainerRef;

  @ViewChild('certificationTable', { static: true }) tableCertification: Table;
  @ViewChild('riskRatingTable', { static: true }) tableRiskRating: Table;
  @ViewChild('enhancementTable', { static: true }) tableEnhancement: Table;
  @ViewChild('visitHistoryTable', { static: true }) tableVisitHistory: Table;
  @ViewChild('IncidentTable', { static: true }) tableIncident: Table;

  @Input() notify: any;

  @Output() CertificationToModify = new EventEmitter<Certification>();
  @Output() titleCertification = new EventEmitter<String>();

  @Output() RiskRatingToModify = new EventEmitter<RiskRating>();
  @Output() titleRiskRating = new EventEmitter<String>();

  @Output() incidentToModify = new EventEmitter<Incident>();
  @Output() titleIncident = new EventEmitter<String>();

  dealId: number;
  companyId: number;

  htmlVariable: string = '<b>Some html.</b>';
  colsRiskrating: any[];
  ficheESG: FicheESG;
  ficheParameter: FicheEsgParameter;
  certification: Certification;
  investmentDate: Date;
  dateActionPlan: Date;
  hasUpdateAccess: boolean = true;

  sectors: string[] = [];
  subIndustries: string[] = [];

  Contacts: any[];
  riskFilterWord: string;
  riskFilterFields: any[] = ['name', 'entryLevel.value', 'currExitLevel.value'];
  incidentFilterWord: string;
  incidentFilterFields: any[] = [
    'date',
    'type.value',
    'severity.value',
    'personEnvolved',
    'workRelated',
    'cause',
    'actionsTaken',
  ];
  addLink: boolean = false;
  dropboxLink: string;
  sitesLocation: SiteLocation[] = [];
  nbOfSiteSections: number = 0;
  conf: any;
  data: any;
  isVisible: boolean;
  componentName: any;
  translateData: any;
  details: any;
  revisionId: number;

  submitted: boolean = false;
  validCustomFields: boolean = false;

  riskAndOpportunitiesPageTitle: string;
  customForm: CustomForm;
  customSection: CustomSectionDetails;
  customTabView: CustomTabView;
  incidentTableColumns = TableColumnEsgInitializer.getIncidentTableColumns();
  enhancementTableColumns = TableColumnEsgInitializer.getEnhancementTableColumns();
  visitHistoryTableColumns = TableColumnEsgInitializer.getVisitHistoryTableColumns();
  certificationsTableColumns = TableColumnEsgInitializer.getCertificationsTableColumns();
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    rowNumberPerPage: 3,
    includeSort: true,
    isNoRecordsVisible: false,
    maxHeight: '300px',
    isSearchEnabled: true,
  };
  autocompleteEntries: { [key: string]: any } = {};
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private translateService: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private auditService: AuditsService,
    private uploadService: UploadService,
    public searchService?: SearchService,
    private windowService?: WindowService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    private esgService?: EsgService,
    private confirmationDialogService?: ConfirmationDialogService,
    private globalMessageService?: GlobalMessageService,
    private windowConfigService?: WindowConfigService,
    private filterService?: FilterService,
    public featureToggleService?: FeatureToggleService,
    private parameterStorageService?: ParameterStorageService,
    private formBuilderService?: FormBuilderService,
  ) {
    super(sharedService);
    this.Contacts = [];
    this.Contacts.push({ firstName: 'test0', lastName: 'aderviatives0' });
    this.Contacts.push({ firstName: 'test1', lastName: 'aderviatives1' });
    this.Contacts.push({ firstName: 'test2', lastName: 'aderviatives2' });
    this.Contacts.push({ firstName: 'test3', lastName: 'aderviatives3' });
    this.ficheESG = new FicheESG();
    this.ficheESG.aps = new Aps();
    this.ficheESG.asdg = new Asdg();
    this.ficheESG.certifications = new Array<Certification>();
    this.ficheESG.riskRatings = new Array<RiskRating>();
    this.ficheESG.enhancements = new Array<Enhancement>();
    this.ficheESG.visitHistory = new Array<VisitHistory>();
    this.ficheESG.incidents = new Array<Incident>();
    this.ficheESG.documents = [];
    this.ficheESG.contacts = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
    this.translateService
      .get('ESG.RISK_AND_OPPORTUNITIES')
      .subscribe((res) => (this.riskAndOpportunitiesPageTitle = res));
  }

  ngOnInit() {
    this.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'ESG Snapshot',
    );
    this.initAllEsgTableColumns();
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.dealId).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: null,
          fieldSets: [],
        };
      },
    );

    this.ficheParameter = new FicheEsgParameter(this.featureToggleService);
    this.ficheParameter.country = new Location();
    this.ficheParameter.industrySectors = [];
    if (this.data.readOnly) {
      this.dealId = this.data.dealId;
      this.companyId = this.data.companyId;
    }
    this.getFicheESG();

    this.getFicheEsgParameter();
    this.colsRiskrating = [
      { field: 'name', header: 'Name' },
      { field: 'entryLevel.value', header: 'Level at entry' },
      { field: 'currExitLevel.value', header: 'Current/exit level' },
      { field: '', header: 'Options' },
    ];
  }

  updateEnhancementTableColumnsVisibility(tableColumns: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumns, ComponentIdentifierForVisibilityEnum.ENHANCEMENT_STABLE)
      .subscribe();
  }

  updateCertificationTableColumnsVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.CERTIFICATION_STABLE)
      .subscribe();
  }

  setFicheESGDetails() {
    this.ficheESG = this.data.ficheESG;
    this.ficheESG.aps = this.ficheESG.aps != null ? this.ficheESG.aps : new Aps();

    this.ficheESG.apsValuation = this.ficheESG.apsValuation != null ? this.ficheESG.apsValuation : new APSValuation();

    this.ficheESG.asdg = this.ficheESG.asdg != null ? this.ficheESG.asdg : new Asdg();

    this.ficheESG.riskLevels = this.ficheESG.riskLevels != null ? this.ficheESG.riskLevels : new RiskLevels();

    if (this.ficheESG.investmentDate) {
      this.investmentDate = new Date(this.ficheESG.investmentDate);
    }
    if (this.ficheESG.actionPlanDate) {
      this.dateActionPlan = new Date(this.ficheESG.actionPlanDate);
    }

    this.ficheESG.contacts.forEach((el) => {
      el.fullName = `${el.firstName} ${el.lastName}`;
    });
    if (!isNil(this.ficheESG.sitesLocation)) {
      this.sitesLocation = this.ficheESG.sitesLocation.length == 0 ? [] : this.ficheESG.sitesLocation;
      this.nbOfSiteSections = this.sitesLocation.length;
    }
  }

  viewHistory() {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = {
      entity: this.ficheESG,
      entityName: EntityAuditEnum.FICHEESG,
      companyId: this.companyId,
      dealId: this.dealId,
    };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  getFicheESG() {
    if (!isNil(this.dealId)) {
      this.getFicheEsgAtSpecificRevision().subscribe((res) => {
        this.ficheESG = res;
        this.ficheESG.aps = this.ficheESG.aps != null ? res.aps : new Aps();
        this.ficheESG.apsValuation = this.ficheESG.apsValuation != null ? res.apsValuation : new APSValuation();
        this.ficheESG.asdg = this.ficheESG.asdg != null ? res.asdg : new Asdg();
        this.ficheESG.riskLevels = this.ficheESG.riskLevels != null ? res.riskLevels : new RiskLevels();

        if (this.ficheESG.investmentDate) {
          this.investmentDate = new Date(this.ficheESG.investmentDate);
        }
        if (this.ficheESG.actionPlanDate) {
          this.dateActionPlan = new Date(this.ficheESG.actionPlanDate);
        }

        this.ficheESG.contacts.forEach((el) => {
          el.fullName = `${el.firstName} ${el.lastName}`;
        });

        if (!isNil(this.ficheESG.sitesLocation)) {
          this.sitesLocation = this.ficheESG.sitesLocation.length == 0 ? [] : this.ficheESG.sitesLocation;
          this.nbOfSiteSections = this.sitesLocation.length;
        }
      });
    } else {
      this.esgService.getFicheEsgByCompany(this.companyId).subscribe((res) => {
        this.ficheESG = res;
        this.ficheESG.aps = this.ficheESG.aps != null ? res.aps : new Aps();
        this.ficheESG.apsValuation = this.ficheESG.apsValuation != null ? res.apsValuation : new APSValuation();
        this.ficheESG.asdg = this.ficheESG.asdg != null ? res.asdg : new Asdg();
        this.ficheESG.riskLevels = this.ficheESG.riskLevels != null ? res.riskLevels : new RiskLevels();

        if (this.ficheESG.investmentDate) {
          this.investmentDate = new Date(this.ficheESG.investmentDate);
        }
        if (this.ficheESG.actionPlanDate) {
          this.dateActionPlan = new Date(this.ficheESG.actionPlanDate);
        }

        this.ficheESG.contacts.forEach((el) => {
          el.fullName = `${el.firstName} ${el.lastName}`;
        });
        if (!isNil(this.ficheESG.sitesLocation)) {
          this.sitesLocation = this.ficheESG.sitesLocation.length == 0 ? [] : this.ficheESG.sitesLocation;
          this.nbOfSiteSections = this.sitesLocation.length;
        }
      });
    }
  }

  getFicheEsgAtSpecificRevision(): Observable<any> {
    if (this.data.readOnly) {
      return this.esgService.getFicheEsgAtSpecificRevision(this.dealId, this.revisionId);
    }
    return this.esgService.getFicheEsg(this.dealId);
  }

  getFicheEsgParameter() {
    if (!isNil(this.dealId)) {
      this.getFicheEsgParameterFromSource(this.dealId, this.data.revisionId).subscribe((res) => {
        this.ficheParameter = Object.assign(this.ficheParameter, res);
        this.ficheParameter.isGics = this.featureToggleService.isApplicable('SECTORS_MODE.GICS_SECTOR');
        this.ficheParameter.convertFicheEsgSectors();
      });
    } else {
      this.esgService.getFicheEsgParameterByCompany(this.companyId).subscribe((res) => {
        this.ficheParameter = res;
        this.ficheParameter.isGics = this.featureToggleService.isApplicable('SECTORS_MODE.GICS_SECTOR');
        this.ficheParameter.convertFicheEsgSectors();
      });
    }
    let param = this.parameterStorageService.companyParameters;
    this.ficheParameter.eandsCategories = param['eandsCategories'];
    this.ficheParameter.scorings = param['scorings'];
    this.ficheParameter.grades = param['grades'];

    this.esgService.getRiskRatingParameter().subscribe((res) => {
      this.conf = res;
    });
  }

  getFicheEsgParameterFromSource(dealId, revisionId): Observable<any> {
    if (revisionId == null) {
      return this.esgService.getFicheEsgParameter(dealId);
    }
    return this.esgService.getFicheEsgParameterAtSpecificRevision(dealId, revisionId);
  }

  showDialog(component) {
    switch (component) {
      case 'visits history': {
        let windowConf = { ...VISIT_HISTORY_STATS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editVisitHistory;
        this.windowService
          .openWindowDeprecated(
            VisitHistoryOptionsComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.ADD_VISIT_HISTORY),
          )
          .then((editWindow) => {
            editWindow.onDataChange.subscribe((res) => {
              this.ficheESG.visitHistory.push(res);
              if (this.tableVisitHistory) {
                this.tableVisitHistory.totalRecords = this.ficheESG.visitHistory.length;
              }
            });
          });
        break;
      }
      case 'enhancement/improvements': {
        let windowConf = { ...ESG_STATS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editEnhancement;
        this.windowService
          .openWindowDeprecated(
            EnhancementsOptionsComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.ADD_ENHANCEMENT),
          )
          .then((editWindow) => {
            editWindow.onDataChange.subscribe((res) => {
              this.ficheESG.enhancements.push(res);
              if (this.tableEnhancement) {
                this.tableEnhancement.totalRecords = this.ficheESG.enhancements.length;
              }
            });
          });
        break;
      }
      case 'risk rating': {
        let windowConf = { ...EDIT_ACTION_PLAN_DIALOG_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editRiskRating;
        this.windowService
          .openWindowDeprecated(
            RiskRatingsOptionsComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.ADD_RISK_RATING),
          )
          .then((editWindow) => {
            editWindow.onDataChange.subscribe((res) => {
              this.ficheESG.riskRatings.push(res);
              if (this.tableRiskRating) {
                this.tableRiskRating.totalRecords = this.ficheESG.riskRatings.length;
              }
            });
          });
        break;
      }
      case 'certifications': {
        let windowConf = { ...ESG_STATS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editCertification;
        this.windowService
          .openWindowDeprecated(
            CertificationsOptionsComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CERTIFICATION),
          )
          .then((editWindow) => {
            editWindow.onDataChange.subscribe((res) => {
              this.ficheESG.certifications.push(res);
              if (this.tableCertification) {
                this.tableCertification.totalRecords = this.ficheESG.certifications.length;
              }
            });
          });
        break;
      }
      case 'incidents/accidents': {
        let windowConf = { ...VISIT_HISTORY_STATS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editIncident;
        this.windowService
          .openWindowDeprecated(
            IncidentsOptionsComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.ADD_INCIDENT_ACCIDENT),
          )
          .then((editWindow) => {
            editWindow.onDataChange.subscribe((res) => {
              this.ficheESG.incidents.push(res);
              if (this.tableIncident) {
                this.tableIncident.totalRecords = this.ficheESG.incidents.length;
              }
            });
          });
        break;
      }
      default: {
        break;
      }
    }
  }

  public editCertification(certification: Certification) {
    let windowConf = { ...ESG_STATS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editCertification;
    let data = { certificationToModify: certification };
    this.windowService
      .openWindowDeprecated(
        CertificationsOptionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_CERTIFICATION),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let index = this.ficheESG.certifications.indexOf(certification);
          this.ficheESG.certifications[index] = res;
        });
      });
  }

  public editRiskRating(riskRating: RiskRating) {
    let windowConf = { ...EDIT_ACTION_PLAN_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editRiskRating;
    let data = { riskRatingToModify: riskRating };
    this.windowService
      .openWindowDeprecated(
        RiskRatingsOptionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_RISK_RATING),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let index = this.ficheESG.riskRatings.indexOf(riskRating);
          this.ficheESG.riskRatings[index] = res;
        });
      });
  }

  public editEnhancement(enhancement: Enhancement) {
    let windowConf = { ...ESG_STATS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editEnhancement;
    let data = { enhancementToModify: enhancement };
    this.windowService
      .openWindowDeprecated(
        EnhancementsOptionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_ENHANCEMENT),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let index = this.ficheESG.enhancements.indexOf(enhancement);
          this.ficheESG.enhancements[index] = res;
        });
      });
  }

  public editVisitHistory(visitHistory: VisitHistory) {
    let windowConf = { ...VISIT_HISTORY_STATS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editVisitHistory;
    let data = { visitHistory: Util.copy(visitHistory) };
    this.windowService
      .openWindowDeprecated(
        VisitHistoryOptionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_VISIT_HISTORY),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let index = this.ficheESG.visitHistory.indexOf(visitHistory);
          this.ficheESG.visitHistory[index] = res;
        });
      });
  }

  public editIncident(incident: Incident) {
    let windowConf = { ...VISIT_HISTORY_STATS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editIncident;
    let data = { incidentToModify: incident };
    this.windowService
      .openWindowDeprecated(
        IncidentsOptionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_INCIDENT),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let index = this.ficheESG.incidents.indexOf(incident);
          this.ficheESG.incidents[index] = res;
        });
      });
  }

  deleteCertification(certification: Certification) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_CERTIFICATION).subscribe(() => {
      this.ficheESG.certifications.splice(this.ficheESG.certifications.indexOf(certification), 1);
    });
  }

  deleteRiskRating(riskRating: RiskRating) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_RISK_RATING).subscribe(() => {
      this.ficheESG.riskRatings.splice(this.ficheESG.riskRatings.indexOf(riskRating), 1);
    });
  }

  deleteEnhancement(enhancement: Enhancement) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_ENHANCEMENT).subscribe(() => {
      this.ficheESG.enhancements.splice(this.ficheESG.enhancements.indexOf(enhancement), 1);
    });
  }

  deleteVisitHistory(visitHistory: VisitHistory) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_VISIT_HISTORY).subscribe(() => {
      this.ficheESG.visitHistory.splice(this.ficheESG.visitHistory.indexOf(visitHistory), 1);
    });
  }

  deleteIncident(incident: Incident) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_INCIDENT).subscribe(() => {
      this.ficheESG.incidents.splice(this.ficheESG.incidents.indexOf(incident), 1);
    });
  }

  public update($event) {}

  save(ficheESG: FicheESG, invalidForm: boolean) {
    this.submitted = true;
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        this.details.SOME_FIELDS_CONTAIN_CODE_INJECTION,
        'Code Injection',
      );
      return;
    }
    if (!this.validCustomFields) return;

    this.ficheESG.sitesLocation = [...this.sitesLocation];

    if (!isNil(this.dealId)) {
      this.esgService.saveEsg(ficheESG, this.dealId).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          this.details.ESG_SAVED,
        );
        this.sitesLocation = [...res.sitesLocation];
      });
    } else {
      this.esgService.saveCompanyEsg(ficheESG, this.companyId).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          this.details.ESG_SAVED,
        );
        this.sitesLocation = [...res.sitesLocation];
      });
    }
  }

  addFullName(el: any) {
    el.fullName = `${el.firstName} ${el.lastName}`;
  }

  filterDataPage(param) {
    let table: Table;
    let tab: any[];
    let emptyFilter: boolean = false;
    let filterFields: any[];
    let filterWord: string;
    switch (param) {
      case 'risk': {
        table = this.tableRiskRating;
        tab = this.ficheESG.riskRatings;
        emptyFilter = this.riskFilterWord.length == 0;
        filterFields = this.riskFilterFields;
        filterWord = this.riskFilterWord;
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
      case 'risk': {
        table = this.tableRiskRating;
        tab = this.ficheESG.riskRatings;
        filterWord = this.riskFilterWord;
        break;
      }
    }
    if (!isNil(filterWord)) {
      filterWord = null;
      table.value = tab;
      table.totalRecords = tab.length;
    }
  }

  addSite() {
    let windowConf = { ...SHAREHOLDING_STATS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.addsite;
    const data: any = {
      site: null,
      parameters: this.ficheParameter.siteCategories,
    };
    this.windowService
      .openWindowDeprecated(
        AddSiteComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_SITE),
      )
      .then((siteWindow) => {
        siteWindow.onDataChange.subscribe((res) => {
          this.sitesLocation.push(res);
        });
      });
  }

  deleteSite(index: number) {
    this.sitesLocation.splice(index, 1);
    this.nbOfSiteSections--;
  }

  editSite(site: SiteLocation, index: number) {
    let windowConf = { ...SHAREHOLDING_STATS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.editSite;
    const data: any = {
      site,
      parameters: this.ficheParameter.siteCategories,
    };

    this.windowService
      .openWindowDeprecated(
        AddSiteComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_SITE),
      )
      .then((siteWindow) => {
        siteWindow.onDataChange.subscribe((res) => {
          this.sitesLocation[index] = res;
        });
      });
  }

  showLinkSection() {
    this.addLink = true;
    this.dropboxLink = this.ficheESG.dropboxLink != null ? this.ficheESG.dropboxLink : '';
  }

  saveLink() {
    this.ficheESG.dropboxLink =
      this.dropboxLink.length != 0
        ? this.dropboxLink.startsWith('http://') || this.dropboxLink.startsWith('https://')
          ? this.dropboxLink
          : `http://${this.dropboxLink}`
        : null;
    this.addLink = false;
  }

  exportFicheESG() {
    this.esgService.exportFicheESG(this.dealId).subscribe((res) => {
      this.downloadFile(res, 'ESG');
    });
  }

  downloadFile(res, title: string) {
    this.esgService.downloadDocument(res['id']).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, `${title}.xlsx`);
    });
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewEnhancementHistory(enhancement?) {
    let title = 'Revisions';
    var data = { entity: enhancement, entityName: EntityAuditEnum.ENHANCEMENT };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  viewVisitHistory(visitHistory?) {
    let title = 'Revisions';
    var data = { entity: visitHistory, entityName: EntityAuditEnum.VISITHISTORY };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  viewCertificationHistory(certification?) {
    let title = 'Revisions';
    var data = { entity: certification, entityName: EntityAuditEnum.CERTIFICATION };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  viewRiskRatingHistory(riskRating?) {
    let title = 'Revisions';
    var data = { entity: riskRating, entityName: EntityAuditEnum.RISKRATING };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  viewIncidentHistory(incident?) {
    let title = 'Revisions';
    var data = { entity: incident, entityName: EntityAuditEnum.INCIDENT };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  manageRisksAndOpportunities() {
    const windowConfig: WindowConfig = {
      width: 800,
      title: this.riskAndOpportunitiesPageTitle,
    };
    windowConfig.tutoInfo = INTRO_CONFIG_PIPELINE.apsRiskOpportunity;
    let data = { readOnly: this.data.readOnly, apsValuation: this.ficheESG.apsValuation, dealId: this.dealId };
    this.windowService.openWindow(ApsRisksAndOpportunitiesComponent, data, windowConfig).then((apsValuation) => {
      apsValuation.onDataChange.subscribe((res: APSValuation) => {
        this.ficheESG.apsValuation.socialAndEnvirAssess.risk = res.socialAndEnvirAssess.risk;
        this.ficheESG.apsValuation.socialAndEnvirAssess.opportunity = res.socialAndEnvirAssess.opportunity;

        this.ficheESG.apsValuation.labAndworkCond.risk = res.labAndworkCond.risk;
        this.ficheESG.apsValuation.labAndworkCond.opportunity = res.labAndworkCond.opportunity;

        this.ficheESG.apsValuation.pollPrevent.risk = res.pollPrevent.risk;
        this.ficheESG.apsValuation.pollPrevent.opportunity = res.pollPrevent.opportunity;

        this.ficheESG.apsValuation.commHealthSafeSec.risk = res.commHealthSafeSec.risk;
        this.ficheESG.apsValuation.commHealthSafeSec.opportunity = res.commHealthSafeSec.opportunity;

        this.ficheESG.apsValuation.landAquiAndInvolReset.risk = res.landAquiAndInvolReset.risk;
        this.ficheESG.apsValuation.landAquiAndInvolReset.opportunity = res.landAquiAndInvolReset.opportunity;

        this.ficheESG.apsValuation.bioConvAndSustNatResMan.risk = res.bioConvAndSustNatResMan.risk;
        this.ficheESG.apsValuation.bioConvAndSustNatResMan.opportunity = res.bioConvAndSustNatResMan.opportunity;

        this.ficheESG.apsValuation.indigenousPeoples.risk = res.indigenousPeoples.risk;
        this.ficheESG.apsValuation.indigenousPeoples.opportunity = res.indigenousPeoples.opportunity;

        this.ficheESG.apsValuation.culturalHeritage.risk = res.culturalHeritage.risk;
        this.ficheESG.apsValuation.culturalHeritage.opportunity = res.culturalHeritage.opportunity;
      });
    });
  }

  updateIncidentTableColumnsVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.INCIDENT_ACCIDENT_STABLE)
      .subscribe();
  }

  updateVisitHistoryTableColumnsVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.VISIT_HISTORY_STABLE)
      .subscribe();
  }

  private initAllEsgTableColumns() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.CERTIFICATION_STABLE,
      this.certificationsTableColumns,
    );
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.ENHANCEMENT_STABLE,
      this.enhancementTableColumns,
    );
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.INCIDENT_ACCIDENT_STABLE,
      this.incidentTableColumns,
    );
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.VISIT_HISTORY_STABLE,
      this.visitHistoryTableColumns,
    );
  }
  getDescriptionContact(id: any) {
    var description = '';
    const details = this.autocompleteEntries[id]?.extraDetails;

    if (details?.jobTitle) {
      if (description != '') description += '\t\u2022\t';
      description += details.jobTitle;
    }

    if (details?.employedBy) {
      if (description != '') description += '\t\u2022\t';
      description += details.employedBy;
    }
    return description;
  }
  processAutoCompleteEntry(entry: any) {
    const { type, extraDetails, id } = entry;
    if (this.autocompleteEntries.hasOwnProperty(id)) {
      return;
    }
    this.autocompleteEntries[id] = entry;
    this.loadImages(id, extraDetails, type);
    this.getCountries(id, extraDetails);
  }

  loadImages(id: any, data: any, type: any) {
    if (type === 'COMPANY') {
      this.getImage(id, data?.companyLogo);
    } else if (type === 'CONTACT') {
      this.getImage(id, data?.profilePicture || data?.businessCard);
    } else if (type === 'USER') {
      this.getImage(id, data?.image);
    }
  }

  getImageFromService(id: any, imgId: number) {
    if (imgId && id) {
      this.uploadService.downloadFile(imgId).subscribe(
        (data) => {
          this.createImageFromBlob(id, data);
        },
        (error) => {
          console.log(error);
        },
      );
    }
  }

  createImageFromBlob(id: string, image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.imageEntry[id] = reader.result;
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  getImage(id: any, logoId: any) {
    if (logoId) this.getImageFromService(id, logoId);
  }

  getCountries(id: any, extraDetails: any) {
    const countryName = extraDetails?.country?.replace(/\s+/g, '_');
    if (countryName) this.countryEntry[id] = `assets/img/countryFlag/${countryName}.png`;
  }
}
