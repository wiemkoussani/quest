import {
  Component,
  OnInit,
  Input,
  ViewChild,
  ViewContainerRef,
  ElementRef,
  ComponentFactoryResolver,
  Output,
  EventEmitter,
  ChangeDetectorRef,
} from '@angular/core';
import { SelectItem, SelectItemGroup, TreeNode } from 'primeng/api';
import * as Highcharts from 'highcharts';
import { ComparatorService } from 'src/app/portfolio/services/comparator.service';
import { IndicatorBloc } from 'src/app/portfolio/models/indicator-bloc';
import { OperationBloc } from 'src/app/portfolio/models/operation-bloc';
import { PortalComparatorBloc } from 'src/app/portfolio/models/Portal-comparator-bloc';
import { FinancialAnalysis } from 'src/app/portfolio/models/financial-analysis';
import { ComparatorConfiguration } from 'src/app/portfolio/models/comparator-configuration';
import { SearchService } from '../../../utils/services/search.service';
import { ComparatorConstants } from '../../models/comparator-constants';
import { isUndefined, isNil } from 'lodash';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-comparator',
  templateUrl: './comparator.component.html',
  styleUrls: ['./comparator.component.css'],
})
export class ComparatorComponent implements OnInit {
  @Input() data: any;
  @Input() type: string;
  @Input('confId') config: number;
  @Output() dataChangeEvent = new EventEmitter();
  @ViewChild('chartX', { static: true }) XElem: ElementRef;
  @ViewChild('chartY', { static: true }) YElem: ElementRef;
  @ViewChild('fVal', { static: true }) fValElem: ElementRef;
  @ViewChild('sVal', { static: true }) sValElem: ElementRef;

  cols: any[];
  types: SelectItem[];
  selectedTypes: string[] = [];
  rows: any[] = [];
  classicFinancialIndicators: SelectItemGroup[];
  bankingFinancialIndicators: SelectItemGroup[];
  insuranceFinancialIndicators: SelectItemGroup[];
  classicImpactDataIndicators: SelectItem[];
  bankingImpactDataIndicators: SelectItem[];
  insuranceImpactDataIndicators: SelectItem[];
  years: SelectItem[];
  reports: SelectItem[] = [];
  ind: string[][] = [];
  yrs: string[][] = [];
  reps: string[][] = [];
  draggedIndex: number;
  fValues: number[][] = [];
  sValues: number[][] = [];
  ratios: number[][] = [];
  diffs: number[][] = [];
  variations: number[][] = [];
  firstRowExpand: boolean = true;
  dbCompanies: any[] = [];
  dbCountries: any[] = [];
  dbSectors: any[] = [];
  dbFinancialSectors: any[] = [];
  dbFunds: any[] = [];
  values: number[][] = [];
  draggedColumn: number;
  xValues: any[] = [];
  yValues: any[] = [];
  showChart: boolean = false;
  xTitle: string;
  yTitle: string;
  dropBlock: boolean = true;
  xDropped: boolean = false;
  yDropped: boolean = false;
  Highcharts = Highcharts;
  chartConstructor = 'chart';
  chartOptions = {
    chart: {
      type: 'scatter',
      zoomType: 'xy',
    },
    title: {
      text: '',
    },
    xAxis: {
      title: {
        enabled: true,
        text: 'Height (cm)',
      },
      startOnTick: true,
      endOnTick: true,
      showLastLabel: true,
    },
    yAxis: {
      title: {
        text: 'Weight (kg)',
      },
    },
    legend: {
      layout: 'vertical',
      align: 'left',
      verticalAlign: 'top',
      x: 100,
      y: 70,
      floating: true,
      borderWidth: 1,
    },
    plotOptions: {
      scatter: {
        marker: {
          radius: 5,
          states: {
            hover: {
              enabled: true,
              lineColor: 'rgb(100,100,100)',
            },
          },
        },
        states: {
          hover: {
            marker: {
              enabled: false,
            },
          },
        },
        tooltip: {
          headerFormat: '<b>{series.name}</b><br>',
          pointFormat: '{point.x} cm, {point.y} kg',
        },
      },
    },
    series: [
      {
        name: 'Female',
        color: 'rgba(223, 83, 83, .5)',
        data: [],
      },
    ],
  };
  loadedCompanies: any[] = [];
  checkedCompanies: any[] = [];
  loadedFinancialSectors: SelectItem[] = [];
  checkedFinancialSectors: any;
  loadedFunds: SelectItem[] = [];
  checkedFunds: any[] = [];
  firstDraggedLabels: string[] = [];
  secondDraggedLabels: string[] = [];
  configName: string = '';
  displayConfig: boolean = false;
  financials: any[] = [];
  impactDatas: any[] = [];
  resultCompanies: any[] = [];
  editedConfigurationName: string;
  lastFilterConfig: any = {};
  submitted: boolean = false;
  filterSectors: any[] = [];
  filterCountries: any[] = [];

  constructor(
    private comparatorService: ComparatorService,
    private componentFactoryResolver: ComponentFactoryResolver,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private cd: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    this.type = this.data['type'];
    this.config = this.data['configId'];
    this.comparatorService.getFinancialComparatorParams().subscribe((res) => {
      this.dbCompanies = res['companies'];
      res['companies'].map((company) => {
        let item: any = { name: '', value: '' };
        item.name = company.name;
        item.value = company.id;
        this.loadedCompanies.push(item);
      });
      this.dbFinancialSectors = res['financialSector'];
      res['financialSector'].map((sector) => {
        let item: SelectItem = { label: '', value: '' };
        item.label = sector.value;
        item.value = sector.value;
        this.loadedFinancialSectors.push(item);
      });
      this.dbCountries = res['countries'];
      this.dbSectors = res['sectors'];
      res['financialType'].map((finType) => {
        let report: any = { label: '', value: '' };
        report.label = finType.value;
        report.value = finType.value;
        this.reports.push(report);
      });
      if (!isNil(this.config)) {
        this.loadConfiguration(this.config);
      }
    });
    this.selectedTypes.push('');
    this.types = [
      { label: 'Indicator', value: 'indicator' },
      { label: 'Ratio', value: 'ratio' },
      { label: 'Difference', value: 'difference' },
      { label: 'Variation', value: 'variation' },
    ];
    this.cols = [{ header: 'Company', field: '' }];
    this.years = ComparatorConstants.YEARS;
    this.classicFinancialIndicators = ComparatorConstants.CLASSICFINANCIALINDICATORS;
    this.bankingFinancialIndicators = ComparatorConstants.BANKINGFINANCIALINDICATORS;
    this.insuranceFinancialIndicators = ComparatorConstants.INSURANCEFINANCIALINDICATORS;
    this.classicImpactDataIndicators = ComparatorConstants.CLASSICIMPACTINDICATORS;
    this.bankingImpactDataIndicators = ComparatorConstants.BANKINGIMPACTINDICATORS;
    this.insuranceImpactDataIndicators = ComparatorConstants.INSURANCEIMPACTINDICATORS;
  }

  addColumn() {
    let column: any = { header: null, field: '' };
    if (this.getNbofIndicatorColumns() < 2) {
      this.types[1].disabled = true;
      this.types[2].disabled = true;
      this.types[3].disabled = true;
    } else {
      this.types[1].disabled = false;
      this.types[2].disabled = false;
      this.types[3].disabled = false;
    }
    this.cols.push(column);
    if (this.cols.length < 3) {
      for (let i = 0; i < this.rows.length; i += 1) {
        this.ind[i] = [];
        this.yrs[i] = [];
        this.reps[i] = [];
      }
    }
  }

  getNbofIndicatorColumns(): number {
    let nb: number = 0;
    this.selectedTypes
      .filter((col) => col == 'indicator')
      .map((column) => {
        nb += 1;
      });
    return nb;
  }

  allowDrop(ev) {
    ev.preventDefault();
  }

  drag(ev, i) {
    ev.dataTransfer.setData('text', ev.target.id);
    this.draggedColumn = i;
  }

  drop(ev) {
    ev.preventDefault();
    let data = ev.dataTransfer.getData('text');
    let nodeCopy = <HTMLScriptElement>document.getElementById(data).cloneNode(true);
    let row: number = Number(nodeCopy.id.substring(0, nodeCopy.id.indexOf('drag')).match(/\d+$/));
    let column: number = Number(nodeCopy.id.substring(nodeCopy.id.indexOf('g'), nodeCopy.id.length).match(/\d+$/));
    let aux: string = ev.target.id.substring(0, ev.target.id.indexOf('Val') - 1);
    let targetRow: number = Number(aux.match(/\d+$/));
    let targetColumn: number = Number(
      ev.target.id.substring(nodeCopy.id.indexOf('l'), ev.target.id.length).match(/\d+$/),
    );
    nodeCopy.id = ev.target.id;

    if (ev.target.childNodes[0] != null) {
      ev.target.removeChild(ev.target.childNodes[0]);
    }
    if (this.type == 'financial') {
      nodeCopy.innerHTML = `${this.ind[row][column]}-${this.yrs[row][column]}-${this.reps[row][column]}`;
    } else {
      nodeCopy.innerHTML = `${this.ind[row][column]}-${this.yrs[row][column]}`;
    }
    ev.target.appendChild(nodeCopy);

    if (ev.target.id.includes('fVal')) {
      if (this.type == 'financial') {
        this.firstDraggedLabels[
          targetColumn
        ] = `${this.ind[row][column]}-${this.yrs[row][column]}-${this.reps[row][column]}`;
      } else {
        this.firstDraggedLabels[targetColumn] = `${this.ind[row][column]}-${this.yrs[row][column]}`;
      }
    }
    if (ev.target.id.includes('sVal')) {
      if (this.type == 'financial') {
        this.secondDraggedLabels[
          targetColumn
        ] = `${this.ind[row][column]}-${this.yrs[row][column]}-${this.reps[row][column]}`;
      } else {
        this.secondDraggedLabels[targetColumn] = `${this.ind[row][column]}-${this.yrs[row][column]}`;
      }
    }

    if (ev.target.id.includes('fVal')) {
      this.rows.map((r) => {
        if (r.id != null) {
          let index: number = this.rows.indexOf(r);
          if (this.fValues[index] == undefined) {
            this.fValues[index] = [];
          }
          if (this.values[index][column] != null) {
            this.fValues[index][targetColumn] = this.values[index][column];
          } else {
            this.fValues[index][targetColumn] = null;
          }
        }
      });
    }
    if (ev.target.id.includes('sVal')) {
      this.rows.map((r) => {
        if (r.id != null) {
          let index: number = this.rows.indexOf(r);
          if (this.sValues[index] == undefined) {
            this.sValues[index] = [];
          }
          if (this.values[index][column] != null) {
            this.sValues[index][targetColumn] = this.values[index][column];
          } else {
            this.sValues[index][targetColumn] = null;
          }
        }
      });
    }
    this.rows.map((r) => {
      if (r.id != null) {
        let index: number = this.rows.indexOf(r);
        if (this.fValues[index] != undefined && this.sValues[index] != undefined) {
          if (this.fValues[index][targetColumn] != null && this.sValues[index][targetColumn] != null) {
            if (this.selectedTypes[targetColumn] == 'ratio') {
              this.ratios[index][targetColumn] = this.sValues[index][targetColumn] / this.fValues[index][targetColumn];
            }
            if (this.selectedTypes[targetColumn] == 'difference') {
              this.diffs[index][targetColumn] = this.sValues[index][targetColumn] - this.fValues[index][targetColumn];
            }
            if (this.selectedTypes[targetColumn] == 'variation') {
              this.variations[index][targetColumn] =
                ((this.sValues[index][targetColumn] - this.fValues[index][targetColumn]) /
                  this.fValues[index][targetColumn]) *
                100;
            }
          } else {
            if (this.selectedTypes[targetColumn] == 'ratio') {
              this.ratios[index][targetColumn] = null;
            }
            if (this.selectedTypes[targetColumn] == 'difference') {
              this.diffs[index][targetColumn] = null;
            }
            if (this.selectedTypes[targetColumn] == 'variation') {
              this.variations[index][targetColumn] = null;
            }
          }
        }
      }
    });
  }

  onTypeChange(index) {
    if (this.getNbofIndicatorColumns() < 2) {
      this.types[1].disabled = true;
      this.types[2].disabled = true;
      this.types[3].disabled = true;
    } else {
      this.types[1].disabled = false;
      this.types[2].disabled = false;
      this.types[3].disabled = false;
    }
    for (let i = 0; i < this.rows.length; i += 1) {
      if (this.fValues[i] != undefined && this.sValues[i] != undefined) {
        if (this.fValues[i][index] != null && this.sValues[i][index] != null) {
          if (this.selectedTypes[index] == 'ratio') {
            this.ratios[i][index] = this.sValues[i][index] / this.fValues[i][index];
          }
          if (this.selectedTypes[index] == 'difference') {
            this.diffs[i][index] = this.sValues[i][index] - this.fValues[i][index];
          }
          if (this.selectedTypes[index] == 'variation') {
            this.variations[i][index] =
              ((this.sValues[i][index] - this.fValues[i][index]) / this.fValues[i][index]) * 100;
          }
        }
      }
    }
    for (let i = 0; i < this.rows.length; i += 1) {
      if (this.ratios[i] == undefined) {
        this.ratios[i] = [];
      }
      if (this.diffs[i] == undefined) {
        this.diffs[i] = [];
      }
      if (this.variations[i] == undefined) {
        this.variations[i] = [];
      }
    }
    for (let i = 0; i < this.rows.length; i += 1) {
      if (this.values[i] == undefined) {
        this.values[i] = [];
      }
    }
  }

  getCountryNode(id: number): number {
    let res: any;
    this.dbCountries.map((reg) => {
      if (reg.id == id) {
        res = reg;
      } else {
        if (reg.subRegions.length != 0) {
          reg.subRegions
            .filter((subReg) => subReg.id == id)
            .map((sr) => {
              res = sr;
            });
          reg.subRegions.map((subRegion) => {
            if (subRegion.id == id) {
              res = subRegion;
            } else {
              if (subRegion.countries.length != 0) {
                subRegion.countries.map((cntry) => {
                  if (cntry.id == id) {
                    res = cntry;
                  }
                });
              }
            }
          });
        }
      }
    });
    return res;
  }

  getSectorNode(id: number): any {
    let res: any;
    this.dbSectors.map((sect) => {
      if (sect.id == id) {
        res = sect;
      } else {
        if (sect.groupIdustries.length != 0) {
          sect.groupIdustries.map((grp) => {
            if (grp.id == id) {
              res = grp;
            } else {
              if (grp.industries.length != 0) {
                grp.industries.map((indus) => {
                  if (indus.id == id) {
                    res = indus;
                  } else {
                    if (indus.subIdustries.length != 0) {
                      indus.subIdustries.map((subIndus) => {
                        if (subIndus.id == id) {
                          res = subIndus;
                        }
                      });
                    }
                  }
                });
              }
            }
          });
        }
      }
    });
    return res;
  }

  getComparatorCompanies() {
    this.selectedTypes = [];
    this.financials = [];
    this.impactDatas = [];
    this.resultCompanies = [];
    this.lastFilterConfig = {};
    if (this.type == 'financial') {
      this.financials.push([]);
    } else {
      this.impactDatas.push([]);
    }
    this.rows = [];
    this.cols = [{ header: 'Company', field: '' }];
    let row: any = { value: '', type: '', id: null };
    row.type = this.checkedFinancialSectors.value.toLowerCase();
    this.rows.push(row);
    for (let i = 0; i < 3; i++) {
      let column: any = { header: null, field: '' };
      this.cols.push(column);
    }
    let analysis: FinancialAnalysis = new FinancialAnalysis();
    this.checkedCompanies.map((company) => {
      let id: number = +company.value;
      analysis.companies.push(id);
    });

    analysis.financialSector.push(this.checkedFinancialSectors.value);
    this.filterCountries.map((country) => {
      analysis.countries.push(country.id);
    });
    this.filterSectors.map((sector) => {
      analysis.sectors.push(sector.id);
    });
    this.checkedFunds.map((fund) => {
      let id: number = +fund.id;
      analysis.funds.push(id);
    });
    this.lastFilterConfig.companies = [...this.checkedCompanies];
    this.lastFilterConfig.funds = [...this.checkedFunds];
    this.lastFilterConfig.financialSector = this.checkedFinancialSectors.value;
    this.lastFilterConfig.countries = [...this.filterCountries];
    this.lastFilterConfig.sectors = [...this.filterSectors];
    if (this.type == 'financial') {
      this.comparatorService.getFinancialComparatorCompanies(analysis).subscribe((res) => {
        res.map((entry) => {
          let row: any = { value: '', type: '', id: '' };
          row.id = entry.company.id;
          row.value = entry.company.name;
          row.type = this.checkedFinancialSectors.value.toLowerCase();
          this.rows.push(row);
          this.resultCompanies.push(entry.company);
          this.financials.push(entry[this.checkedFinancialSectors.value.toLowerCase()]);
        });
        console.log(this.financials);
        for (let i = 0; i < this.rows.length; i += 1) {
          this.ind[i] = [];
          this.yrs[i] = [];
          this.reps[i] = [];
          this.values[i] = [];
        }
        this.selectedTypes[1] = 'indicator';
        this.selectedTypes[2] = 'indicator';
      });
    } else {
      this.comparatorService.getImpactDataComparatorCompanies(analysis).subscribe((res) => {
        console.log(res);
        res.map((entry) => {
          let row: any = { value: '', type: '', id: '' };
          row.id = entry.company.id;
          row.value = entry.company.name;
          row.type = this.checkedFinancialSectors.value.toLowerCase();
          this.rows.push(row);
          this.resultCompanies.push(entry.company);
          this.impactDatas.push(entry[this.checkedFinancialSectors.value.toLowerCase()]);
        });
        console.log(this.impactDatas);
        for (let i = 0; i < this.rows.length; i += 1) {
          this.ind[i] = [];
          this.yrs[i] = [];
          this.reps[i] = [];
          this.values[i] = [];
        }
        this.selectedTypes[1] = 'indicator';
        this.selectedTypes[2] = 'indicator';
      });
    }
    this.values = [];
    this.fValues = [];
    this.sValues = [];
    this.ind = [];
    this.yrs = [];
    this.reps = [];
    this.ratios = [];
    this.diffs = [];
    this.variations = [];
    this.initializeChartFielset();
    this.firstRowExpand = true;
  }

  reset() {
    this.filterCountries = [];
    this.filterSectors = [];
    this.checkedCompanies = [];
    this.checkedFinancialSectors = null;
    this.checkedFunds = [];
  }

  sectorIsSelected(): boolean {
    return isNil(this.checkedFinancialSectors);
  }

  onFinancialOptionChanged(row, column) {
    if (
      !isUndefined(this.yrs[row][column]) &&
      !isUndefined(this.reps[row][column]) &&
      !isUndefined(this.ind[row][column])
    ) {
      this.rows.map((r) => {
        if (r.id != null) {
          let financialExists: boolean = false;
          let rowIndex: number = this.rows.indexOf(r);
          this.financials[rowIndex]
            .filter(
              (financial) =>
                financial.year == this.yrs[row][column] && financial.financialType.value == this.reps[row][column],
            )
            .map((filteredFinancial) => {
              financialExists = true;
              this.values[rowIndex][column] = !isNil(filteredFinancial[this.ind[row][column]])
                ? filteredFinancial[this.ind[row][column]]
                : null;
            });
          if (!financialExists) {
            this.values[rowIndex][column] = null;
          }
        }
      });
    }
  }

  onImpactDataOptionChanged(row, column) {
    if (!isUndefined(this.yrs[row][column]) && !isUndefined(this.ind[row][column])) {
      this.rows.map((r) => {
        if (r.id != null) {
          let impactDataExists: boolean = false;
          let rowIndex: number = this.rows.indexOf(r);
          this.impactDatas[rowIndex]
            .filter((impact) => impact.year == this.yrs[row][column])
            .map((filteredFinancial) => {
              impactDataExists = true;
              this.values[rowIndex][column] = !isNil(filteredFinancial[this.ind[row][column]])
                ? filteredFinancial[this.ind[row][column]]
                : null;
            });
          if (!impactDataExists) {
            this.values[rowIndex][column] = null;
          }
        }
      });
    }
  }

  dropAxe(event) {
    event.preventDefault();
    if (event.target.id == 'AxeX') {
      if (this.type == 'financial') {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.XElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.XElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }-${this.reps[0][this.draggedColumn]}`;
        }
      } else {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.XElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.XElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }`;
        }
      }
      this.xDropped = true;
    } else {
      if (this.type == 'financial') {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.YElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.YElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }-${this.reps[0][this.draggedColumn]}`;
        }
      } else {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.YElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.YElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }`;
        }
      }
      this.yDropped = true;
    }

    if (event.target.id == 'AxeX') {
      this.xValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.xTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.xValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    } else {
      this.yValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.yTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.yValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    }
    let data: any[] = [];
    for (let i = 0; i < this.xValues.length; i++) {
      if (this.xValues[i] != null && this.yValues != null) {
        let point: any = [this.xValues[i], this.yValues[i]];
        data.push(point);
      }
    }
    this.chartOptions = {
      chart: {
        type: 'scatter',
        zoomType: 'xy',
      },
      title: {
        text: 'Selected indicators values distribution',
      },
      xAxis: {
        title: {
          enabled: true,
          text: this.xTitle,
        },
        startOnTick: true,
        endOnTick: true,
        showLastLabel: true,
      },
      yAxis: {
        title: {
          text: this.yTitle,
        },
      },
      legend: {
        layout: 'vertical',
        align: 'left',
        verticalAlign: 'top',
        x: 100,
        y: 70,
        floating: true,
        borderWidth: 1,
      },
      plotOptions: {
        scatter: {
          marker: {
            radius: 5,
            states: {
              hover: {
                enabled: true,
                lineColor: 'rgb(100,100,100)',
              },
            },
          },
          states: {
            hover: {
              marker: {
                enabled: false,
              },
            },
          },
          tooltip: {
            headerFormat: '<b>{series.name}</b><br>',
            pointFormat: '({point.x} , {point.y})',
          },
        },
      },
      series: [
        {
          name: 'Values',
          color: 'rgba(223, 83, 83, .5)',
          data,
        },
      ],
    };
    if (this.xDropped && this.yDropped) {
      this.showChart = true;
      this.dropBlock = false;
    }
  }

  initializeChartFielset() {
    this.xValues = [];
    this.yValues = [];
    this.xTitle = '';
    this.yTitle = '';
    this.chartOptions = {
      chart: {
        type: 'scatter',
        zoomType: 'xy',
      },
      title: {
        text: '',
      },
      xAxis: {
        title: {
          enabled: true,
          text: '',
        },
        startOnTick: true,
        endOnTick: true,
        showLastLabel: true,
      },
      yAxis: {
        title: {
          text: '',
        },
      },
      legend: {
        layout: 'vertical',
        align: 'left',
        verticalAlign: 'top',
        x: 100,
        y: 70,
        floating: true,
        borderWidth: 1,
      },
      plotOptions: {
        scatter: {
          marker: {
            radius: 5,
            states: {
              hover: {
                enabled: true,
                lineColor: 'rgb(100,100,100)',
              },
            },
          },
          states: {
            hover: {
              marker: {
                enabled: false,
              },
            },
          },
          tooltip: {
            headerFormat: '<b>{series.name}</b><br>',
            pointFormat: '{point.x} cm, {point.y} kg',
          },
        },
      },
      series: [],
    };
    this.showChart = false;
    this.dropBlock = true;
    this.xDropped = false;
    this.yDropped = false;
  }

  deleteColumn(index) {
    this.rows.map((r) => {
      if (r.id == null) {
        this.ind[0].splice(index, 1);
        this.yrs[0].splice(index, 1);
        this.reps[0].splice(index, 1);
      } else {
        let rowIndex: number = this.rows.indexOf(r);
        this.ind[rowIndex].splice(index, 1);
        this.values[rowIndex].splice(index, 1);
        if (this.ratios[rowIndex] != undefined) {
          this.ratios[rowIndex].splice(index, 1);
        }
        if (this.diffs[rowIndex] != undefined) {
          this.diffs[rowIndex].splice(index, 1);
        }
        if (this.variations[rowIndex] != undefined) {
          this.variations[rowIndex].splice(index, 1);
        }
        if (this.fValues[rowIndex] != undefined) {
          this.fValues[rowIndex].splice(index, 1);
        }
        if (this.sValues[rowIndex] != undefined) {
          this.sValues[rowIndex].splice(index, 1);
        }
        if (this.firstDraggedLabels[rowIndex] != undefined) {
          this.firstDraggedLabels.splice(index, 1);
        }
        if (this.secondDraggedLabels[rowIndex] != undefined) {
          this.secondDraggedLabels.splice(index, 1);
        }
      }
    });
    this.cols.splice(index, 1);
    this.selectedTypes.splice(index, 1);
  }

  dropChartAxe(event) {
    if (event.target.id == 'chartX') {
      this.xValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.xTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.xValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    } else {
      this.yValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.yTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.yValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    }
    let data: any[] = [];
    for (let i = 0; i < this.xValues.length; i++) {
      if (this.xValues[i] != null && this.yValues != null) {
        let point: any = [this.xValues[i], this.yValues[i]];
        data.push(point);
      }
    }
    this.chartOptions = {
      chart: {
        type: 'scatter',
        zoomType: 'xy',
      },
      title: {
        text: 'Selected indicators values distribution',
      },
      xAxis: {
        title: {
          enabled: true,
          text: this.xTitle,
        },
        startOnTick: true,
        endOnTick: true,
        showLastLabel: true,
      },
      yAxis: {
        title: {
          text: this.yTitle,
        },
      },
      legend: {
        layout: 'vertical',
        align: 'left',
        verticalAlign: 'top',
        x: 100,
        y: 70,
        floating: true,
        borderWidth: 1,
      },
      plotOptions: {
        scatter: {
          marker: {
            radius: 5,
            states: {
              hover: {
                enabled: true,
                lineColor: 'rgb(100,100,100)',
              },
            },
          },
          states: {
            hover: {
              marker: {
                enabled: false,
              },
            },
          },
          tooltip: {
            headerFormat: '<b>{series.name}</b><br>',
            pointFormat: '({point.x} , {point.y})',
          },
        },
      },
      series: [
        {
          name: 'Values',
          color: 'rgba(223, 83, 83, .5)',
          data,
        },
      ],
    };
    this.showChart = true;
  }

  saveConfiguration() {
    this.submitted = true;
    if (isNil(this.configName) || this.configName.length == 0) {
      return;
    }
    let config: ComparatorConfiguration = new ComparatorConfiguration();
    config.id = !isNil(this.config) ? this.config : null;
    config.name = this.configName;
    this.lastFilterConfig.companies.map((checkedCompany) => {
      this.dbCompanies.map((company) => {
        if (company.id == +checkedCompany.value) {
          config.companies.push(company);
        }
      });
    });
    config.filteredCompanies = [...this.resultCompanies];
    this.lastFilterConfig.funds.map((checkedFund) => {
      config.funds.push(checkedFund);
    });
    this.dbFinancialSectors
      .filter((sector) => sector.value.toLowerCase() == this.rows[0]['type'])
      .map((financialSector) => {
        config.financialSectors.push(financialSector);
      });
    this.lastFilterConfig.countries.map((country) => {
      config.countries.push(country.id);
    });
    this.lastFilterConfig.sectors.map((sector) => {
      config.sectorsGICS.push(sector.id);
    });
    this.cols.map((column) => {
      let index: number = this.cols.indexOf(column);
      if (index != 0) {
        let bloc: PortalComparatorBloc = new PortalComparatorBloc();
        if (this.selectedTypes[index] == 'indicator') {
          let indicatorBloc: IndicatorBloc = new IndicatorBloc();
          indicatorBloc.indicator = this.ind[0][index];
          indicatorBloc.year = this.yrs[0][index];
          if (this.type == 'financial') {
            indicatorBloc.quarter = this.reps[0][index];
          }
          bloc.operationBloc = null;
          bloc.indicatorBloc = indicatorBloc;
          config.financialComparisonParameters.push(bloc);
        } else {
          let operationBloc: OperationBloc = new OperationBloc();
          operationBloc.operation = this.selectedTypes[index];
          if (this.type == 'financial') {
            config.type = 'Financial';
            if (this.firstDraggedLabels[index] != undefined) {
              let flabel: string = this.firstDraggedLabels[index];
              let ffirstOcc: number = flabel.split('-', 1).join('-').length;
              let fsecondOcc: number = flabel.split('-', 2).join('-').length;
              let find = flabel.substring(0, ffirstOcc);
              let fyear = flabel.substring(ffirstOcc + 1, fsecondOcc);
              let freport = flabel.substring(fsecondOcc + 1, flabel.length);
              let firstIndBloc: IndicatorBloc = new IndicatorBloc();
              firstIndBloc.indicator = find;
              firstIndBloc.year = fyear;
              firstIndBloc.quarter = freport;
              operationBloc.firstBloc = firstIndBloc;
            } else {
              let firstIndBloc: IndicatorBloc = new IndicatorBloc();
              operationBloc.firstBloc = firstIndBloc;
            }
            if (this.secondDraggedLabels[index] != undefined) {
              let slabel: string = this.secondDraggedLabels[index];
              let sfirstOcc: number = slabel.split('-', 1).join('-').length;
              let ssecondOcc: number = slabel.split('-', 2).join('-').length;
              let sind = slabel.substring(0, sfirstOcc);
              let syear = slabel.substring(sfirstOcc + 1, ssecondOcc);
              let sreport = slabel.substring(ssecondOcc + 1, slabel.length);
              let secondIndBloc: IndicatorBloc = new IndicatorBloc();
              secondIndBloc.indicator = sind;
              secondIndBloc.year = syear;
              secondIndBloc.quarter = sreport;
              operationBloc.secondBloc = secondIndBloc;
            } else {
              let secondIndBloc: IndicatorBloc = new IndicatorBloc();
              operationBloc.secondBloc = secondIndBloc;
            }
          } else {
            config.type = 'ImpactData';
            if (this.firstDraggedLabels[index] != undefined) {
              let flabel: string = this.firstDraggedLabels[index];
              let ffirstOcc: number = flabel.split('-', 1).join('-').length;
              let find = flabel.substring(0, ffirstOcc);
              let fyear = flabel.substring(ffirstOcc + 1, flabel.length);
              let firstIndBloc: IndicatorBloc = new IndicatorBloc();
              firstIndBloc.indicator = find;
              firstIndBloc.year = fyear;
              operationBloc.firstBloc = firstIndBloc;
            }
            if (this.secondDraggedLabels[index] != undefined) {
              let slabel: string = this.secondDraggedLabels[index];
              let sfirstOcc: number = slabel.split('-', 1).join('-').length;
              let sind = slabel.substring(0, sfirstOcc);
              let syear = slabel.substring(sfirstOcc + 1, slabel.length);
              let secondIndBloc: IndicatorBloc = new IndicatorBloc();
              secondIndBloc.indicator = sind;
              secondIndBloc.year = syear;
              operationBloc.secondBloc = secondIndBloc;
            }
          }
          bloc.indicatorBloc = null;
          bloc.operationBloc = operationBloc;
          config.financialComparisonParameters.push(bloc);
        }
      }
    });
    if (this.xValues.length != 0 && this.yValues.length != 0) {
      config.xTitle = this.xTitle;
      config.yTitle = this.yTitle;
      config.xValues = [...this.xValues];
      config.yValues = [...this.yValues];
    }
    this.comparatorService.saveComparatorConfiguration(config).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        this.type == 'financial' ? 'Financial configuration saved' : 'Impact data configuration saved',
      );
      this.config = res.id;
      this.editedConfigurationName = config.name;
      this.dataChangeEvent.emit();
    });
    this.displayConfig = false;
    this.configName = '';
  }

  loadConfiguration(confId) {
    this.comparatorService.getFinancialComparatorConfigurationById(confId).subscribe(async (res) => {
      this.editedConfigurationName = res.name;
      res['companies'].map((company) => {
        company.value = company.id;
        this.checkedCompanies.push(company);
      });
      this.checkedFinancialSectors = { label: '', value: '' };
      this.checkedFinancialSectors.label = res['financialSectors'][0].value;
      this.checkedFinancialSectors.value = res['financialSectors'][0].value;
      this.checkedFunds = [...res['funds']];
      this.resultCompanies = [...res['filteredCompanies']];
      res['sectorsGICS'].map((sectId) => {
        let GICS: any = this.getSectorNode(sectId);
        this.filterSectors.push(GICS);
      });
      res['countries'].map((countryId) => {
        let country: any = this.getCountryNode(countryId);
        this.filterCountries.push(country);
      });
      this.filterSectors = [...this.filterSectors];
      this.filterCountries = [...this.filterCountries];
      this.lastFilterConfig.companies = [...this.checkedCompanies];
      this.lastFilterConfig.funds = [...this.checkedFunds];
      this.lastFilterConfig.financialSector = this.checkedFinancialSectors.value;
      this.lastFilterConfig.countries = [...this.filterCountries];
      this.lastFilterConfig.sectors = [...this.filterSectors];
      if (res['xTitle'] != null && res['yTitle'] != null) {
        if (res['xTitle'].lenght != 0 && res['yTitle'].lenght != 0) {
          let data: any[] = [];
          this.xValues = res['xValues'];
          this.yValues = res['yValues'];
          this.xTitle = res['xTitle'];
          this.yTitle = res['yTitle'];
          for (let i = 0; i < this.xValues.length; i++) {
            let point: any = [this.xValues[i], this.yValues[i]];
            data.push(point);
          }
          this.chartOptions = {
            chart: {
              type: 'scatter',
              zoomType: 'xy',
            },
            title: {
              text: 'Selected indicators values distribution',
            },
            xAxis: {
              title: {
                enabled: true,
                text: this.xTitle,
              },
              startOnTick: true,
              endOnTick: true,
              showLastLabel: true,
            },
            yAxis: {
              title: {
                text: this.yTitle,
              },
            },
            legend: {
              layout: 'vertical',
              align: 'left',
              verticalAlign: 'top',
              x: 100,
              y: 70,
              floating: true,
              borderWidth: 1,
            },
            plotOptions: {
              scatter: {
                marker: {
                  radius: 5,
                  states: {
                    hover: {
                      enabled: true,
                      lineColor: 'rgb(100,100,100)',
                    },
                  },
                },
                states: {
                  hover: {
                    marker: {
                      enabled: false,
                    },
                  },
                },
                tooltip: {
                  headerFormat: '<b>{series.name}</b><br>',
                  pointFormat: '({point.x} , {point.y})',
                },
              },
            },
            series: [
              {
                name: 'Values',
                color: 'rgba(223, 83, 83, .5)',
                data,
              },
            ],
          };
          this.showChart = true;
          this.dropBlock = false;
        }
      }
      let analysis: FinancialAnalysis = new FinancialAnalysis();
      res['companies'].map((company) => analysis.companies.push(company.id));
      analysis.countries = [...res['countries']];
      analysis.sectors = [...res['sectorsGICS']];
      res['funds'].map((fund) => analysis.funds.push(fund.id));
      analysis.financialSector.push(res['financialSectors'][0].value);
      if (this.type == 'financial') {
        await this.comparatorService
          .getFinancialComparatorCompanies(analysis)
          .toPromise()
          .then((results) => {
            results.map((entry) => {
              res['filteredCompanies']
                .filter((comp) => comp.id == entry.company.id)
                .map((filteredCompany) => {
                  filteredCompany.financials = [...entry[res['financialSectors'][0].value.toLowerCase()]];
                });
            });
          });
      } else {
        await this.comparatorService
          .getImpactDataComparatorCompanies(analysis)
          .toPromise()
          .then((results) => {
            results.map((entry) => {
              res['filteredCompanies']
                .filter((comp) => comp.id == entry.company.id)
                .map((filteredCompany) => {
                  filteredCompany.impactDatas = [...entry[res['financialSectors'][0].value.toLowerCase()]];
                });
            });
          });
      }

      if (res['financialComparisonParameters'].length != 0) {
        this.generateComparisonTable(res['financialComparisonParameters'], res['filteredCompanies']);
      }
    });
  }

  generateComparisonTable(comparisonParameters: PortalComparatorBloc[], companies) {
    this.cols = [{ header: 'Company', field: '' }];
    let row: any = { value: '', type: '', id: null };
    row.type = this.checkedFinancialSectors.value.toLowerCase();
    this.rows.push(row);
    companies.map((comp) => {
      let row: any = { value: '', type: '', id: '' };
      row.id = comp.id;
      row.value = comp.name;
      row.type = !isNil(comp.sector) ? comp.sector.toLowerCase() : null;
      this.rows.push(row);
      if (this.type == 'financial') {
        this.financials[this.rows.indexOf(row)] = comp.financials;
      } else {
        this.impactDatas[this.rows.indexOf(row)] = comp.impactDatas;
      }
    });
    for (let i = 0; i < this.rows.length; i += 1) {
      this.ind[i] = [];
      this.yrs[i] = [];
      this.reps[i] = [];
      this.values[i] = [];
      this.fValues[i] = [];
      this.sValues[i] = [];
      this.ratios[i] = [];
      this.diffs[i] = [];
      this.variations[i] = [];
    }
    let nbOfOperationBlocs: number = 0;
    comparisonParameters.map((bloc) => {
      let column: any = { header: null, field: '' };
      this.cols.push(column);
      let index: number = comparisonParameters.indexOf(bloc);
      if (bloc.indicatorBloc != null) {
        this.selectedTypes[index + 1] = 'indicator';
        this.ind[0][index + 1] = bloc.indicatorBloc.indicator;
        this.yrs[0][index + 1] = bloc.indicatorBloc.year;
        if (this.type == 'financial') {
          this.reps[0][index + 1] = bloc.indicatorBloc.quarter;
        }
        if (this.type == 'financial') {
          this.onFinancialOptionChanged(0, index + 1);
        } else {
          this.onImpactDataOptionChanged(0, index + 1);
        }
      }
      if (bloc.operationBloc != null) {
        this.selectedTypes[index + 1] = bloc.operationBloc.operation;
        this.cd.detectChanges();
        // setTimeout(() => {
        nbOfOperationBlocs = nbOfOperationBlocs + 1;
        this.setHtmlElement(index + 1, bloc.operationBloc, comparisonParameters.indexOf(bloc) + 1);
        // }, 100);
      }
    });
  }

  setHtmlElement(index: number, operationBloc: OperationBloc, nbOfOperationBlocs: number) {
    var firstDrops = document.getElementsByName('firstDrop');
    var secondDrops = document.getElementsByName('secondDrop');
    if (
      this.type == 'financial' &&
      !isNil(operationBloc.firstBloc.indicator) &&
      !isNil(operationBloc.firstBloc.year) &&
      !isNil(operationBloc.firstBloc.quarter)
    ) {
      let lastFirstIndex: number;
      let lastSecondIndex: number;
      for (let i = 0; i < firstDrops.length; i++) {
        if (firstDrops[i].id == `0fVal${nbOfOperationBlocs}`) {
          lastFirstIndex = i;
        }
      }
      firstDrops[
        lastFirstIndex
      ].innerHTML = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}-${operationBloc.firstBloc.quarter}`;
      for (let j = 0; j < secondDrops.length; j++) {
        if (secondDrops[j].id == `0sVal${nbOfOperationBlocs}`) {
          lastSecondIndex = j;
        }
      }
      secondDrops[
        lastSecondIndex
      ].innerHTML = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}-${operationBloc.secondBloc.quarter}`;
      this.firstDraggedLabels[
        index
      ] = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}-${operationBloc.firstBloc.quarter}`;
      this.secondDraggedLabels[
        index
      ] = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}-${operationBloc.secondBloc.quarter}`;
    }
    if (
      this.type == 'impactData' &&
      !isNil(operationBloc.firstBloc.indicator) &&
      !isNil(operationBloc.firstBloc.year)
    ) {
      let lastFirstIndex: number;
      let lastSecondIndex: number;
      for (let i = 0; i < firstDrops.length; i++) {
        if (firstDrops[i].id == `0fVal${nbOfOperationBlocs}`) {
          lastFirstIndex = i;
        }
      }
      firstDrops[lastFirstIndex].innerHTML = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}`;
      for (let j = 0; j < secondDrops.length; j++) {
        if (secondDrops[j].id == `0sVal${nbOfOperationBlocs}`) {
          lastSecondIndex = j;
        }
      }
      secondDrops[lastSecondIndex].innerHTML = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}`;
      this.firstDraggedLabels[index] = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}`;
      this.secondDraggedLabels[index] = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}`;
    }

    this.rows.map(async (r) => {
      if (r.id != null) {
        let rowIndex: number = this.rows.indexOf(r);
        if (this.fValues[rowIndex] == undefined) {
          this.fValues[rowIndex] = [];
        }
        let y1: number;
        let y2: number;
        if (!isNil(operationBloc.firstBloc.year)) {
          y1 = Number(operationBloc.firstBloc.year.match(/\d+$/));
        }
        if (!isNil(operationBloc.secondBloc.year)) {
          y2 = Number(operationBloc.secondBloc.year.match(/\d+$/));
        }
        if (
          this.type == 'financial' &&
          !isNil(operationBloc.firstBloc.indicator) &&
          !isNil(operationBloc.firstBloc.year) &&
          !isNil(operationBloc.firstBloc.quarter)
        ) {
          let financialExists: boolean = false;
          this.financials[rowIndex]
            .filter(
              (financial) => financial.year == y1 && financial.financialType.value == operationBloc.firstBloc.quarter,
            )
            .map((filteredFinancial) => {
              financialExists = true;
              this.fValues[rowIndex][index] = !isNil(filteredFinancial[operationBloc.firstBloc.indicator])
                ? filteredFinancial[operationBloc.firstBloc.indicator]
                : null;
            });
          if (!financialExists) {
            this.fValues[rowIndex][index] = null;
          }
          financialExists = false;
          this.financials[rowIndex]
            .filter(
              (financial) => financial.year == y2 && financial.financialType.value == operationBloc.secondBloc.quarter,
            )
            .map((filteredFinancial) => {
              financialExists = true;
              this.sValues[rowIndex][index] = !isNil(filteredFinancial[operationBloc.secondBloc.indicator])
                ? filteredFinancial[operationBloc.secondBloc.indicator]
                : null;
            });
          if (!financialExists) {
            this.sValues[rowIndex][index] = null;
          }
        }
        if (
          this.type == 'impactData' &&
          !isNil(operationBloc.firstBloc.indicator) &&
          !isNil(operationBloc.firstBloc.year)
        ) {
          let impactExists: boolean = false;
          this.impactDatas[rowIndex]
            .filter((impact) => impact.year == y1)
            .map((filteredImpact) => {
              impactExists = true;
              this.fValues[rowIndex][index] = !isNil(filteredImpact[operationBloc.firstBloc.indicator])
                ? filteredImpact[operationBloc.firstBloc.indicator]
                : null;
            });
          if (!impactExists) {
            this.fValues[rowIndex][index] = null;
          }
          impactExists = false;
          this.impactDatas[rowIndex]
            .filter((impact) => impact.year == y2)
            .map((filteredImpact) => {
              impactExists = true;
              this.sValues[rowIndex][index] = !isNil(filteredImpact[operationBloc.secondBloc.indicator])
                ? filteredImpact[operationBloc.secondBloc.indicator]
                : null;
            });
          if (!impactExists) {
            this.sValues[rowIndex][index] = null;
          }
        }
        this.calculateColumnOperationValues(index);
      }
    });
  }

  calculateColumnOperationValues(index) {
    this.rows.map((row) => {
      if (row.id != null) {
        let rowIndex: number = this.rows.indexOf(row);
        if (this.fValues[rowIndex] != undefined && this.sValues[rowIndex] != undefined) {
          if (this.fValues[rowIndex][index] != null && this.sValues[rowIndex][index] != null) {
            if (this.selectedTypes[index] == 'ratio') {
              this.ratios[rowIndex][index] = this.sValues[rowIndex][index] / this.fValues[rowIndex][index];
            }
            if (this.selectedTypes[index] == 'difference') {
              this.diffs[rowIndex][index] = this.sValues[rowIndex][index] - this.fValues[rowIndex][index];
            }
            if (this.selectedTypes[index] == 'variation') {
              this.variations[rowIndex][index] =
                ((this.sValues[rowIndex][index] - this.fValues[rowIndex][index]) / this.fValues[rowIndex][index]) * 100;
            }
          } else {
            if (this.selectedTypes[index] == 'ratio') {
              this.ratios[rowIndex][index] = null;
            }
            if (this.selectedTypes[index] == 'difference') {
              this.diffs[rowIndex][index] = null;
            }
            if (this.selectedTypes[index] == 'variation') {
              this.variations[rowIndex][index] = null;
            }
          }
        }
      }
    });
  }

  displayConfigDialog() {
    this.configName = !isNil(this.config) ? this.editedConfigurationName : '';
    this.displayConfig = true;
  }
}
