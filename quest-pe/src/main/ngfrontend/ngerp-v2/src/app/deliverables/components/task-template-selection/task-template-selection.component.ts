import { Component, Input, OnInit } from '@angular/core';
import { DeliverableTasksParameters } from '../../models/deliverable-tasks-params';
import { DeliverableTaskService } from '../../services/deliverable-task.service';

@Component({
  selector: 'app-task-template-selection',
  templateUrl: './task-template-selection.component.html',
  styleUrls: ['./task-template-selection.component.css'],
})
export class TaskTemplateSelectionComponent implements OnInit {
  @Input() task: any;
  submitted: boolean = false;
  parameters: DeliverableTasksParameters = new DeliverableTasksParameters();

  constructor(private deliverableTaskService: DeliverableTaskService) {}

  ngOnInit() {
    this.loadParameters();
  }

  loadParameters() {
    this.deliverableTaskService.getTasksParameters().subscribe((res) => {
      this.parameters = res;
    });
  }
}
