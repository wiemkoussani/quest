import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2 } from '@angular/core';
import { TeamGroup, TeamMember } from 'models-lib';
import { TreeNode } from 'primeng/api';
import { TransitionItem } from '../../../models/transition-item';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-validators',
  templateUrl: './edit-validators.component.html',
  styleUrls: ['./edit-validators.component.css'],
})
export class EditValidatorsComponent extends AuditComponent implements OnInit {
  data: any = { transitionItem: new TransitionItem(), lastTeamGroupList: [] };
  lastTeamGroupListTreeNodeFormat: TreeNode[] = [];
  selectedValidatorsTreeNodeFormat = [];
  chips: string[] = [];
  teamMemberIdToTeamMember = new Map();
  teamMemberIdToTeamMemberTreeNodeFormat = new Map();
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  showValidationContext: boolean = true;
  componentTitle: string;
  selectionKeys: { [key: string]: any } = {};

  constructor(
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    console.log('EditValidatorsComponent');
    this.showValidationContext = this.data.showValidationContext;
    this.lastTeamGroupListTreeNodeFormat = this.convertTeamGroupsToNodeTree(this.data.lastTeamGroupList);
    this.selectedValidatorsTreeNodeFormat = this.fetchNodeTree(this.data.transitionItem.validators);
    this.onSelectionChangePTree();
    let translateData;
    this.translateService.get('WORKFLOW').subscribe((res) => {
      translateData = res;
    });

    this.componentTitle = this.data.memberType;
  }
  private convertTeamGroupsToNodeTree(teams: TeamGroup[]): TreeNode[] {
    console.log('in convertTeamGroupsToNodeTree');
    const teamsTreeNodeFormat = [];
    teams.forEach((team) => {
      const children = [];
      team.teamMemberList.forEach((teamMember) => {
        const leaf = {
          key: `member_${teamMember.id}`,
          data: teamMember.id,
          label: teamMember.label,
          icon: teamMember.type == 'Simple' ? 'fas fa-user' : 'fas fa-users',
          parent: null,
          leaf: true,
        };
        this.teamMemberIdToTeamMember.set(teamMember.id, teamMember);
        this.teamMemberIdToTeamMemberTreeNodeFormat.set(teamMember.id, leaf);
        children.push(leaf);
      });
      teamsTreeNodeFormat.push({
        key: `team_${team.id}`,
        data: team.id,
        label: team.label,
        children,
        selectable: true,
      });
    });
    console.log('out convertTeamGroupsToNodeTree');
    return teamsTreeNodeFormat;
  }
  fetchNodeTree(validators: TeamMember[]) {
    console.log('in fetchNodeTree');
    console.log(this.teamMemberIdToTeamMemberTreeNodeFormat);
    const selectedValidatorsTreeNodeFormat = [];
    validators.map((validator) => {
      if (this.teamMemberIdToTeamMemberTreeNodeFormat.has(validator.id)) {
        selectedValidatorsTreeNodeFormat.push(this.teamMemberIdToTeamMemberTreeNodeFormat.get(validator.id));
      }
    });
    console.log('out fetchNodeTree');

    return selectedValidatorsTreeNodeFormat;
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.closeEvent.emit();
    const validatorsIdList = this.selectedValidatorsTreeNodeFormat
      .filter((node) => node.children == undefined)
      .map((leaf) => leaf.data);
    const selectedTeamMembers: TeamMember[] = [];
    validatorsIdList.map((id) => {
      selectedTeamMembers.push(this.teamMemberIdToTeamMember.get(id));
    });
    this.dataChangeEvent.emit(selectedTeamMembers);
  }
  onSelectionChangePTree() {
    console.log('in onSelectionChangePTree');
    console.log(this.selectedValidatorsTreeNodeFormat);
    this.chips = this.selectedValidatorsTreeNodeFormat.filter((value) => value.children == undefined);
    console.log(this.chips);
    console.log('out onSelectionChangePTree');
    this.updateSelectionKeys();
  }
  private updateSelectionKeys() {
    this.selectionKeys = {};
    this.selectedValidatorsTreeNodeFormat.forEach((node) => {
      if (node.key) {
        this.selectionKeys[node.key] = { checked: true, partialChecked: false };
      }
    });
  }
}
