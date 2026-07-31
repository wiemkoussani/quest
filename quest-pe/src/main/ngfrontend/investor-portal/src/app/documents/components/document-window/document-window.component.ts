import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver } from '@angular/core';
import { TreeNode, SelectItem } from 'primeng/api';
import { Document } from '../../models/document';
import { DocumentService } from '../../services/document.service';
import { saveAs } from 'file-saver';
import { DocumentsFilter } from '../../models/documentsFilter';
import { DropdownTreeComponent } from '../../../shared/components/dropdown-tree/dropdown-tree.component';
import { Table } from 'primeng/table';

@Component({
  host: {
    '(document:click)': 'onClickEvent($event)',
  },
  selector: 'app-document-window',
  templateUrl: './document-window.component.html',
  styleUrls: ['./document-window.component.css'],
})
export class DocumentWindowComponent implements OnInit {
  @ViewChild('dropdownTree', { read: ViewContainerRef, static: true })
  foldersContainer: ViewContainerRef;
  @ViewChild('dt', { static: true }) table: Table;

  filters: string[] = [];
  types: any[];
  selectedFunds: string[] = [];
  selectedDates: string[] = [];
  selectedCategories: any[] = [];
  selectedTypes: TreeNode[] = [];
  documentTypes: any[] = [];
  documents: Document[] = [];
  initialDocuments: Document[] = [];
  selectedDocuments: any[] = [];
  downloadDocuments: string[] = [];
  totalRecords: number;
  FoldersComponent: DropdownTreeComponent;
  globalFilter: string;
  nbOfRows: number = 10;
  startYearFilter: number = new Date().getFullYear();
  numberYearFilter: number = 9;
  leftButtonVisible: boolean = false;
  rightButtonVisible: boolean = true;
  filterYears: any[] = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
  showFilter: boolean = false;

  constructor(private documentService: DocumentService, private componentFactoryResolver: ComponentFactoryResolver) {}

  async ngOnInit() {
    await this.documentService
      .getInvestorFunds()
      .toPromise()
      .then((res) => {
        this.types = [];
        res['results'].map((fund) => {
          let type: any = { id: null, label: '', value: '' };
          type.id = fund.id;
          type.label = fund.shortName;
          type.value = fund.id;
          this.types.push(type);
        });
        let filters: DocumentsFilter = new DocumentsFilter();
        this.types.map((fund) => filters.funds.push(fund.id));
        this.documentService.getFundDocuments(null, filters).subscribe((res) => {
          this.totalRecords = res['count'];
          res['results'].map((doc) => {
            let document: Document = new Document();
            document.convertToDocument(doc);
            this.documents.push(document);
          });
          this.initialDocuments = [...this.documents];
        });
      });
  }

  hideFilter() {
    this.showFilter = !this.showFilter;
  }
  onClickEvent(event) {}

  createFoldersTree(data: any) {
    let folders: any[] = [];
    data.map((folder) => {
      let parent: any = { label: '' };
      if (folder.folders.length == 0) {
        parent.label = folder.name;
      } else {
        parent = this.getChildFolders(folder);
        parent.label = folder.name;
      }
      folders.push(parent);
    });
    return folders;
  }

  getChildFolders(folder) {
    let parent: any = { label: '' };
    parent.children = [];
    folder.folders.map((child) => {
      let childF: any = { label: '' };
      if (child.folders.length == 0) {
        childF.label = child.name;
      } else {
        childF = this.getChildFolders(child);
        childF.label = child.name;
      }
      parent.children.push(childF);
    });
    return parent;
  }

  disableAdd(event) {
    if (!(event.label == 8 || event.label == 46)) {
      return false;
    }
  }

  filterTable(event: any) {
    let filters: DocumentsFilter = new DocumentsFilter();
    filters.funds = [...this.selectedFunds];
    filters.categories = [...this.selectedCategories];
    filters.categories = [...this.selectedCategories.map((value) => value.id)];
    this.selectedDates.map((selectedDate) => {
      filters.years.push(+selectedDate);
    });
    this.documents = [];
    this.totalRecords = 0;
    this.globalFilter = '';
    if (filters.funds.length == 0) {
      this.types.map((fund) => filters.funds.push(fund.id));
    }
    this.documentService.getFundDocuments(null, filters).subscribe((res) => {
      this.documents = [];
      this.totalRecords = res['count'];
      res['results'].map((doc) => {
        let document: Document = new Document();
        document.convertToDocument(doc);
        this.documents.push(document);
      });
      this.initialDocuments = [...this.documents];
    });
    this.table.first = 0;
  }

  addDocument(event, document) {
    if (this.selectedDocuments.length == 0) {
      this.downloadDocuments = [];
    } else if (event == true) {
      this.downloadDocuments.push(document.name);
    } else {
      this.downloadDocuments.splice(this.downloadDocuments.indexOf(document.name), 1);
    }
  }

  removeDownload(event) {
    this.initialDocuments.map((doc) => {
      if (doc.name == event.value) {
        this.selectedDocuments.splice(this.selectedDocuments.indexOf(doc.id.toString()), 1);
      }
    });
    this.selectedDocuments = [...this.selectedDocuments];
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 708;
    options.height = 700;
    return options;
  }

  downloadZipDocuments() {
    let ids: number[] = [];
    this.selectedDocuments.map((docId) => {
      ids.push(docId);
    });
    this.documentService.downloadZipFile(ids).subscribe(
      (res) => {
        const data = new Blob([res], { type: 'text/zip' });
        saveAs(data, 'documents.zip');
      },
      (err) => {
        console.log(err);
      },
    );
  }

  onPageChange(event) {
    let filters: DocumentsFilter = new DocumentsFilter();
    filters.funds = [...this.selectedFunds];
    filters.categories = [...this.selectedCategories.map((value) => value.id)];
    if (filters.funds.length == 0) {
      this.types.map((fund) => filters.funds.push(fund.id));
    }
    this.selectedDates.map((selectedDate) => {
      filters.years.push(+selectedDate);
    });
    this.documentService.getFundDocuments(event.first / this.nbOfRows + 1, filters).subscribe((res) => {
      this.setPage(res['results'], event.first / this.nbOfRows + 1);
      this.initialDocuments = [...this.documents];
    });
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.documents[index] == undefined) {
      data.map((doc) => {
        let document: Document = new Document();
        document.convertToDocument(doc);
        this.documents[index] = document;
        index++;
      });
    }
  }

  filterChange(event) {
    let filters: DocumentsFilter = new DocumentsFilter();
    filters.funds = [...this.selectedFunds];
    filters.categories = [...this.selectedCategories.map((value) => value.id)];
    this.selectedDates.map((selectedDate) => {
      filters.years.push(+selectedDate);
    });
    if (filters.funds.length == 0) {
      this.types.map((fund) => filters.funds.push(fund.id));
    }
    this.documentService.getFundDocumentsList(filters).subscribe((res) => {
      this.documents = [];
      res['results'].map((doc) => {
        if (doc.name.toLowerCase().includes(event.toLowerCase())) {
          let document: Document = new Document();
          document.convertToDocument(doc);
          this.documents.push(document);
        }
      });
    });
    this.table.first = 0;
  }

  resetFilters() {
    this.selectedFunds = [];
    this.selectedCategories = [];
    this.selectedDates = [];
    this.globalFilter = '';
    this.selectedDocuments = [];
    this.downloadDocuments = [];
    this.filterTable(null);
  }

  generateYearsFilter(startYear: number, arrLength: number): number[] {
    let res: any[] = [];
    let y = startYear;
    for (let i = 0; i < arrLength; i++) {
      res.push({ label: y.toString(), value: y });
      y--;
    }
    return res;
  }

  nextPageYearsFilter() {
    if (this.rightButtonVisible) {
      this.startYearFilter -= this.numberYearFilter;
      this.filterYears = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      this.leftButtonVisible = true;
      if (this.filterYears.some((yearObj) => yearObj.value == 1972)) this.rightButtonVisible = false;
    }
  }
  previousPageYearsFilter() {
    if (this.leftButtonVisible) {
      this.startYearFilter += this.numberYearFilter;
      this.filterYears = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      if (this.startYearFilter == new Date().getFullYear()) this.leftButtonVisible = false;
      if (!this.rightButtonVisible) this.rightButtonVisible = true;
    }
  }
}
