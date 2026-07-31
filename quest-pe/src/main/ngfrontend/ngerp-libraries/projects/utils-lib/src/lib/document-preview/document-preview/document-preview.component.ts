import { Component, Inject, Input, OnInit } from '@angular/core';
import { DomSanitizer, SafeHtml, SafeUrl } from '@angular/platform-browser';
import { saveAs } from 'file-saver';
import * as mammoth from 'mammoth';
import * as JSZip from 'jszip';
import { DocumentsServiceInterface } from '../../upload-file/interfaces/documents-service.interface';

@Component({
  selector: 'lib-document-preview',
  templateUrl: './document-preview.component.html',
  styleUrls: ['./document-preview.component.css'],
})
export class DocumentPreviewComponent implements OnInit {
  @Input() data: any;
  isLoading: boolean = false;
  imgUrl: SafeUrl;
  dataUrl: Uint8Array;
  mimeType: string;
  textContent: string;
  htmlContent: SafeHtml;
  csvData: string[][];
  columnLabels: string[] = [];
  jsonExcelFile: any;
  selectedSheetIndex = 0;
  sheetList: string[] = [];
  sheetHeadersList = [];
  sheetContentsList = [];
  maxColumns: number = 0;
  selectedSheetName: string;
  pptxSlides: any[] = [];
  xmlContent: string = '';
  // odt (not supported), doc, docx
  docTypes: string[] = [
    'application/vnd.oasis.opendocument.text',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  ];
  // ods, xls, xlsx
  excelTypes: string[] = [
    'application/vnd.oasis.opendocument.spreadsheet',
    'application/vnd.ms-excel',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  ];
  // odp (not supported), ppt, pptx
  pptTypes: string[] = [
    'application/vnd.oasis.opendocument.presentation',
    'application/vnd.ms-powerpoint',
    'application/vnd.openxmlformats-officedocument.presentationml.presentation',
  ];

  supportedMimeType = [
    ...this.pptTypes,
    ...this.excelTypes,
    ...this.docTypes,
    'application/pdf',
    'text/plain',
    'text/xml',
    'text/csv',
  ];
  unSupportedMimeType = ['application/vnd.oasis.opendocument.presentation', 'application/vnd.oasis.opendocument.text'];

  constructor(
    @Inject('DocumentsService') private documentsService: DocumentsServiceInterface,
    private sanitizer: DomSanitizer,
  ) {}

  ngOnInit(): void {
    console.log('DocumentPreviewTestComponent', this.data);
    this.loadDocument();
  }

  loadDocument() {
    this.isLoading = true;
    this.documentsService.downloadFile(this.data.id).subscribe(
      (res) => {
        if (!res) {
          console.error('Response is null or undefined');
          return;
        }
        this.mimeType = res.type;
        console.log('this.mimeType', this.mimeType);
        if (!this.mimeType) {
          console.error('MIME type is undefined');
          return;
        }
        const blob = new Blob([res], {
          type: res.type,
        });
        switch (true) {
          case this.mimeType === 'application/pdf':
            this.readPdfFile(blob);
            break;

          case this.mimeType === 'text/plain':
            this.readTextFile(blob);
            break;

          case this.isOfType(this.docTypes, this.mimeType):
            this.convertDocxToHtml(blob);
            break;

          case this.isOfType(this.excelTypes, this.mimeType):
            this.readExcelFile(this.data.id);
            break;

          case this.isOfType(this.pptTypes, this.mimeType):
            this.readPptxPdfFile(this.data.id);
            break;

          case this.mimeType === 'text/csv':
            this.readCsvBlob(blob);
            break;

          case this.mimeType === 'text/xml':
            this.parseXmlContent(blob);
            break;

          case this.mimeType.startsWith('image/'):
            this.loadImage(blob);
            break;

          default:
            console.error('Unsupported MIME type:', this.mimeType);
            this.isLoading = false;
            break;
        }
      },
      (error) => {
        console.error('Error loading document:', error);
        this.isLoading = false;
      },
    );
  }

  isOfType(types: string[], mimeType: string): boolean {
    return types.includes(mimeType);
  }

  readPdfFile(blob: any) {
    const fileReader = new FileReader();
    fileReader.onload = () => {
      this.dataUrl = new Uint8Array(fileReader.result as ArrayBuffer);
      this.isLoading = false;
    };
    fileReader.readAsArrayBuffer(blob);
  }

  readPptxPdfFile(id: number) {
    this.documentsService.downloadPptxFile(this.data.id).subscribe(
      (res) => {
        if (!res) {
          console.error('Response is null or undefined');
          return;
        }
        this.mimeType = res.type;
        const blob = new Blob([res], {
          type: res.type,
        });
        if (this.mimeType === 'application/pdf') {
          this.readPdfFile(blob);
        }
      },
      (error) => {
        console.error('Error loading document:', error);
        this.isLoading = false;
      },
    );
  }

  readTextFile(blob: Blob) {
    const reader = new FileReader();
    reader.onloadend = () => {
      this.textContent = reader.result as string;
      this.isLoading = false;
    };
    reader.readAsText(blob);
  }

  convertDocxToHtml(blob: Blob) {
    const reader = new FileReader();

    reader.onloadend = async () => {
      const arrayBuffer = reader.result as ArrayBuffer;
      try {
        const options = {
          convertImage: mammoth.images.imgElement((image) => {
            return image.read('base64').then((imageBuffer) => {
              return {
                src: `data:${image.contentType};base64,${imageBuffer}`,
                style: 'max-width: 100%; height: auto;',
              };
            });
          }),
          styleMap: [
            "p[style-name='Title'] => h1.main-title",
            "p[style-name='Heading 1'] => h2.section-title",
            "p[style-name='Heading 2'] => h3.sub-title",
          ],
        };
        const result = await mammoth.convertToHtml({ arrayBuffer }, options);
        this.htmlContent = this.sanitizer.bypassSecurityTrustHtml(result.value);
      } catch (error) {
        console.error('Error converting document:', error);
      } finally {
        this.isLoading = false;
      }
    };

    reader.onerror = () => {
      console.error('Error reading file:', reader.error);
      this.isLoading = false;
    };

    reader.readAsArrayBuffer(blob);
  }

  async readPptxFile(blob: Blob) {
    try {
      const zip = await JSZip.loadAsync(blob);
      const slidePaths = Object.keys(zip.files).filter((path) => path.match(/ppt\/slides\/slide\d+\.xml/));
      for (const slidePath of slidePaths) {
        const slideXml = await zip.files[slidePath].async('string');
        this.parseSlideContent(slideXml);
      }
      this.isLoading = false;
    } catch (error) {
      console.error('Error reading PowerPoint file:', error);
      this.isLoading = false;
    }
  }

  parseSlideContent(slideXml: string) {
    const parser = new DOMParser();
    const xmlDoc = parser.parseFromString(slideXml, 'text/xml');
    const texts = xmlDoc.getElementsByTagName('a:t');
    let slideContent = '';
    for (let i = 0; i < texts.length; i++) {
      slideContent += `${texts[i].textContent}\n`;
    }
    this.pptxSlides.push(slideContent);
  }

  readCsvBlob(blob: Blob) {
    const reader = new FileReader();
    reader.onload = () => {
      const csvString = reader.result as string;
      const rows = csvString.split(/\r?\n/).filter((row) => row.trim() !== '');
      this.csvData = rows.map((row) => row.split(',').map((cell) => cell.trim()));
      this.maxColumns = this.calculateMaxColumns();
      this.padRowsWithEmptyCells();
      this.generateColumnLabels(this.maxColumns);
      this.isLoading = false;
    };
    reader.readAsText(blob);
  }

  padRowsWithEmptyCells() {
    this.csvData = this.csvData.map((row) => {
      while (row.length < this.maxColumns) {
        row.push('');
      }
      return row;
    });
  }

  readExcelFile(id: number) {
    this.documentsService.downloadXlsxFileAsJson(id).subscribe((res) => {
      this.jsonExcelFile = res;
      console.log('this.jsonExcelFile', this.jsonExcelFile);
      this.sheetList = [];
      this.sheetHeadersList = [];
      this.sheetContentsList = [];
      this.jsonExcelFile.forEach((sheet) => {
        this.sheetList.push(sheet.sheetName);
        this.sheetHeadersList.push(this.getGreatestRowColumnsCount(sheet.sheetContent));
        sheet.sheetContent.forEach((row) => {
          row
            .filter((elt) => elt.isMergedCell)
            .map((mergedCell) => {
              row.splice(row.indexOf(mergedCell) + 1, mergedCell.colGroupCount - 1);
            });
          row
            .filter((elt) => elt.isMergedLinkedCell)
            .map((mergedCell, index) => {
              row.splice(row.indexOf(mergedCell) + 1, mergedCell.colGroupCount - 1);
            });
        });
        this.sheetContentsList.push(sheet.sheetContent);
      });
      if (this.sheetList.length > 0) {
        this.selectSheet(this.sheetList[0]);
      }
    });
  }

  selectSheet(sheetName: string) {
    this.isLoading = true;
    this.selectedSheetIndex = this.sheetList.indexOf(sheetName);
    this.selectedSheetName = sheetName;
    this.generateColumnLabels(this.sheetHeadersList[this.selectedSheetIndex]);
    this.isLoading = false;
  }

  getGreatestRowColumnsCount(rows) {
    return rows.reduce((count, row) => (row.length > count ? row.length - 1 : count), 0);
  }

  getBackgroundColor(cell) {
    return cell != undefined && cell.hexColor != null ? cell.hexColor : '#FFFFFF';
  }

  getRowColumnIterator(row) {
    let removedColCount = row.reduce(
      (cellCount, col) => (col.isMergedCell || col.isMergedLinkedCell ? cellCount + col.colGroupCount - 1 : cellCount),
      0,
    );
    let aux = [...this.columnLabels];
    return aux.slice(0, aux.length - (1 + removedColCount));
  }

  generateColumnLabels(columns: any) {
    this.columnLabels = this.mimeType == 'text/csv' ? [] : [' '];
    for (let i = 0; i < columns; i++) {
      this.columnLabels.push(this.getColumnLabel(i));
    }
  }

  calculateMaxColumns(sheetName?: string) {
    let data = this.csvData;
    return Math.max(0, ...data.map((row) => row.length));
  }

  getColumnLabel(index: number): string {
    let label = '';
    while (index >= 0) {
      label = String.fromCharCode((index % 26) + 65) + label;
      index = Math.floor(index / 26) - 1;
    }
    return label;
  }

  loadImage(blob: Blob) {
    const objectUrl = URL.createObjectURL(blob);
    this.imgUrl = this.sanitizer.bypassSecurityTrustUrl(objectUrl);
    this.isLoading = false;
  }

  parseXmlContent(blob: Blob) {
    const reader = new FileReader();
    reader.onload = () => {
      const xmlString = reader.result as string;
      const parser = new DOMParser();
      const xmlDoc = parser.parseFromString(xmlString, 'text/xml');
      const texts = xmlDoc.getElementsByTagName('a:t');
      let parsedTextContent = '';
      for (let i = 0; i < texts.length; i++) {
        parsedTextContent += `${texts[i].textContent}\n`;
      }
      this.xmlContent = parsedTextContent;
      this.isLoading = false;
    };
    reader.readAsText(blob);
  }

  isSupported() {
    return (
      this.mimeType != null &&
      (this.mimeType.startsWith('image/') || this.supportedMimeType.includes(this.mimeType)) &&
      !this.unSupportedMimeType.includes(this.mimeType)
    );
  }

  downloadFile() {
    this.documentsService.downloadFile(this.data.id).subscribe((res) => {
      const data = new Blob([res], { type: res.type });
      saveAs(data, this.data.name);
    });
  }
}
