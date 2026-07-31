import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Window } from 'window-lib';
import { DynamicLinkDto } from '../../models/DynamicLinkDto';
import { AfricinvestEntity } from 'models-lib';
import { DynamicLinkService } from '../../services/dynamic-link.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-dynamic-link-description',
  templateUrl: './dynamic-link-description.component.html',
  styleUrls: ['./dynamic-link-description.component.css'],
})
export class DynamicLinkDescriptionComponent extends AuditComponent implements OnInit {
  entity: AfricinvestEntity = new AfricinvestEntity();
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private dynamicLinkService: DynamicLinkService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    if (this.data.description == null) {
      this.data.description = '';
    }
    if (this.data.readOnly) {
      this.entity.name = this.data.dynamicLink?.entityName ?? this.data.userDynamicLink?.entityName;
      this.entity.type = this.data.dynamicLink?.entityType ?? this.data.userDynamicLink?.entityType;
      this.data.description = this.data.dynamicLink?.description ?? this.data.userDynamicLink?.description;
    } else {
      this.entity.name = this.data.entityName;
      this.entity.type = this.data.entityType;
    }
  }

  saveRelation() {
    this.closeEvent.emit();
    if (this.data.isUserDynamicLink) {
      this.dynamicLinkService.updateUserDynamicLink(this.data).subscribe((res) => this.dataChangeEvent.emit());
    } else {
      this.dynamicLinkService.updateDynamicLink(this.data).subscribe((res) => this.dataChangeEvent.emit());
    }
  }
}
