import { Component, Input, OnInit } from '@angular/core';
import { ProcessStep } from '../../models/process-step';
import { Window, ConfirmationDialogService } from 'window-lib';
import { ProcessArtifact } from '../../models/process-artifact';
import { isUndefined } from 'lodash';
import { TreeNode } from 'primeng/api';

@Component({
  selector: 'app-obsolete-step-definition',
  templateUrl: './obsolete-step-definition.component.html',
  styleUrls: ['./obsolete-step-definition.component.css'],
})
export class ObsoleteStepDefinitionComponent extends Window implements OnInit {
  @Input() parameters: ProcessStep[] = [];
  @Input() step: ProcessStep;
  tree: TreeNode = { data: [] };
  selectedNodes: TreeNode[] = [];
  constructor(private confirmationDialogService: ConfirmationDialogService) {
    super();
  }
  ngOnInit() {
    this.step = this.data.step;
    this.parameters = this.data.parameters;
    this.tree.data = [];
    this.parameters.map((itrStep) => {
      this.tree.data.push({ label: itrStep.label, data: itrStep, children: this.convertArtifacts(itrStep.artifacts) });
    });
    this.tree.data.map((stepTree) => {
      if (this.data.obsoleteSteps.find((os) => os.label == stepTree.label)) this.selectedNodes.push(stepTree);
      stepTree.children.map((child) => {
        if (this.data.obsoleteArtifacts.find((oa) => oa.label == child.label && oa.step == stepTree.label)) {
          this.selectedNodes.push(child);
        }
      });
    });
  }
  private convertArtifacts(artifacts: ProcessArtifact[]): TreeNode[] {
    const result: TreeNode[] = [];
    artifacts.map((artifact) => {
      const artifactTreeNode: TreeNode = { label: artifact.label, data: artifact };
      result.push(artifactTreeNode);
    });
    return result;
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.dataChangeEvent.emit(this.selectedNodes);
    this.closeEvent.emit();
  }
  ifStepThenCheckItHasAtLeastOneArtifact($event: any) {
    const isStep: boolean = $event.node.children != undefined;
    const hasArtifact = isStep && $event.node.children.length > 0;
    if (isStep && hasArtifact) {
      const noArtifactSelected = isUndefined(
        this.selectedNodes.find((node) => $event.node.children.find((artifact) => artifact.data.id == node.data.id)),
      );
      if (noArtifactSelected) {
        this.confirmationDialogService.displayAlertModal(
          'This step has documents. Please select at least one artifact.',
        );
        this.selectedNodes.splice(
          this.selectedNodes.indexOf(this.selectedNodes.find((node) => node.data.id == $event.node.data.id)),
          1,
        );
      }
    }
  }
  ifLastArtifactUncheckStep($event: any) {
    const isArtifact: boolean = $event.node.children == undefined;
    if (isArtifact) {
      const step = $event.node.parent;
      const selectedSteps = this.selectedNodes.filter((node) => node.children != undefined);
      const hasCheckedStep: boolean = !isUndefined(selectedSteps.find((node) => node.data.id == step.data.id));
      const selectedArtifacts = this.selectedNodes.filter((node) => node.children == undefined);
      const total = selectedArtifacts.reduce((numberOfCheckedArtifacts, selectedArtifact) => {
        if (step.children.some((child) => selectedArtifact.data.id == child.data.id))
          return numberOfCheckedArtifacts + 1;
        return numberOfCheckedArtifacts;
      }, 0);
      if (hasCheckedStep && total == 0)
        this.uncheckStep(this.selectedNodes.find((node) => node.data.id == step.data.id));
    }
  }
  private uncheckStep(stepRef) {
    this.selectedNodes.splice(this.selectedNodes.indexOf(stepRef), 1);
  }
}
