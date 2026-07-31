export class ChartConfiguration {
    title: string;
    seriesName: string;
    withDrilldown: boolean;
    drillDownName: string;
    drillDownLevels: number;
    firstAxeTitle: string;
    secondAxeTitle: string;


    constructor(title?: string, seriesName?: string, withDrilldown?: boolean, drillDownName?: string, drillDownLevels?: number) {
        this.title = title;
        this.seriesName = seriesName;
        this.withDrilldown = withDrilldown;
        this.drillDownName = drillDownName;
        this.drillDownLevels = drillDownLevels;
    }

    public static getNoDrilldownConfiguration(title: string, seriesName: string): ChartConfiguration {
        return new ChartConfiguration(title, seriesName, false, null, 0);
    }

    public static getBarSplineConfiguration(title: string, firstAxeTitle: string, secondAxeTitle: string): ChartConfiguration {
        let config: ChartConfiguration = new ChartConfiguration(title, null, true, null);
        config.firstAxeTitle = firstAxeTitle;
        config.secondAxeTitle = secondAxeTitle;
        return config;
    }

    public static getGroupedBarChartConfiguration(title: string, seriesNames: string[]): any {
        return {
            title: title,
            seriesNames: seriesNames,
        };
    }
}

