import { Component, Inject, OnInit } from '@angular/core';
import { saveAs } from 'file-saver';
import { DisbursementSheetAttachement } from 'models-lib';
import { PipelineServiceInterface } from '../../../interfaces/pipeline-service.interface';
import { ParametersServiceInterface } from '../../../interfaces/parameters-service.interface';

@Component({
  selector: 'disbursement-sheet',
  templateUrl: './disbursement-sheet.component.html',
  styleUrls: ['./disbursement-sheet.component.css'],
})
export class DisbursementSheetComponent implements OnInit {
  currencies: any[] = [];
  attachement: DisbursementSheetAttachement;
  submitted: boolean = false;

  data: any;

  constructor(
    @Inject('PipelineService') public pipelineService: PipelineServiceInterface,
    @Inject('ParametersService') private parametersService: ParametersServiceInterface,
  ) {
    this.attachement = new DisbursementSheetAttachement();
  }

  ngOnInit(): void {
    this.getCurrencies();
  }

  getCurrencies() {
    this.parametersService.getCoInvestmentParameters().subscribe((res) => {
      this.currencies = res.currencies;
    });
  }

  printDisbursementSheet() {
    this.pipelineService.printDisbursementSheet(this.attachement, this.data.id).subscribe((doc) => {
      this.pipelineService.downloadDocument(doc['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, doc.name);
        this.pipelineService.sendCloseWindowNotification('about deal');
      });
    });
  }
}
