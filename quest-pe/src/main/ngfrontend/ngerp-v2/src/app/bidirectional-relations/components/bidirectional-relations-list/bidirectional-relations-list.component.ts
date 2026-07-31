import { ChangeDetectorRef, Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { BidirectionalRelationService } from '../../services/bidirectional-relation.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_FUNDRAISING,
  ModalTypeEnum,
  WindowConfig,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AddBidirectionalRelationsComponent } from '../add-bidirectional-relations/add-bidirectional-relations.component';
import { EntityAuditEnum, NotificationStatusEnum, STableConfig } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { forkJoin, Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { DynamicLinkDto } from '../../models/DynamicLinkDto';
import { Table } from 'primeng/table';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { TableColumn } from 'src/app/utils/models/table-column';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TableUtil } from '../../../utils/models/table-util';
import { DynamicLinkConfig } from '../../dynamic-link-config';
import { AuditComponent, TableDirective } from 'utils-lib';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { DynamicLinkDescriptionComponent } from '../dynamic-link-description/dynamic-link-description.component';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-bidirectional-relations-list',
  templateUrl: './bidirectional-relations-list.component.html',
  styleUrls: ['./bidirectional-relations-list.component.css'],
})
export class BidirectionalRelationsListComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @ViewChild('relationTable') relationTable: Table;
  entityInvestorId: number;
  entityId: number;
  relationList: DynamicLinkDto[] = [];
  loadLinksMethod: Observable<any[]>;
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    rowNumberPerPage: 10,
    includeSort: false,
    isNoRecordsVisible: true,
  };
  tableUtil: TableUtil;
  tableColumns = [
    new TableColumn('Entity', 'entity.name', ''),
    new TableColumn('Entity Type', 'entity.type', ''),
    new TableColumn('Relation Type', 'linkType', 'linkType'),
    new TableColumn('Description', 'description', 'description'),
  ];
  tableDirective: TableDirective;
  displaySearch = false;
  realEntityTypes: string[] = [];
  dynamicLinkList: DynamicLinkDto[] = [];
  entityTypes: string[] = [];
  relationTypes: string[] = [];
  realRelationTypes: string[] = [];
  items: { visible: boolean; icon: string; command: () => void }[];
  translate: TranslatePipe = new TranslatePipe(this.translateService, this.cdr);
  selectedEntityName: DynamicLinkDto;
  selectedEntityType: string[] = [];
  selectedRelationType = [];
  filterForm: FormGroup = this.fb.group({
    selectedEntityName: [''],
    selectedEntityType: [[]],
    selectedRelationType: [[]],
  });
  translationSubType: Map<string, string> = new Map<string, string>();
  translationType: Map<string, string> = new Map<string, string>();
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'selectedEntityName', isPresent: false, value: 'Entity Name', content: [], field: 'entityName' },
    { name: 'selectedEntityType', isPresent: false, value: 'Entity Type', content: [], field: null },
    { name: 'selectedRelationType', isPresent: false, value: 'Relation Type', content: [], field: null },
  ];
  currentSavedSearchName = '';
  protected readonly DynamicLinkDto = DynamicLinkDto;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    private filterCalculatorService: FilterCalculatorService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private relationService: BidirectionalRelationService,
    private fb: UntypedFormBuilder,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
    private cdr: ChangeDetectorRef,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.relationService.filter.next({ entityName: '', linkType: '', entityTypes: [], relationTypes: [] });
    this.loadData();
    this.relationService.getAllDynamicLinksWithEntityId(this.entityId).subscribe((res) => {
      this.dynamicLinkList = res;
      this.entityTypes = Array.from(new Set(this.dynamicLinkList.map((item) => item.entityType)));
      this.relationTypes = Array.from(
        new Set(
          this.dynamicLinkList.map((item) =>
            item.linkSubType ? `${item.linkType}(${item.linkSubType})` : item.linkType,
          ),
        ),
      );
      let entityRelationTranslatedElements = this.dynamicLinkList.map((item) => {
        if (item.linkSubType) {
          this.translationSubType.set(this.translate.transform(item.linkSubType.trim()), item.linkSubType.trim());
        }
        if (item.linkType) {
          this.translationType.set(this.translate.transform(item.linkType.trim()), item.linkType.trim());
        }
        return item.linkSubType
          ? `${this.translate.transform(item.linkType)}(${this.translate.transform(item.linkSubType, this)})`
          : this.translate.transform(item.linkType);
      });

      this.realRelationTypes = Array.from(new Set(entityRelationTranslatedElements));
      this.realEntityTypes = Array.from(new Set(this.dynamicLinkList.map((item) => item.entityType)));
    });
    this.tableUtil = new TableUtil(
      this.relationService.loadDynamicLinks,
      DynamicLinkConfig.getDynamicLinkTableColumns,
      null,
      this.getFieldMapper(),
    );
  }

  loadData() {
    let observableArray: Observable<any>[] = [this.relationService.loadRelations(this.entityId)];
    if (this.entityInvestorId != null) {
      this.relationService.overrideEntityId(this.entityInvestorId);
      this.relationService.updateIsInvestorState(true);
    } else {
      this.relationService.updateIsInvestorState(false);
    }
    if (this.loadLinksMethod) {
      observableArray.push(this.loadLinksMethod);
    }

    forkJoin(observableArray)
      .pipe(
        map(([relations, links]: [any[], any[]]) => {
          return [...relations, ...(links || [])];
        }),
      )
      .subscribe(
        (mergedData) => {
          this.relationList = mergedData;
        },
        (error) => {
          console.error('Error occurred: ', error);
        },
      );
  }

  addRelation() {
    const windowConf = {
      width: 300,
      title: '',
      centered: true,
      tutoInfo: INTRO_CONFIG_CONTACT.addBidirectionalRelation,
    };

    const data = {
      relationId: null,
      relationOwnerId: this.entityId,
    };
    this.windowService
      .openWindow(
        AddBidirectionalRelationsComponent,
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
          this.relationList.unshift(relation);
        });
        window.onClose.subscribe((closeEvent) => {
          this.relationService.filter.next({ entityName: '', linkType: '', entityTypes: [] });
          this.tableDirective.reloadTable();
        });
      });
  }

  editRelation(rowIndex: any, relation: DynamicLinkDto) {
    if (relation.bidirectional) {
      this.openBidirectionalWindow(relation, rowIndex);
    } else {
      this.openDynamicLinkDescriptionEditorWindow(relation, rowIndex);
    }
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  removeRelation(deletedIndex: any, deletedRelation: DynamicLinkDto) {
    if (!deletedRelation.bidirectional) {
      let modalConfig: WindowConfig = {
        type: ModalTypeEnum.ALERT,
        title: 'Alert',
        width: 400,
        height: 200,
      };
      this.confirmationDialogService
        .displayDetailsModal('This relation is interpreted and could not be deleted', modalConfig)
        .subscribe();
    } else {
      this.confirmationDialogService
        .displayConfirmModal('Are you sure you want to delete this relation ?')
        .subscribe(() => {
          this.relationService.deleteRelation(deletedRelation.linkId).subscribe((res) => {
            this.relationList.splice(deletedIndex, 1);
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Relation has been deleted successfully',
            );
            this.tableDirective.reloadTable();
          });
        });
    }
  }

  viewHistory(relation?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    relation.id = relation.linkId;
    const data = {
      entity: relation,
      entityName: relation.bidirectional ? EntityAuditEnum.BidirectionalRelation : EntityAuditEnum.DynamicLink,
    };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  getFieldMapper(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    return fieldMapping;
  }

  closeSideBar() {
    this.displaySearch = false;
  }

  onResetClick() {
    this.cleanForm();
    this.updateQTableFilter({
      entityName: '',
      linkType: '',
      entityTypes: [],
      relationTypes: [],
    });
    this.closeFilterSideBar();
    this.updateSavedSearchInfoName('');
    this.synchronizeWithNgModel();
    this.updateFilterCounter();
    this.reloadTable();
  }

  onFilterClick() {
    let relationTypes = this.selectedRelationType.map((relation) => {
      let regex = /\(([^)]+)\)/;
      if (relation.indexOf('(') != -1) {
        let linkSubtype = relation.substring(relation.indexOf('(') + 1, relation.length - 1).trim();
        if (this.translationSubType.get(linkSubtype) != null || this.translationSubType.get(linkSubtype) !== '') {
          let replacedString = relation.trim().replace(regex, `(${this.translationSubType.get(linkSubtype)})`);
          replacedString =
            this.translationType.get(replacedString.substring(0, replacedString.indexOf('('))) +
            replacedString.substring(replacedString.indexOf('('));
          return replacedString;
        }
      } else {
        return this.translationType.get(relation.trim());
      }
    });

    let filterObject = {
      entityName: this.selectedEntityName?.entityName ?? '',
      linkType: '',
      entityTypes: this.selectedEntityType,
      relationTypes,
    };
    this.synchronizeWithNgModel();
    this.updateQTableFilter(filterObject);
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  searchEntities(event: any) {
    this.relationService.getAllDynamicLinksWithEntityId(this.entityId).subscribe((res) => {
      this.dynamicLinkList = [
        ...res
          .filter((dynamicLink) => dynamicLink.entityName.toLowerCase().includes(event.query.toLowerCase()))
          .filter((link, index, self) => index === self.findIndex((t) => t.entityName === link.entityName)),
      ];
    });
  }

  clear() {
    this.relationService.getAllDynamicLinksWithEntityId(this.entityId).subscribe((res) => (this.dynamicLinkList = res));
  }

  searchMultipleEntities(event: any) {
    this.entityTypes = [...this.realEntityTypes.filter((type) => type.includes(event.query.toUpperCase()))];
  }

  searchMultipleRelations(event: any) {
    this.relationTypes = [...this.realRelationTypes.filter((type) => type.includes(event.query.toUpperCase()))];
  }

  getEntityRelated(link: DynamicLinkDto) {
    this.relationService
      .getEntityRelated(link.linkId, link.bidirectional)
      .toPromise()
      .then((componentConfig) => {
        this.windowService.openWindowDeprecated(
          componentConfig.component,
          componentConfig.data,
          componentConfig.windowConfig,
        );
      });
  }

  onEntityTypeCellClick(link: DynamicLinkDto) {
    this.displaySearch = true;
    this.selectedEntityType = [];
    this.selectedEntityType.push(link.entityType);
    this.selectedEntityType = [...this.selectedEntityType];
  }

  onRelationEntityCellClick(link: DynamicLinkDto) {
    this.displaySearch = true;
    this.selectedRelationType = [];
    if (link.linkSubType) {
      this.selectedRelationType.push(
        `${this.getValueFromKey(this.translationType, link.linkType.trim())}(${this.getValueFromKey(
          this.translationSubType,
          link.linkSubType.trim(),
        )})`,
      );
    } else {
      this.selectedRelationType.push(this.getValueFromKey(this.translationType, link.linkType.trim()));
    }
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    this.selectedEntityName = savedForm.formPatcher.selectedEntityName;
    this.selectedEntityType = savedForm.formPatcher.selectedEntityType;
    this.selectedRelationType = savedForm.formPatcher.selectedRelationType;
    this.synchronizeWithNgModel();
    this.updateFilterCounter();
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  synchronizeWithNgModel() {
    this.filterForm.patchValue({
      selectedEntityName: this.selectedEntityName,
      selectedEntityType: this.selectedEntityType,
      selectedRelationType: this.selectedRelationType,
    });
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateQTableFilter({
      entityName: '',
      linkType: '',
      entityTypes: [],
      relationTypes: [],
    });
    this.synchronizeWithNgModel();
    this.updateFilterCounter();
    this.reloadTable();
  }

  private openBidirectionalWindow(relation: DynamicLinkDto, rowIndex: any) {
    const windowConf = {
      width: 300,
      title: '',
      centered: true,
      tutoInfo: INTRO_CONFIG_CONTACT.addBidirectionalRelation,
    };
    let data: any = {
      relationId: relation.linkId,
      relationOwnerId: this.entityId,
    };
    if (relation) {
      data = { ...data, isReadOnlyAccessRights: this.data.isReadOnlyAccessRights };
    }
    this.windowService
      .openWindow(
        AddBidirectionalRelationsComponent,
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
          this.dynamicLinkList = [...this.dynamicLinkList];
        });
        window.onClose.subscribe((closeEvent) => {
          this.tableDirective.reloadTable();
        });
        this.dynamicLinkList = [...this.dynamicLinkList];
      });
  }

  private openDynamicLinkDescriptionEditorWindow(relation: DynamicLinkDto, rowIndex: any) {
    const windowConf = {
      width: 300,
      title: '',
      centered: true,
      tutoInfo: INTRO_CONFIG_CONTACT.addBidirectionalRelation,
    };
    let data: any = { ...relation };
    if (relation) {
      data = { ...data, isReadOnlyAccessRights: this.data.isReadOnlyAccessRights };
    }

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

          this.dynamicLinkList[rowIndex] = relation;
        });
        window.onClose.subscribe((closeEvent) => {
          this.tableDirective.reloadTable();
        });
      });
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  private getValueFromKey(map: Map<string, string>, searchKey: string) {
    for (const [key, value] of map.entries()) {
      if (value === searchKey) return key;
    }
    return undefined;
  }

  private updateQTableFilter(filterObject: any) {
    this.relationService.filter.next(filterObject);
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private closeFilterSideBar() {
    this.displaySearch = false;
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  private cleanForm() {
    this.selectedEntityName = null;
    this.selectedRelationType = [];
    this.selectedEntityType = [];
  }
}
