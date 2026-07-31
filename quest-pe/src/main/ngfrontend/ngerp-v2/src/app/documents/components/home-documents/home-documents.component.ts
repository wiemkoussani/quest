import { Component, ComponentRef, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { DocumentsFilter } from '../../models/documentsFilter';
import { DocumentLinkedToEnum } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/documents/DocumentLinkedToEnum.enum';
import { TranslateService } from '@ngx-translate/core';
import { QuestDocumentsComponent } from '../quest-documents/quest-documents.component';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { Window } from 'window-lib';
import { DocumentsService } from '../../services/documents.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';

@Component({
  selector: 'app-home-documents',
  templateUrl: './home-documents.component.html',
  styleUrls: ['./home-documents.component.css'],
})
export class HomeDocumentsComponent extends Window implements OnInit {
  @ViewChild('QuestDocuments', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  questDocumentComponent: ComponentRef<QuestDocumentsComponent>;

  translatedData: any;
  treeData: any[];
  selectedModule: any[] = [];
  documentLinkedToEnum: DocumentLinkedToEnum[] = [];
  documentSources: any[] = [];
  isPageLoading: boolean = false;
  isGridView: boolean = false;

  constructor(
    public translateService: TranslateService,
    private moduleLoadService: ModuleLoadService,
    public documentsService: DocumentsService,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.getTranslation();
    this.initTree();
  }

  getTranslation() {
    this.translateService.get('DOCUMENT').subscribe((res) => {
      this.translatedData = res;
    });
  }
  getDirectTranslation(key: string) {
    let string = null;
    this.translateService.get(key).subscribe((res) => {
      string = res;
    });
    return string;
  }

  initTree() {
    let parentNodes = [
      {
        label: this.translatedData.FOLDER?.CONTACT ?? 'Contact',
        expanded: true,
        id: 'CONTACT',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_CONTACTS',
      },
      {
        label: this.translatedData.FOLDER?.DEAL ?? 'Deal',
        expanded: false,
        id: 'DEAL',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_PIPELINE',
      },
      {
        label: this.translatedData.FOLDER?.COMPANY ?? 'Company',
        id: 'COMPANY',
        expanded: false,
        children: [],
        visibilityKey: 'HOME.SIDEBAR_COMPANIES',
      },
      {
        label: this.translatedData.FOLDER?.FUND ?? 'Fund',
        expanded: false,
        id: 'FUND',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_FUNDS',
      },
      {
        label: this.translatedData.FOLDER?.INVESTOR ?? 'Investor',
        expanded: false,
        id: 'INVESTOR',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_INVESTORS',
      },
      {
        label: this.translatedData.FOLDER?.VEHICLE ?? 'Vehicle',
        expanded: false,
        id: 'VEHICLE',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_INVESTORS',
      },
      {
        label: this.translatedData.FOLDER?.COMMITEE ?? 'Committee',
        expanded: false,
        id: 'COMMITTEE',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_COMMITTEE_LIST',
      },
      {
        label: this.translatedData.FOLDER?.SPV ?? 'SPV',
        expanded: false,
        id: 'SPV',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_PORTFOLIO_SPV',
      },
    ];
    this.documentsService.getAllDocumentsSources().subscribe((sources) => {
      sources.forEach((source) => {
        const parentNode = parentNodes.find((node) => node.id === source.moduleName);
        if (parentNode) {
          parentNode.children.push({
            label: this.getDirectTranslation(source.sectionName) ?? source.sectionName,
            id: source.id,
            expanded: true,
          });
        }
      });
      parentNodes = parentNodes.filter((node) => this.featureToggleService.isVisible(node.visibilityKey));

      this.treeData = parentNodes;
    });
  }

  async onCheckboxChange(node: any) {
    if (!this.questDocumentComponent) {
      await this.insertQuestDocumentComponent();
    }

    this.questDocumentComponent.instance.filter = new DocumentsFilter();
    this.selectedModule = [];

    this.selectedModule.push(node.id);

    this.documentLinkedToEnum = [];
    this.documentSources = [];
    this.documentSources.push(node.id);

    this.questDocumentComponent.instance.loadDocumentsByDocumentSource(this.documentSources);
  }

  updateViewType(isGridView: boolean) {
    this.isGridView = isGridView;
  }

  onPageStartLoading() {
    this.isPageLoading = true;
  }

  onPageEndLoading() {
    this.isPageLoading = false;
  }

  insertQuestDocumentComponent = async () => {
    await this.moduleLoadService.loadModule(QuestDocumentsComponent).then(() => {
      this.container.clear();
      const questDocumentFactory = this.moduleLoadService.cfr.resolveComponentFactory(QuestDocumentsComponent);
      this.questDocumentComponent = questDocumentFactory.create(this.container.parentInjector);
      this.questDocumentComponent.instance.documentLinkedToEnums = this.documentLinkedToEnum;

      this.questDocumentComponent.instance.onPageStartLoad.subscribe(() => {
        this.onPageStartLoading();
      });

      this.questDocumentComponent.instance.onPageEndLoad.subscribe(() => {
        this.onPageEndLoading();
      });

      this.questDocumentComponent.instance.isCurrentViewGrid.subscribe((res) => {
        this.updateViewType(res);
      });

      this.container.insert(this.questDocumentComponent.hostView);
    });
  };
}
