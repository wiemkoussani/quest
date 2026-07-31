import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { Window } from 'window-lib';

@Component({
  selector: 'app-tree-percentage-distribution',
  templateUrl: './tree-percentage-distribution.component.html',
  styleUrls: ['./tree-percentage-distribution.component.css'],
})
export class TreePercentageDistributionComponent extends Window implements OnInit {
  isEqualDistribution: boolean = false;
  clonedElements: any[] = [];
  type: string;
  validTotalPercentage: boolean = true;
  updateConfig: any = {};

  constructor() {
    super();
  }

  ngOnInit() {
    console.log(this.data.type);

    this.clonedElements = [...this.data.elements];
    this.type = this.data.type;
  }

  updatePercentage(node: any) {
    this.isEqualDistribution = false;
    this.updateConfig.node = node;
    this.updateConfig.operation = 'update';

    this.clonedElements
      .filter((element) => element.id == node.id)
      .map((element) => {
        if (node.data.length != 0 && Number(node.data) <= 100) {
          element.displayLabel = '';
          element.displayLabel = `${node.label} ${node.data}%`;
        } else {
          element.displayLabel = node.label;
          node.data = 0;
        }
      });
    this.data.event.emit(this.updateConfig);
    this.validateTotalPercentage();
  }

  equalizePercentage(isEqualDistribution) {
    if (isEqualDistribution) {
      this.clonedElements.map((element) => {
        element.data = (100 / this.clonedElements.length).toString();
        element.displayLabel = '';
        element.displayLabel = `${element.label} ${Math.round(Number(element.data))}%`;
      });
    } else {
      this.clonedElements.map((element) => {
        element.data = '0';
        element.displayLabel = element.label;
      });
    }
    this.clonedElements.map((node) => {
      this.updateConfig.node = node;
      this.updateConfig.operation = 'update';
      this.data.event.emit(this.updateConfig);
    });
    this.validTotalPercentage = true;
  }

  validateTotalPercentage() {
    let totalPercentage: number = 0;
    let atLeastOne: boolean = false;
    if (this.clonedElements.length !== 0) {
      this.clonedElements.map((sector) => {
        let perc: number = +sector.data;
        totalPercentage += perc;
        if (perc > 0) atLeastOne = true;
      });
      this.validTotalPercentage = totalPercentage == 100; //(totalPercentage == 100 || (totalPercentage == 0 && !atLeastOne));
    } else {
      this.validTotalPercentage = true;
    }
    return this.validTotalPercentage;
  }

  saveDistribution() {
    if (this.validTotalPercentage) {
      this.dataChangeEvent.emit(this.clonedElements);
      this.closeEvent.emit();
    }
  }

  closeWindow() {
    this.closeEvent.emit();
  }
}
