import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { ConfirmationDialogService } from 'window-lib';
import { MatrixTransition } from 'src/app/workflow/models/matrix-transition';
import { isNil } from 'lodash';
import { ProcessStep } from '../../models/process-step';

@Component({
  selector: 'app-process-step-transitions',
  templateUrl: './process-step-transitions.component.html',
  styleUrls: ['./process-step-transitions.component.css'],
})
export class ProcessStepTransitionsComponent implements OnInit {
  adjacencyMatrix: MatrixTransition[][];
  data: any;
  steps: ProcessStep[] = [];
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  constructor(private confirmationDialogService: ConfirmationDialogService) {}

  ngOnInit(): void {
    this.initialize();
  }
  initialize() {
    this.steps = this.data.steps;
    this.adjacencyMatrix = [];
    for (let i: number = 0; i < this.steps.length; i++) {
      this.adjacencyMatrix[i] = [];
      for (var j: number = 0; j < this.steps.length; j++) {
        this.adjacencyMatrix[i][j] = new MatrixTransition();
      }
    }
    this.steps.forEach((step) => {
      step.nextStepsRanks.forEach((nextStep) => {
        this.adjacencyMatrix[step.rank - 1][nextStep - 1]['active'] = true;
      });
    });
  }
  handleCheckboxChange(r, c, $event) {
    const isUnchecked = !$event.checked;
    if (isUnchecked) {
      this.steps[r].nextStepsRanks.splice(this.steps[r].nextStepsRanks.indexOf(this.steps[c].rank), 1);
      this.adjacencyMatrix[r][c]['active'] = false;
    } else {
      let isCyclic: boolean = this.isCyclic(this.steps.length);
      if (isCyclic == false) {
        this.adjacencyMatrix[r][c]['active'] = true;
        this.steps[r].nextStepsRanks.push(this.steps[c].rank);
      } else {
        setTimeout(() => {
          this.adjacencyMatrix[r][c]['active'] = false;
        }, 0);
        this.confirmationDialogService.displayAlertModal("Sorry, can't add this transition : Graph contains cycle !");
      }
    }
    console.log(JSON.stringify({ VALUE: this.adjacencyMatrix[r][c]['active'] }));
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    console.log(this.steps);

    this.dataChangeEvent.emit({ Steps: this.steps });
    this.closeEvent.emit();
  }
  isCyclicUtil(nodeIndex: number, visited: boolean[], recStack: boolean[]) {
    if (!isNil(recStack[nodeIndex]) && recStack[nodeIndex] == true) return true;

    if (!isNil(visited[nodeIndex]) && visited[nodeIndex] == true) return false;

    visited[nodeIndex] = true;

    recStack[nodeIndex] = true;
    console.log(JSON.stringify({ firstRow: this.adjacencyMatrix[nodeIndex] }));

    let children: any[] = this.adjacencyMatrix[nodeIndex];
    for (let i: number = 0; i < this.adjacencyMatrix[nodeIndex].length; i++) {
      if (this.adjacencyMatrix[nodeIndex][i].active == true && this.isCyclicUtil(i, visited, recStack)) return true;
    }

    recStack[nodeIndex] = false;

    return false;
  }
  isCyclic(dimension: number) {
    let visited: boolean[] = [];
    let recStack: boolean[] = [];

    for (let i: number = 0; i < dimension; i++) if (this.isCyclicUtil(i, visited, recStack)) return true;

    return false;
  }
}
