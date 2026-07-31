import { Component, OnInit } from '@angular/core';
import { TableUtil } from '../../../../utils/models/table-util';
import { TableDirective, SMALL } from 'utils-lib';
import {
  WindowService,
  ConfirmationDialogService,
  WindowConfigService,
  INTRO_CONFIG_PORTFOLIO,
  INTRO_CONFIG_DELIVERABLE,
} from 'window-lib';
import { isNil } from 'lodash';
import { CrossFormulaComponent } from '../template-builder/add-cross-formula/cross-formula.component';
import { CrossFormula } from '../../../models/cross-formula';
import { TemplateService } from '../../../services/template.service';
import { CrossFormulaTable } from '../../../config/cross-formula.table';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SHAREHOLDING_STATS_CONFIG } from '../../../../shareholding/shareholder.config';

@Component({
  selector: 'app-cross-formula-list',
  templateUrl: './cross-formula-list.component.html',
  styleUrls: ['./cross-formula-list.component.css'],
})
export class CrossFormulaListComponent implements OnInit {
  tableUtil = new TableUtil(
    this.templateService.loadCrossFormulaPage,
    CrossFormulaTable.getTableColumns,
    null,
    CrossFormulaTable.getFieldMapping(),
  );
  tableDirective: TableDirective;
  crossFormulaList: CrossFormula[] = [];
  constructor(
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
  ) {}
  ngOnInit() {}

  remove(crossFormula: CrossFormula) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to delete ${crossFormula.identifier}?`)
      .subscribe(() => {
        this.templateService.removeCrossFormula(crossFormula.id).subscribe((res) => {
          if (res) {
            this.tableDirective.reloadPage();
          } else {
            this.confirmationDialogService.displayAlertModal(`This cross formula is used in templates definition`);
          }
        });
      });
  }

  openAddCrossFormula() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addCrossFormula;
    this.windowService
      .openWindowDeprecated(
        CrossFormulaComponent,
        { crossFormula: null },
        this.windowConfigService.createConfig(windowConf, 'Add New Cross Formula'),
      )
      .then((window) =>
        window.onDataChange.subscribe((crossFormula: CrossFormula) => {
          this.templateService.saveCrossFormula(crossFormula).subscribe((res) => {
            this.tableDirective.reloadPage();
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'CrossFormula had been saved successfully',
              'Success',
            );
          });
        }),
      );
  }

  openEditCrossFormulaWindow(selectedCrossFormula: CrossFormula) {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.editCrossFormula;
    this.templateService.getCrossFormulaById(selectedCrossFormula.id).subscribe((crossFormula) => {
      if (!isNil(crossFormula)) {
        this.windowService
          .openWindowDeprecated(
            CrossFormulaComponent,
            { crossFormula },
            this.windowConfigService.createConfig(windowConf, `Edit ${crossFormula.identifier}`),
          )
          .then((window) =>
            window.onDataChange.subscribe((crossFormula: CrossFormula) => {
              this.templateService.saveCrossFormula(crossFormula).subscribe((res) => {
                this.tableDirective.reloadPage();
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'CrossFormula had been saved successfully',
                  'Success',
                );
              });
            }),
          );
      }
    });
  }
}
