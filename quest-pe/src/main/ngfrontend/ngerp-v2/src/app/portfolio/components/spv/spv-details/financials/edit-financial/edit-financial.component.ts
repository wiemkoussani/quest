import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { SpvService } from '../../../../../services/spv.service';
import { Financial } from '../../../../../models/financial';
import { AuditComponent } from 'utils-lib';
import { WindowService } from 'window-lib';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-edit-financial',
  templateUrl: './edit-financial.component.html',
  styleUrls: ['./edit-financial.component.css'],
})
export class EditFinancialComponent extends AuditComponent implements OnInit {

    @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  financial: Financial = new Financial();
  date: Date = null;
  parameters: any = [];

  constructor(
    private spvService: SpvService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    console.log(this.data);
    if (!isNil(this.data) && !isNil(this.data.financialId)) {
      this.getSpvFinancial(this.data.financialId);
    }
    this.getCurrencies();
  }

  getSpvFinancial(id: number) {
    console.log(this.data);
    if (this.data.readOnly) {
      this.financial = this.data.entity;
      if (this.data.entity.date != null) {
        this.date = this.data.entity.date;
      } else {
        this.date = null;
      }
    } else {
      this.spvService.getSpvFinancial(id).subscribe((res) => {
        this.financial = res;

        if (res.date != null) {
          this.date = res.date;
        } else {
          this.date = null;
        }
      });
    }
  }

  getCurrencies() {
    this.spvService.getParameters().subscribe((res) => {
      res.currencies.map((param) =>
        this.parameters.push({
          id: param.id,
          name: param.name,
          reference: param.reference,
          active: param.active,
        }),
      );
    });
  }

  submitFinancial() {
    if (this.date != null) {
      this.financial.date = this.date;
    }

    if (this.financial.spv == null) {
      this.financial.spv = { id: this.data.id, name: this.data.shortName };
    }

    this.spvService.saveSpvFinancial(this.data.id, this.financial).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  cancelFinancial() {
    this.date = null;
    this.closeEvent.emit();
  }
}
