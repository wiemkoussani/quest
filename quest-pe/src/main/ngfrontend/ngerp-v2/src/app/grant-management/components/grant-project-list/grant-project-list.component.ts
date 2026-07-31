import { Component, Input, OnInit } from '@angular/core';
import { TableUtil } from '../../../utils/models/table-util';
import { ProjectTableConfig } from '../../project-table-config';
import { Project } from '../../models/Project';
import { WindowService, WindowConfigService } from 'window-lib';
import { MEDIUM, TableDirective } from 'utils-lib';
import { GrantProjectWindowComponent } from '../grant-project-window/grant-project-window.component';
import { ProjectService } from '../../services/project.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-grant-project-list',
  templateUrl: './grant-project-list.component.html',
  styleUrls: ['./grant-project-list.component.css'],
})
export class GrantProjectListComponent implements OnInit {
  @Input() data: any;
  tableDirective: TableDirective;
  projects: Project[] = [];
  tableUtil: TableUtil;
  translationData: any;
  showSearchBar = false;
  translatedData: any;

  constructor(
    private projectService: ProjectService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translate: TranslateService,
  ) {
    this.getTranslatedLabels();
  }
  getTranslatedLabels() {
    this.translate.get('GRANT').subscribe((res) => {
      this.translatedData = res;
    });
  }
  ngOnInit(): void {
    this.initializeTableUtil();
  }

  initializeTableUtil() {
    if (this.data && this.data.id) {
      this.projectService.promoterId = this.data.id;
      this.tableUtil = new TableUtil(
        this.projectService.loadProjectsPageByPromoter,
        this.projectService.getProjectsTableColumns,
        null,
        ProjectTableConfig.getProjectFieldMapping(),
      );
    } else {
      this.tableUtil = new TableUtil(
        this.projectService.loadProjectsPage,
        this.projectService.getProjectsTableColumns,
        null,
        ProjectTableConfig.getProjectFieldMapping(),
      );
      this.showSearchBar = true;
    }
  }

  editDblClickEventHandler(project: Project) {
    this.windowService
      .openWindow(
        GrantProjectWindowComponent,
        project,
        this.windowConfigService.createConfig(MEDIUM, this.translatedData.PROJECT_DETAILS),
      )
      .then(() => {});
  }
}
