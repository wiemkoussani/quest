import { HttpClient } from '@angular/common/http';
import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { UntypedFormBuilder } from '@angular/forms';
import { EntityAuditEnum, NotificationStatusEnum, TableUtil } from 'models-lib';
import { OverlayPanel } from 'primeng/overlaypanel';
import { Subject } from 'rxjs';
import { DynamicLinkDescriptionComponent } from 'src/app/bidirectional-relations/components/dynamic-link-description/dynamic-link-description.component';
import { DynamicLinkConfig } from 'src/app/bidirectional-relations/dynamic-link-config';
import { DynamicLinkDto } from 'src/app/bidirectional-relations/models/DynamicLinkDto';
import { DynamicLinkFilter } from 'src/app/bidirectional-relations/models/DynamicLinkFilter';
import { DynamicLinkService } from 'src/app/bidirectional-relations/services/dynamic-link.service';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { formControlProperty } from 'src/app/utils/models/table/form-control-property';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { FilterCalculatorService } from 'src/app/utils/services/table/filterCalculator';
import { TableDirective } from 'utils-lib';
import { INTRO_CONFIG_FUNDRAISING, Window, WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-user-dynamic-link',
  templateUrl: './user-dynamic-link.component.html',
  styleUrls: ['./user-dynamic-link.component.css'],
})
export class UserDynamicLinkComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true })
  tableUtil: TableUtil;
  tableDirective: TableDirective;
  userDynamicLinksFilterForm = this.fb.group({
    relatedEntity: [[]],
    entityTypes: [[]],
    relationTypes: [[]],
  });
  displaySearch: boolean;
  pageLoaderSubject: Subject<boolean> = new Subject();
  filterFormUpdaterSubject: Subject<boolean> = new Subject();
  dynamicLinkFilter: DynamicLinkFilter;
  typesValue: any[] = [];
  relationsValue: any[] = [];
  namesValue: any[] = [];
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'relatedEntity', isPresent: false, value: 'Entity', content: [], field: 'value' },
    { name: 'entityTypes', isPresent: false, value: 'Entity Type', content: [], field: 'value' },
  ];
  constructor(
    private moduleLoadService: ModuleLoadService,
    private dynamicLinkService: DynamicLinkService,
    private httpClient: HttpClient,
    private featureToggleService: FeatureToggleService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private filterCalculatorService: FilterCalculatorService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.dynamicLinkService.updateUserId(this.data.user.id);
    this.tableUtil = new TableUtil(
      this.dynamicLinkService.getUserDynamicLink,
      DynamicLinkConfig.getDynamicLinkTableColumns,
      null,
      this.getFieldMapper(),
    );
    this.dynamicLinkService.getDynamicLinksParameters().subscribe((res) => {
      this.typesValue = this.getEntityTypes(res['entityTypes']);
      this.relationsValue = this.getEntityTypes(res['relationTypes']);
      this.namesValue = this.getEntityTypes(res['entityNames']);
    });
  }

  getFieldMapper(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    return fieldMapping;
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  editRelation(relation: DynamicLinkDto) {
    const windowConf = {
      width: 300,
      title: '',
      centered: true,
    };
    const data = { ...relation, isUserDynamicLink: true };

    this.windowService
      .openWindow(
        DynamicLinkDescriptionComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Add Relation'),
      )
      .then((window) => {
        window.onDataChange.subscribe((relation) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Relation has been saved successfully',
            'Success',
          );
          this.tableDirective.reloadTable();
        });
        window.onClose.subscribe((closeEvent) => {
          this.tableDirective.reloadTable();
        });
      });
  }

  viewHistory(relation?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    relation.id = relation.linkId;
    const data = {
      entity: relation,
      entityName: EntityAuditEnum.USER_DYNAMIC_LINK,
    };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
  closeFilterSideBar() {
    this.displaySearch = false;
  }

  resetFilter() {
    this.closeFilterSideBar();
    this.cleanForm();
    this.updateQTableFilter();
    this.reloadTable();
  }

  reloadTable() {
    this.tableDirective.reloadTable();
  }
  cleanForm() {
    this.userDynamicLinksFilterForm.patchValue({
      relatedEntity: [],
      entityTypes: [],
      relationTypes: [],
    });
  }

  onFilterClick() {
    this.updateQTableFilter();
    this.updateFilterCounter();
    this.closeFilterSideBar();
    this.reloadTable();
  }

  unSelectType(event) {}

  getEntityTypes(types): any[] {
    return Object.values(types).map((value) => ({
      name: value,
      value,
    }));
  }

  private updateQTableFilter() {
    let filter = this.userDynamicLinksFilterForm.value;
    let dynamicLinkFilter = new DynamicLinkFilter(filter);
    this.dynamicLinkService.filter.next(dynamicLinkFilter);
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.userDynamicLinksFilterForm,
      this.formControlProperties,
    );
  }
}
