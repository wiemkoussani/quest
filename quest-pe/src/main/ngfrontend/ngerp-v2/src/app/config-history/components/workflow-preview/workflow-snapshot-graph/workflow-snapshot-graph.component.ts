import { Component, Input, OnInit } from '@angular/core';
import { TransitionSnapshot } from '../../../../workflow/models/transitionSnapshot';
import { NgxGraphConfig } from '../../../models/ngx-graph-config';
import { Edge } from '@swimlane/ngx-graph';
import { TransitionItem } from '../../../../workflow/models/transition-item';
import { Subject } from 'rxjs';
import * as shape from 'd3-shape';

@Component({
  selector: 'app-workflow-snapshot-graph',
  templateUrl: './workflow-snapshot-graph.component.html',
  styleUrls: ['./workflow-snapshot-graph.component.css'],
})
export class WorkflowSnapshotGraphComponent implements OnInit {
  data: TransitionSnapshot;
  @Input() transitionSnapshot: TransitionSnapshot;
  ngxGraphConfig: NgxGraphConfig;
  selectedTransition: TransitionItem = null;
  zoomToFit$: Subject<boolean> = new Subject();
  center$: Subject<boolean> = new Subject();
  selectedCurve = 0;
  curveOptions: any[] = [
    shape.curveBundle.beta(0.4),
    shape.curveBundle.beta(0.15),
    shape.curveBundle.beta(1),
    shape.curveStep,
    shape.curveLinear,
  ];
  displaySearch: boolean = false;
  mandatoryFieldsFilter: string = 'both';
  validatorsFilter: string = 'both';
  checklistFilter: string = 'both';

  constructor() {}

  ngOnInit() {
    if (this.data != null) {
      this.transitionSnapshot = this.data;
    }
    this.resetGraph();
  }
  logTransition(link: Edge) {
    this.selectedTransition = link.data;
    console.log(this.ngxGraphConfig.links.filter((f) => f.data.id == this.selectedTransition.id));
  }
  resetGraph() {
    this.selectedTransition = null;
    this.mandatoryFieldsFilter = 'both';
    this.validatorsFilter = 'both';
    this.checklistFilter = 'both';
    this.ngxGraphConfig = new NgxGraphConfig();
    this.transitionSnapshot.statusGroup.status.map((status) =>
      this.ngxGraphConfig.nodes.push({ id: status.label, label: status.label }),
    );
    this.transitionSnapshot.transitionItemList.map((transition) => {
      const id = transition.source.label + transition.destination.label;
      this.ngxGraphConfig.links.push({
        id,
        source: transition.source.label,
        target: transition.destination.label,
        label: '',
        data: transition,
      });
    });
    this.fitGraph();
  }
  fitGraph() {
    this.zoomToFit$.next(true);
    this.center$.next(true);
  }
  changeLinksCurve() {
    this.selectedCurve = (this.selectedCurve + 1) % this.curveOptions.length;
    console.log(this.ngxGraphConfig);
  }

  toggleSearch() {
    this.displaySearch = !this.displaySearch;
    console.log(this.displaySearch);
  }
  filterTransitions() {
    this.selectedTransition = null;
    this.ngxGraphConfig = new NgxGraphConfig();
    this.transitionSnapshot.statusGroup.status.map((status) =>
      this.ngxGraphConfig.nodes.push({ id: status.label, label: status.label }),
    );
    this.transitionSnapshot.transitionItemList
      .filter((transition) => {
        if (this.mandatoryFieldsFilter == 'positiveOnly') return transition.mandatoryFields.length > 0;
        else if (this.mandatoryFieldsFilter == 'negativeOnly') return transition.mandatoryFields.length == 0;
        else if (this.mandatoryFieldsFilter == 'both') return true;
      })
      .filter((transition) => {
        if (this.validatorsFilter == 'positiveOnly') return transition.validators.length > 0;
        else if (this.validatorsFilter == 'negativeOnly') return transition.validators.length == 0;
        else if (this.validatorsFilter == 'both') return true;
      })
      .filter((transition) => {
        if (this.checklistFilter == 'positiveOnly') return transition.checklistInstance != null;
        else if (this.checklistFilter == 'negativeOnly') return transition.checklistInstance == null;
        else if (this.checklistFilter == 'both') return true;
      })
      .map((transition) => {
        const id = transition.source.label + transition.destination.label;
        this.ngxGraphConfig.links.push({
          id,
          source: transition.source.label,
          target: transition.destination.label,
          label: '',
          data: transition,
        });
      });
    this.fitGraph();
  }
}
