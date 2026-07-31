import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2 } from '@angular/core';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { BidirectionalRelation } from '../../models/BidirectionalRelation';
import { BidirectionalRelationParameterDto } from '../../../parameters/models/BidirectionalRelationParameterDto';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { ParametersService } from '../../../parameters/services/parameters.service';
import { isNil } from 'lodash';
import { BidirectionalRelationService } from '../../services/bidirectional-relation.service';
import { SearchService } from '../../../utils/services/search.service';
import { DynamicLinkDto } from '../../models/DynamicLinkDto';
import { RelationConverter } from '../../converters/RelationConverter';
import { data } from 'jquery';

@Component({
  selector: 'app-add-bidirectional-relations',
  templateUrl: './add-bidirectional-relations.component.html',
  styleUrls: ['./add-bidirectional-relations.component.css'],
})
export class AddBidirectionalRelationsComponent extends AuditComponent implements OnInit {
  @Output() relationToSave = new EventEmitter<BidirectionalRelation>();
  relation: BidirectionalRelation = new BidirectionalRelation();
  relationTypes: BidirectionalRelationParameterDto[] = [];
  submitted: boolean = false;
  relationOwnerId: number;
  searchableEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.FUND,
  ];

  constructor(
    sharedService: SharedAuditService,
    private relationService: BidirectionalRelationService,
    private parametersService: ParametersService,
    private searchService: SearchService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.initializeRelation();
    this.getBidirectionalRelationParameters();
  }

  initializeRelation() {
    if (this.data.readOnly) {
      this.relationService
        .getRelationByRevisionId(this.data.relationId, this.data.revisionId)
        .subscribe((relation) => (this.relation = relation));
    } else if (this.data.relationId == null) {
      this.createRelation(this.data.relationOwnerId);
    } else {
      this.relationService.getRelationById(this.data.relationId).subscribe((relation) => (this.relation = relation));
    }
  }

  createRelation(relationOwnerId: number) {
    this.searchService.getAfricinvestEntitySummaryById(relationOwnerId).subscribe((res) => {
      this.relation.relationOwner = res;
    });
  }

  getBidirectionalRelationParameters() {
    this.parametersService.getBidirectionalRelationParameters().subscribe((res) => (this.relationTypes = res));
  }

  saveRelation() {
    if (
      isNil(this.relation.relationType) ||
      isNil(this.relation.relationOwner) ||
      isNil(this.relation.relatedEntity)
    ) {
      this.submitted = true;
      return;
    }

    this.relation.ownerIsOriginalLink = !this.relation.relatedEntityIsOriginalLink;

    this.relationService.addRelation(this.relation).subscribe((res) => {
      const saved: DynamicLinkDto = RelationConverter.bidirectionalRelationToDynamicLink(res);
      this.dataChangeEvent.emit(saved);
      this.closeEvent.emit();
    });
  }

  pickOriginalLink(isOriginalLink: boolean) {
    if (this.data.readOnly) {
      return;
    }
    this.relation.relatedEntityIsOriginalLink = isOriginalLink;
  }
}
