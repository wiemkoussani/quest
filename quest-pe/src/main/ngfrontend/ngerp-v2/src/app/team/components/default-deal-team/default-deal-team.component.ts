import { Component, OnInit } from '@angular/core';
import { TeamService } from '../../services/team.service';
import { Office } from 'models-lib';
import { Window, WindowConfigService, WindowService } from 'window-lib';
import { TeamComponent } from '../team/team.component';
import { TEAM_CONFIG } from '../../team.config';
import { WorkflowService } from '../../../workflow/services/workflow.service';

@Component({
  selector: 'app-default-deal-team',
  templateUrl: './default-deal-team.component.html',
  styleUrls: ['./default-deal-team.component.css'],
})
export class DefaultDealTeamComponent extends Window implements OnInit {
  offices: Office = new Office();
  cols: any[];
  constructor(
    private teamService: TeamService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private workflowService: WorkflowService,
  ) {
    super();
  }
  ngOnInit() {
    this.teamService.getOffices().subscribe((res) => {
      this.offices = res;
    });
    this.cols = [{ field: 'officeName', header: 'Office in charge' }];
  }

  edit(office: Office) {
    this.workflowService.getTeamDefinitionByCustomWorkflowId(this.data.customWorkflowId).subscribe((res) => {
      this.windowService
        .openWindowDeprecated(
          TeamComponent,
          {
            operation: 'defaultDealTeam',
            office,
            teamDefinition: res,
            isDefaultTeamMode: true,
          },
          this.windowConfigService.createConfig(TEAM_CONFIG, office.officeName),
        )
        .then((res) => {
          res.onDataChange.subscribe(() => {
            this.ngOnInit();
          });
        });
    });
  }
}
