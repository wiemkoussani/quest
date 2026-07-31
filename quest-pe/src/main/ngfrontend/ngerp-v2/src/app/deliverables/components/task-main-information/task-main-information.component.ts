import { Component, Input, OnInit } from '@angular/core';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { DeliverableTasksParameters } from '../../models/deliverable-tasks-params';

@Component({
  selector: 'app-task-main-information',
  templateUrl: './task-main-information.component.html',
  styleUrls: ['./task-main-information.component.css'],
})
export class TaskMainInformationComponent implements OnInit {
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
