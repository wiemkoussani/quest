export class ChartConfig {
  series: any[];
  drilldowns: any[];
  width: number;
  height: number;
  legend: any;
  title: string;

  constructor(series: any[], drilldowns: any[], width?: number, height?: number, legend?: any, title?: string) {
    this.series = series;
    this.drilldowns = drilldowns;
    this.width = width;
    this.height = height;
    this.legend = legend;
    this.title = title;
  }
}
