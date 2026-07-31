import { Component, OnInit, ViewChild } from '@angular/core';
import { TemplateGroup } from '../../models/template-group';
import { ConfirmationDialogService, INTRO_CONFIG_DELIVERABLE, WindowConfigService, WindowService } from 'window-lib';
import { SelectItem } from 'primeng/api';
import { TemplateGroupDetailsComponent } from '../../template-group-details/template-group-details.component';
import { TemplateService } from '../../services/template.service';
import { PageRequest } from '../../../utils/models/page-request';
import { FilterService, SMALL } from 'utils-lib';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-template-groups',
  templateUrl: './template-groups.component.html',
  styleUrls: ['./template-groups.component.css'],
})
export class TemplateGroupsComponent implements OnInit {
  groups: TemplateGroup[] = [];
  totalRecords: number = 0;
  nbOfRows: number = 20;
  filterWord: string;
  cols: any[] = [
    { field: 'name', header: 'Name', width: '20%' },
    { field: 'templates', header: 'Templates', width: '80%' },
  ];
  filterFields: string[] = ['name'];
  categoriesList: SelectItem[] = [];
  selectedCategory: any = { value: '' };
  @ViewChild('table', { static: false }) table;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private templateService: TemplateService,
    private filterService: FilterService,
    private metricInstanceService: MetricInstanceService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.metricInstanceService.getMetricsCategories().subscribe((res) => {
      this.categoriesList = [];
      res.map((category) => this.categoriesList.push({ label: category.value, value: category }));
      this.selectedCategory = this.categoriesList[0].value;
      this.reloadGroupTable();
    });
  }

  private reloadGroupTable() {
    this.groups = [];
    this.templateService
      .getGroupsPage(new PageRequest(1, this.nbOfRows), this.selectedCategory.value)
      .subscribe((res) => {
        res.results.map((group) => {
          this.groups.push(group);
        });
        this.totalRecords = res['count'];
      });
  }

  openTemplateGroupsDetails(group?: TemplateGroup) {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo =
      group != undefined ? INTRO_CONFIG_DELIVERABLE.editTemplateGroup : INTRO_CONFIG_DELIVERABLE.addTemplateGroup;
    this.windowService
      .openWindow(
        TemplateGroupDetailsComponent,
        {
          category: this.selectedCategory,
          group:
            group != undefined ? group : { id: null, name: '', category: this.selectedCategory.value, templates: [] },
        },
        this.windowConfigService.createConfig(windowConf, 'Template Group'),
      )
      .then((addActionWindow) => {
        addActionWindow.onDataChange.subscribe((res) => {
          this.reloadGroupTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Template Group is saved',
            'Success',
          );
        });
      });
  }

  onPageChange(event: any) {
    this.templateService
      .getGroupsPage(new PageRequest(event.first / this.nbOfRows + 1, this.nbOfRows), this.selectedCategory.value)
      .subscribe((res) => {
        this.setPage(res['results'], event.first / this.nbOfRows + 1);
      });
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.groups[index] == undefined) {
      data.map((task) => {
        this.groups[index] = task;
        index++;
      });
    }
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateGroup: TemplateGroup[] = this.table.first != 0 ? this.groups.slice(0, this.table.first) : [];
      let page: TemplateGroup[] = this.groups.slice(this.table.first, this.table.first + this.nbOfRows);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateGroup.push(entry);
      });
      this.table.value = duplicateGroup;
      this.table.totalRecords = duplicateGroup.length;
    } else {
      this.table.value = this.groups;
      this.table.totalRecords = this.groups.length;
    }
  }

  deleteTemplateGroup(group: TemplateGroup) {
    this.confirmationDialogService
      .displayConfirmModal(`Are you sure you want to delete ${group.name} ?`)
      .subscribe(() => {
        this.templateService.deleteGroup(group.id).subscribe(() => {
          this.reloadGroupTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Template Group is deleted',
            'Success',
          );
        });
      });
  }

  setStyle(event) {
    this.categoriesList.map((item) => {
      if (this.categoriesList.indexOf(item) == event.index) {
        item.styleClass = 'categories';
      } else {
        item.styleClass = '';
      }
    });
  }

  categoryClickHandler($event: any) {
    this.selectedCategory = this.categoriesList[$event.index].value;
    this.setStyle($event);
    this.reloadGroupTable();
  }
}
