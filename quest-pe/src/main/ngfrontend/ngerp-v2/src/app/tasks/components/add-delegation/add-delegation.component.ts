import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { TasksService } from '../../services/tasks.service';
import { DelegationTask } from '../../models/delegation-task';
import { isNil } from 'lodash';
import { AffinityUser } from 'src/app/affinity-plugin/model/affinity-user';
import { noop } from 'rxjs';
import { OwnerDelegation } from '../../models/delegation-owner';
import { UsersService } from '../../../user-management/services/users.services';
import { log } from 'mathjs';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-add-delegation',
  templateUrl: './add-delegation.component.html',
  styleUrls: ['./add-delegation.component.css'],
})
export class AddDelegationComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  delegationTask: DelegationTask = new DelegationTask();
  ownerDelegation: OwnerDelegation = new OwnerDelegation();
  delegate: any;
  delegationEntityType: string;
  delegationEntities: any[] = [];
  submitted: boolean = false;
  sameOwner: boolean = false;
  isTaskDelegation: boolean = false;
  isOwnershipDeletable: boolean = false;

  constructor(
    public searchService: SearchService,
    public taskService: TasksService,
    public userService: UsersService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit() {
    this.delegationEntities = this.data.entities;
    this.delegationEntityType = this.data.type;
    this.isTaskDelegation = this.delegationEntityType && this.delegationEntityType === 'TASK';
    if (this.isTaskDelegation) {
      this.setDelegationTask();
    } else if (this.delegationEntityType) {
      this.setOwnerDelegation();
      this.checkOwnershipDeletable();
    }
  }

  setOwnerDelegation() {
    this.ownerDelegation.originalOwnerId = this.data.ownerId;
    this.ownerDelegation.entityType = this.delegationEntityType;
    this.ownerDelegation.entitiesIds = this.delegationEntities.map((entity) => entity.id);
  }

  checkOwnershipDeletable() {
    this.userService.checkOwnershipDeletable(this.ownerDelegation).subscribe(
      (res) => {
        this.isOwnershipDeletable = res;
      },
      (err) => {
        this.sendErrorMessage('Ownership Check Error');
      },
    );
  }

  setDelegationTask() {
    let delegationEntity = this.delegationEntities[0];
    this.delegationTask.taskId = delegationEntity.id;
    this.delegationTask.specificType = delegationEntity['type'];
    !isNil(delegationEntity['user']) ? (this.delegationTask.sender = delegationEntity['user']) : noop();
  }

  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  save() {
    this.submitted = true;
    if (isNil(this.delegate)) {
      return;
    } else if (this.delegate.id == this.ownerDelegation.originalOwnerId) {
      this.sameOwner = true;
      return;
    }
    if (this.isTaskDelegation) {
      this.delegationTask.delegate = this.delegate;
      this.taskService.delegateTask(this.delegationTask).subscribe(
        (res) => {
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
        },
        (err) => {
          this.sendErrorMessage('Delegation Error');
        },
      );
    } else if (this.delegationEntityType) {
      this.ownerDelegation.delegate = this.delegate;
      this.userService.delegateAIUserOwnership(this.ownerDelegation).subscribe(
        (res) => {
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
        },
        (err) => {
          this.sendErrorMessage('Ownership Delegation Error');
        },
      );
    }
  }

  deleteOwnerShip() {
    this.userService.deleteOwnership(this.ownerDelegation).subscribe(
      (res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (err) => {
        this.sendErrorMessage('Ownership Deletion Error');
      },
    );
  }

  sendErrorMessage(msg: string): void {
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, msg, 'Error');
  }

  cancel() {
    this.closeEvent.emit();
  }
}
