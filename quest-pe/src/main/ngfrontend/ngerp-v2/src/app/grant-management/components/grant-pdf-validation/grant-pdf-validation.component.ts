import { Component, ElementRef, Input, OnInit, ViewChild } from '@angular/core';
import { GrantOrderServiceService } from '../../services/grant-order-service.service';
import { UploadService } from 'src/app/utils/services/upload.service';
import { saveAs } from 'file-saver';
import { switchMap } from 'rxjs/operators';
import numberToLetters from 'number-2-letters';
import { isNil } from 'lodash';

@Component({
  selector: 'app-grant-pdf-validation',
  templateUrl: './grant-pdf-validation.component.html',
  styleUrls: ['./grant-pdf-validation.component.css'],
})
export class GrantPdfValidationComponent implements OnInit {
  @Input() dataFromPdfReview: any;
  @Input() datas: any;

  @ViewChild('pdfTable', { static: false }) pdfTable: ElementRef;

  subType: any;
  data: any;
  dataPdfReview: any;
  amountAsAlphabet: String;
  date: string;
  doa: String = '';
  requestStatus: String = '';
  isSecondUnlock = false;
  unlockRequestId: String = '';

  constructor(
    private grantOrderService: GrantOrderServiceService,
    private uploadService: UploadService,
    private elementRef: ElementRef,
  ) {}

  ngOnInit(): void {
    this.initDatas();
  }

  initDatas() {
    this.dataPdfReview = this.grantOrderService.getFormData();
    this.doa = this.dataPdfReview.doa;
    this.unlockRequestId = this.dataPdfReview.unlockRequestId;
    if (this.dataPdfReview.requestStatus == 'SECOND_UNLOCK_REQUEST') {
      this.isSecondUnlock = true;
    }

    const rawValue = !isNil(this.dataPdfReview.rising) ? this.dataPdfReview.rising : 0;

    const normalized = String(rawValue).replace(',', '.');
    const [intPart, decimalPart] = normalized.split('.');

    console.log('Partie entière :', intPart);
    console.log('Partie décimale :', decimalPart);

    const intNumber = parseInt(intPart, 10);

    let decimalNumber: number | null = null;
    if (decimalPart) {
      const fixedDecimals = Math.round(parseFloat(`0.${decimalPart}`) * 1000);
      decimalNumber = fixedDecimals;
    }

    console.log('Entier:', intNumber, 'Millimes:', decimalNumber);

    if (decimalNumber != null && !isNaN(decimalNumber) && decimalNumber > 0) {
      this.amountAsAlphabet = `${numberToLetters(intNumber, { lang: 'fr' })} DINARS ET ${numberToLetters(
        decimalNumber,
        { lang: 'fr' },
      )} MILLIMES`;
    } else {
      this.amountAsAlphabet = `${numberToLetters(intNumber, { lang: 'fr' })} DINARS`;
    }

    const now = new Date();
    const options: Intl.DateTimeFormatOptions = { day: '2-digit', month: '2-digit', year: 'numeric' };
    this.date = now.toLocaleDateString(undefined, options);
  }

  public convetToPDF(): any {
    const htmlString = this.pdfTable.nativeElement.innerHTML;
    console.log('HTML STRING:', htmlString);
    const cssContent = PDF_STYLE;
    console.log(cssContent);

    return this.grantOrderService.sendPdfToServer(
      htmlString,
      cssContent,
      this.datas.task.grantId,
      this.datas.task.benefitName,
      this.dataPdfReview.beneficiaryName,
      this.dataPdfReview.rising,
      this.datas.task.grantTask.id,
    );
  }

  downloadPDF() {
    this.convetToPDF()
      .pipe(switchMap((res) => this.uploadService.downloadFile(res)))
      .subscribe((response) => {
        const data = new Blob([response], { type: 'application/pdf' });
        saveAs(data, 'grant order.pdf');
      });
  }

  roundToDecimals(value: number, decimals: number): number {
    const factor = Math.pow(10, decimals);
    return Math.round(value * factor) / factor;
  }
}

export const PDF_STYLE: string = `
body{
    color: black;
}
#pdfTable{
    font-size: x-large;
  }
  .field{
    margin-top: 0.3125rem;
  }
  .grant-prc-container{
    float: left;
    font-size: x-small;
    font-weight: bold;
    color: black;
    margin-left: 10%;
  }
  .container-2{
    float: right;
    font-size: x-small;
    font-weight: bold;
    color: black;
  }
  .block{
    display: block;
  }
  .clear.hight{
    clear: both;
    height: 3.125rem;
  }
  .clear{
    clear: both;
  }
  .center{
    text-align: center;
  }
  .field-2{
    width: min-content;
    margin: auto;
    height: min-content;
    border: none;
  }
  .title{
    margin: auto;
    font-family: serif;
    font-size: large;
    font-weight: bold;
    color: black;
    white-space: nowrap;
  }
  .title-2{
    text-align: right;
    color: black;
  }
  .grant-tunis{
    display: inline-block;
    width: 6.25rem
  }
  .process-container{
    margin-top: 10%;
  }
  .left-10{
    margin-left: 10%;
  }
  .left-10-top{
      margin-left: 10%;
  }
  .acount-numb{
    display: inline-block;
    height: 0.625rem;
    color: black !important;
    width: fit-content;
  }
  .purpose{
    margin: auto;
    border-collapse: collapse;
    width: 70%;
    border: 1px solid black !important;
    border: 1px;
    margin-top: 7%;
    margin-left: 10%;
  }
  .header{
    border: 1px solid black !important;
  }
  .th-10{
    width: 10%;
    text-align: center;
    color: black;
    font-weight: bold;
    border: 1px solid black;
  }
  .th-20{
    width: 20%;
    text-align: center;
    color: black;
    font-weight: bold;
    border: 1px solid black;
  }
  .th-40{
    width: 40%;
    text-align: center;
    color: black;
    font-weight: bold;
    border: 1px solid black;
  }
  .body{
    border: 1px solid black !important;
  }
  .td-1{
    text-align: center;
    border: 1px solid black;
  }
  .td-2{
    text-align: center;
    min-height: 1.25rem;
    border: 1px solid black;
  }
  .td-3{
    text-align: center;
    font-weight: bold;
    border: 1px solid black;
  }
  .tr{
    border: 1px solid black;
  }
  .grant{
    margin-top: 5%;
    margin-left: 10%;
  }
  .label-container{
    margin-top: 10%;
  }

  .prcs-container{
    float: right;
    margin-right: 10%;
    margin-top: 0.625rem
  }
  .orange-btn{
    float: right;
    margin-top: 0.625rem;
  }
 input::placeholder{
    color: black;
}`;
