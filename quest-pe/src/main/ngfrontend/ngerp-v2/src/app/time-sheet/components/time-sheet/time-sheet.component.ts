import { Component, Inject, OnInit, ViewChild, Output, EventEmitter, Input } from '@angular/core';
import { isNil } from 'lodash';
import { forkJoin, noop, Subject } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { TimeSheetService } from '../../services/time-sheet.service';
import { DailyTimeSheet } from '../../models/daily-time-sheet';
import { switchMap, tap } from 'rxjs/operators';
import { MonthlyTimeSheet } from '../../models/monthly-time-sheet';
import { DOCUMENT, formatDate, DatePipe } from '@angular/common';
import { Calendar, CalendarModule } from 'primeng/calendar';
import { AnnualTimeSheet } from '../../models/annual-time-sheet';
import { ConfirmationDialogService } from 'window-lib';
import { FormGroup, UntypedFormBuilder, FormControl } from '@angular/forms';
import { PositionsEnum } from '../reporting/charts/charts.component';
import { ParametersService } from 'src/app/utils/services/parameters.service';
import * as FileSaver from 'file-saver';
import * as XLSX from 'xlsx';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

const EXCEL_TYPE = 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8';
const EXCEL_EXTENSION = '.XLSX';

@Component({
  selector: 'app-time-sheet',
  templateUrl: './time-sheet.component.html',
  styleUrls: ['./time-sheet.component.css'],
})
export class TimeSheetComponent implements OnInit {
  @ViewChild(Calendar, { static: true }) calendar: Calendar;
  @Input() position: PositionsEnum;
  maxRowSpan = 1;
  header: any[] = [];
  lowestLevel = [];
  categories = [];
  workLoadCategories = [];
  dailyTimeSheetList: DailyTimeSheet[] = [];
  monthlyTimeSheetList: any[] = [];
  annualTimeSheetList: any[] = [];
  holidays: any[] = [];
  cellDataChanged: Subject<any> = new Subject<any>();
  dateChanged: Subject<Date> = new Subject<Date>();
  date: Date = new Date();
  today: Date = new Date();
  isValid: boolean;
  form: FormGroup = this.fb.group({
    collaboratorList: [[]],
  });
  form_id: FormGroup = this.fb.group({
    collaboratorList: [[]],
  });

  collaborators: any[] = [];
  parameters: any = {};
  positions: any[];
  user_position: string = '';
  user_id: number;
  filterOn: boolean = false;
  startDate: Date = new Date();
  endDate: Date = new Date();
  collaborator_id: number;
  collaborators_id: number[] = [];
  dailyTimeSheetToExport: any[] = [];
  totalTimeSheetToExport: any[][] = [];
  totalCategory: any = [];
  worksheet1: XLSX.WorkSheet;
  worksheet2: any[] = [];

  maxNbHoursWorkingPerDay: number = 7;
  public formGroup: FormGroup = new FormGroup({
    startDate: new FormControl(''),
    endDate: new FormControl(''),
  });

  constructor(
    private fb: UntypedFormBuilder,
    private datePipe: DatePipe,
    private http: HttpClient,
    private parametersService: ParametersService,
    private timeSheetService: TimeSheetService,
    @Inject(DOCUMENT) private document: Document,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
  ) {}
  async ngOnInit() {
    console.log(this.header);
    let config = await this.parametersService.getUserConfiguration().toPromise();
    this.timeSheetService.collaborator_id = config.user.id;
    if (!isNil(config.user.position)) {
      this.user_position = config.user.superAdmin ? 'Admin' : '';
    }
    this.user_id = config.user.id;

    this.timeSheetService.getMaxHoursWorkingPerDay().subscribe((res) => {
      this.maxNbHoursWorkingPerDay = +res.value;
    });

    this.timeSheetService.getParameters().subscribe((res) => {
      this.parameters = res;
      this.collaborators = [
        ...this.parameters.dealManagers,
        ...this.parameters.analysts,
        ...this.parameters.associates,
        ...this.parameters.admins,
      ];
      this.timeSheetService
        .getWorkCategories()
        .pipe(
          tap((categories) => this.setupGrid(categories)),
          switchMap((_) =>
            forkJoin(
              this.timeSheetService.getDailyTimeSheetList(this.date),
              this.timeSheetService.getMonthlyTimeSheet(this.date),
              this.timeSheetService.getAnnualTimeSheet(this.date.getFullYear()),
            ),
          ),
        )
        .subscribe(([dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet]) =>
          this.setTimeSheetData(dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet),
        );
    });

    this.form_id.valueChanges
      .pipe(
        tap((value) => {
          this.collaborators_id = [];
          value.collaboratorList.map((user) => {
            this.collaborators_id.push(user.id);
          });
        }),
      )
      .subscribe();

    this.form.valueChanges
      .pipe(
        tap((value) => {
          this.timeSheetService.collaborator_id = value.collaboratorList.id;
          this.maxRowSpan = 1;
          this.header = [];
          this.lowestLevel = [];
          this.categories = [];
          this.workLoadCategories = [];
          this.dailyTimeSheetList = [];
          this.monthlyTimeSheetList = [];
          this.annualTimeSheetList = [];

          this.timeSheetService
            .getWorkCategories()
            .pipe(
              tap((categories) => this.setupGrid(categories)),
              switchMap((_) =>
                forkJoin(
                  this.timeSheetService.getDailyTimeSheetList(this.date),
                  this.timeSheetService.getMonthlyTimeSheet(this.date),
                  this.timeSheetService.getAnnualTimeSheet(this.date.getFullYear()),
                ),
              ),
            )
            .subscribe(([dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet]) =>
              this.setTimeSheetData(dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet),
            );

          this.dateChanged
            .asObservable()
            .pipe(
              switchMap((_) =>
                forkJoin(
                  this.timeSheetService.getDailyTimeSheetList(this.date),
                  this.timeSheetService.getMonthlyTimeSheet(this.date),
                  this.timeSheetService.getAnnualTimeSheet(this.date.getFullYear()),
                ),
              ),
            )
            .subscribe(([dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet]) =>
              this.setTimeSheetData(dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet),
            );
        }),
      )
      .subscribe();

    /* this.timeSheetService.getWorkCategories()
            .pipe(
                tap(categories => {
                    this.setupGrid(categories);
                    console.log("collaborator id==>",this.timeSheetService.collaborator_id)}),
                switchMap(_ => forkJoin(this.timeSheetService.getDailyTimeSheetList(this.date), this.timeSheetService.getMonthlyTimeSheet(this.date), this.timeSheetService.getAnnualTimeSheet(this.date.getFullYear())))
            )
            .subscribe(([dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet]) => this.setTimeSheetData(dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet)); */

    this.dateChanged
      .asObservable()
      .pipe(
        switchMap((_) =>
          forkJoin(
            this.timeSheetService.getDailyTimeSheetList(this.date),
            this.timeSheetService.getMonthlyTimeSheet(this.date),
            this.timeSheetService.getAnnualTimeSheet(this.date.getFullYear()),
          ),
        ),
      )
      .subscribe(([dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet]) =>
        this.setTimeSheetData(dailyTimeSheetList, monthlyTimeSheet, annualTimeSheet),
      );
  }

  setTimeSheetData(dailyTimeSheetList?, monthlyTimeSheet?, annualTimeSheet?) {
    this.dailyTimeSheetList = [];
    this.monthlyTimeSheetList = [];
    this.annualTimeSheetList = [];

    if (dailyTimeSheetList.length != 0) {
      dailyTimeSheetList.map((dts) => {
        let dailyTimeSheet = new DailyTimeSheet();
        dailyTimeSheet.convert(dts);
        this.dailyTimeSheetList.push(dailyTimeSheet);
      });
    } else {
      let month = this.date.getMonth();
      let day = new Date(this.date.getFullYear(), this.date.getMonth(), 1);
      while (day.getMonth() === month) {
        this.dailyTimeSheetList.push(new DailyTimeSheet(new Date(day), this.workLoadCategories));
        day.setDate(day.getDate() + 1);
      }
    }
    if (monthlyTimeSheet.length != 0) {
      let newMTS = new MonthlyTimeSheet();
      newMTS.convert(monthlyTimeSheet[0]);
      this.monthlyTimeSheetList.push(newMTS);
    } else this.monthlyTimeSheetList.push(new MonthlyTimeSheet(this.date, this.workLoadCategories));

    if (annualTimeSheet.length != 0) {
      let newATS = new AnnualTimeSheet();
      newATS.convert(annualTimeSheet[0]);
      this.annualTimeSheetList.push(newATS);
    } else this.annualTimeSheetList.push(new AnnualTimeSheet(this.date, this.workLoadCategories));
  }

  setupGrid(categories) {
    this.categories = categories;
    this.categories.map((node) => this.getWorkLoadCategories(node));
    this.createHeader();
  }

  getWorkLoadCategories(node) {
    if (this.haveSubCategories(node)) {
      node.subCategories.map((subNode) => this.getWorkLoadCategories(subNode));
      this.workLoadCategories.push({ id: node.id, label: node.label, active: true, isTotal: true });
    } else this.workLoadCategories.push(node);
  }

  createHeader() {
    this.categories.map((node) => this.setColSpan(node, 0));
    this.categories.map((node) => this.setRowSpan(node));
    this.categories.map((node) => this.divideLevels(node, 0));
    this.header[0].push({ header: 'Total2', rowSpan: this.maxRowSpan + 1, totalOf: 'row' });
    this.header[0].unshift({ header: 'Day Of The Week', rowSpan: this.maxRowSpan + 1 });
    this.header[0].unshift({ header: 'Work Dates', rowSpan: this.maxRowSpan + 1 });
  }

  setColSpan(node, level) {
    this.maxRowSpan < level ? (this.maxRowSpan = level) : noop();
    if (this.haveSubCategories(node)) {
      if (node.subCategories.length > 1) {
        node.subCategories.push({ label: 'Total', totalOf: node.id });
      }
      node.subCategories.map((subNode) => this.setColSpan(subNode, level + 1));
    } else {
      node.colSpan = 1;
      node.level = level;
      return;
    }
    node.colSpan = this.getColSpan(node.subCategories);
    node.level = level;
  }

  haveSubCategories(node: any): boolean {
    return !isNil(node.subCategories) && node.subCategories.length != 0;
  }

  getColSpan(subCat) {
    let colSpan = 0;
    subCat.map((node) => (colSpan += node.colSpan));
    return colSpan;
  }

  setRowSpan(node) {
    if (this.haveSubCategories(node)) {
      node.rowSpan = 1;
      node.subCategories.map((subNode) => this.setRowSpan(subNode));
    } else {
      node.rowSpan = this.maxRowSpan + 1 - node.level;
    }
  }

  divideLevels(node, level: number) {
    if (isNil(this.header[level])) this.header[level] = [];

    if (node.level == level) {
      this.header[level].push({ id: node.id, header: node.label, rowSpan: node.rowSpan, colSpan: node.colSpan });
    }
    if (this.haveSubCategories(node)) node.subCategories.map((subNode) => this.divideLevels(subNode, level + 1));
    else {
      if (node.label == 'Total') {
        this.lowestLevel.push({
          id: node.id,
          header: 'Total',
          rowSpan: node.rowSpan,
          colSpan: node.colSpan,
          totalOf: node.totalOf,
        });
      } else {
        this.lowestLevel.push({
          id: node.id,
          header: node.label,
          rowSpan: node.rowSpan,
          colSpan: node.colSpan,
        });
      }
    }
  }

  getNgModel(rowData, id: number) {
    if (!isNil(rowData))
      if (!isNil(rowData.workLoadDistribution.find((wl) => wl.category.id == id))) {
        return rowData.workLoadDistribution.find((wl) => wl.category.id == id);
      } else {
        this.fixDailyTimeSheets(id);
        return rowData.workLoadDistribution.find((wl) => wl.category.id == id);
      }
    return { volume: 0 };
  }

  fixDailyTimeSheets(id: number) {
    this.dailyTimeSheetList.map((dts) =>
      dts.workLoadDistribution.push({
        category: this.workLoadCategories.find((c) => c.id == id),
        volume: 0,
      }),
    );
    this.monthlyTimeSheetList[0].workLoadDistribution.push({
      category: this.workLoadCategories.find((c) => c.id == id),
      volume: 0,
    });
    this.annualTimeSheetList[0].workLoadDistribution.push({
      category: this.workLoadCategories.find((c) => c.id == id),
      volume: 0,
    });
  }

  setNgModel(rowData, event: any, id: number) {
    rowData.workLoadDistribution.find((wl) => wl.category.id == id).volume = event;
  }

  isValidTotal(): boolean {
    this.isValid = true;
    this.dailyTimeSheetList.forEach((dts) => {
      if (dts.total > this.maxNbHoursWorkingPerDay) {
        this.isValid = false;
      }
    });
    return this.isValid;
  }

  saveTimeSheet() {
    if (!this.isValidTotal()) {
      this.confirmationDialogService.displayAlertModal(
        `Total per day cannot be greater than ${this.maxNbHoursWorkingPerDay}`,
      );
    } else if (!this.isMyTimeSheet()) {
      this.confirmationDialogService.displayAlertModal('TimeSheet cannot be saved');
    } else {
      this.timeSheetService
        .saveDailyTimeSheetList(this.dailyTimeSheetList)

        .subscribe((dailyTimeSheetList: any[]) => {
          let newDTSList: DailyTimeSheet[] = [];
          dailyTimeSheetList.map((dts) => {
            let dailyTimeSheet = new DailyTimeSheet();
            dailyTimeSheet.convert(dts);
            newDTSList.push(dailyTimeSheet);
          });
          this.dailyTimeSheetList = [...newDTSList];
        });
      this.timeSheetService
        .saveMonthlyTimeSheet(this.monthlyTimeSheetList[0])

        .subscribe((monthlyTimeSheetList) => {
          let newMTSList = [];
          let newMTS = new MonthlyTimeSheet();
          newMTS.convert(monthlyTimeSheetList);
          newMTSList.push(newMTS);
          this.monthlyTimeSheetList = [...newMTSList];
        });
      this.timeSheetService.saveAnnualTimeSheet(this.annualTimeSheetList[0]).subscribe((annualTimeSheetList) => {
        let newATSList = [];
        let newATS = new AnnualTimeSheet();
        newATS.convert(annualTimeSheetList);
        newATSList.push(newATS);
        this.annualTimeSheetList = [...newATSList];
      });
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Timesheet had been saved successfully',
        'Success',
      );
    }
  }

  cancel() {}

  scroll() {
    if (this.date.getMonth() != this.today.getMonth() || this.date.getFullYear() != this.today.getFullYear()) {
      this.date = new Date(this.today.getFullYear(), this.today.getMonth(), 1);
      this.dateChanged.next(this.date);
      setTimeout(() => {
        let index = this.dailyTimeSheetList.findIndex((dts) => this.isToday(dts.date));
        let elmnt = document.getElementById(`${index}`);
        elmnt.scrollIntoView();
      }, 200);
    } else {
      let index = this.dailyTimeSheetList.findIndex((dts) => this.isToday(dts.date));
      let elmnt = document.getElementById(`${index}`);
      elmnt.scrollIntoView();
    }
  }

  previousMonth() {
    let month = this.date.getMonth();
    let year = this.date.getFullYear();
    if (month != 0) {
      month--;
      this.date = new Date(year, month, 1);
    } else {
      month = 11;
      year--;
      this.date = new Date(year, month, 1);
    }
    this.dateChanged.next(this.date);
  }

  nextMonth() {
    let month = this.date.getMonth();
    let year = this.date.getFullYear();
    if (month != 11) {
      month++;
      this.date = new Date(year, month, 1);
    } else {
      month = 0;
      year++;
      this.date = new Date(year, month, 1);
    }
    this.dateChanged.next(this.date);
  }

  isToday(date: Date): boolean {
    return (
      date.getDate() == this.today.getDate() &&
      date.getMonth() == this.today.getMonth() &&
      date.getFullYear() == this.today.getFullYear()
    );
  }

  isWeekEnd(dayOfTheWeek: string): boolean {
    return dayOfTheWeek == 'Saturday' || dayOfTheWeek == 'Sunday';
  }

  showCalendar(event) {
    this.calendar.showOverlay();
    event.stopPropagation();
  }
  isMyTimeSheet(): boolean {
    console.log('this.timeSheetService.collaborator_id=>', this.timeSheetService.collaborator_id);
    console.log('this.user_id==>', this.user_id);
    return this.timeSheetService.collaborator_id == this.user_id;
  }

  showFilter() {
    this.filterOn = !this.filterOn;
    this.reset();
  }

  exportAsExcelFile() {
    let fileName: string = '';
    if (this.user_position != 'Admin') {
      this.collaborators_id[0] = this.user_id;
    }
    if (this.startDate <= this.endDate) {
      for (let i = 0; i < this.collaborators_id.length; i++) {
        fileName += `${
          this.collaborators.find((collaborator) => collaborator.id == this.collaborators_id[i]).firstName
        }_`;
      }
      fileName += `${this.transformDate(this.startDate)}/${this.transformDate(this.endDate)}_`;
      this.exportAsExcel(fileName, this.collaborators_id);
    }
  }

  exportAsExcel(excelFileName: string, id: number[]) {
    let workbook: XLSX.WorkBook = XLSX.utils.book_new();
    let excelBuffer: any;
    for (let i = 0; i < id.length; i++) {
      this.getWorkSheet(id[i], i);
    }

    setTimeout(() => {
      for (let i = 0; i < id.length; i++) {
        let name = this.collaborators.find((collaborator) => collaborator.id == id[i]).firstName;
        workbook.SheetNames.push(name);
        workbook.Sheets[name] = this.worksheet2[i];
        if (i == id.length - 1) {
          excelBuffer = XLSX.write(workbook, { bookType: 'xlsx', type: 'array', cellStyles: true });
          this.saveAsExcelFile(excelBuffer, excelFileName);
          this.worksheet2 = [];
        }
      }
    }, 2300);
  }

  getWorkSheet(id: number, i: number): any {
    this.timeSheetService
      .getTimeSheetToExport(this.transformDate(this.startDate), this.transformDate(this.endDate), id)

      .subscribe((res) => {
        res.forEach((r) => {
          this.dailyTimeSheetToExport.push(this.toDailyTimsheetExport(r));
        });
        if (!isNil(this.dailyTimeSheetToExport[0])) {
          this.totalCategory.push('Total');
          this.totalCategory.push(' + ');
          for (let i = 2; i < this.dailyTimeSheetToExport[0].length; i++) {
            let tot = 0;
            this.dailyTimeSheetToExport.forEach((r) => (tot += r[i]));
            this.totalCategory.push(tot);
          }
        }
        this.totalTimeSheetToExport = [this.totalCategory];
        let element = document.getElementById('excel');
        let worksheet: XLSX.WorkSheet = {};

        worksheet = XLSX.utils.table_to_sheet(element);

        if (this.dailyTimeSheetToExport.length == 0) {
          let i = 0;
          while (i < 35) {
            this.dailyTimeSheetToExport.push(this.emptyDailyTimsheetExport());
            i++;
          }
        }

        let old_range = worksheet['!ref'];
        let range = XLSX.utils.decode_range(old_range);
        range.e.r = 0;
        worksheet['!ref'] = XLSX.utils.encode_range(range);

        XLSX.utils.sheet_add_json(worksheet, this.dailyTimeSheetToExport, {
          skipHeader: true,
          origin: `A${this.maxRowSpan + 2}`,
        });
        XLSX.utils.sheet_add_json(worksheet, this.totalTimeSheetToExport, {
          skipHeader: true,
          origin: `A${this.dailyTimeSheetToExport.length + this.maxRowSpan + 2}`,
        });
        worksheet['!margins'] = { left: 1.0, right: 1.0, top: 1.0, bottom: 1.0, header: 0.5, footer: 0.5 };
        this.worksheet2[i] = worksheet;
        this.dailyTimeSheetToExport = [];
        this.totalTimeSheetToExport = [];
        this.totalCategory = [];
      });
  }

  private saveAsExcelFile(buffer: any, fileName: string): void {
    console.log('triggered export');
    const data: Blob = new Blob([buffer], { type: EXCEL_TYPE });
    FileSaver.saveAs(data, `${fileName}export${EXCEL_EXTENSION}`);
  }

  toDailyTimsheetExport(dts: any): any {
    let dtsToExport: any = [];
    let total: number = 0;
    dtsToExport.push(formatDate(dts.date, 'dd-MMM-yyyy', 'en-FR'));
    dtsToExport.push(dts.dayOfTheWeek);

    this.workLoadCategories.forEach((cat) => {
      if (cat.active) {
        if (
          !isNil(dts.workLoadDistributionDto.find((c) => c.category.id == cat.id)) &&
          cat.isTotal != true
        ) {
          total += dts.workLoadDistributionDto.find((c) => c.category.id == cat.id).volume;
        }

        dtsToExport.push(dts.workLoadDistributionDto.find((c) => c.category.id == cat.id).volume);
      }
    });
    dtsToExport.push(total);
    return dtsToExport;
  }
  reset() {
    // this.form_id=this.fb.group({
    //     collaboratorList: [[]]
    //  });
    this.startDate = new Date();
    this.endDate = new Date();
  }
  transformDate(date): string {
    return this.datePipe.transform(date, 'yyyy-MM-dd');
  }
  emptyDailyTimsheetExport(): any {
    let dtsToExport: any = [];
    let i = 0;
    for (i = 0; i < this.workLoadCategories.length + 4; i++) {
      dtsToExport.push(' ');
    }
    return dtsToExport;
  }
}
