import { Component, OnInit } from '@angular/core';
import Highcharts from 'highcharts';
import { FilterService, SelectItemGroup } from 'primeng/api';
import { AiChartService } from '../../services/ai-chart.service';
import { HttpErrorResponse } from '@angular/common/http';
import { ChartGenerationResponse } from '../../models/ChartGenerationResponse';
import { ChartExplanation } from '../../models/ChartExplanation';

/**
 * Component responsible for generating and displaying charts based on user queries.
 * Integrates with AI service to retrieve company metrics and generate Highcharts charts.
 */
@Component({
  selector: 'app-chart-section',
  templateUrl: './chart-section.component.html',
  styleUrl: './chart-section.component.css',
})
export class ChartSectionComponent implements OnInit {
  /** User input query for generating charts */
  userQuery: string = '';

  /** Placeholder text for the query input */
  placeholder: string = "Try 'sales over time', 'market share', etc.'";

  /** Filtered list of suggested questions */
  filteredGroups: SelectItemGroup[] = [];

  /** Predefined suggestions for queries, grouped by category */
  suggestedQuestions: SelectItemGroup[] = [];

  /** Indicates if a chart is currently being generated */
  isGenerating: boolean = false;

  /** Reference value for chart, can be used to track generation */
  reference: number;

  /** Time taken to generate the chart (ms) */
  generationDuration: number | null = null;

  /** Highcharts library reference */
  highcharts: typeof Highcharts = Highcharts;

  /** Default chart options, shown while loading */
  chartOptions: Highcharts.Options = {
    title: { text: 'Loading chart...' },
    series: [{ type: 'line', data: [] }],
  };

  /** Toggle for custom chart mode */
  checked: boolean = false;

  /** Stores chart options returned from AI service */
  options!: Highcharts.Options;

  /** Stores text from speech-to-text transcript */
  spokenText = '';

  /** Stores error messages to display to the user */
  errorMessage = '';

  standardChart: Highcharts.Options = {
    chart: {
      type: 'column',
      backgroundColor: '#f9fafb',
      spacing: [50, 30, 50, 30],
    },

    title: {
      text: 'Oops… no chart to show',
      style: {
        fontSize: '20px',
        fontWeight: '600',
        color: '#374151',
      },
    },

    subtitle: {
      text: 'We couldn’t generate a chart from the provided data.',
      style: {
        fontSize: '14px',
        color: '#6b7280',
      },
    },

    xAxis: {
      categories: [],
      visible: false,
    },

    yAxis: {
      visible: false,
    },

    tooltip: { enabled: false },
    legend: { enabled: false },

    series: [
      {
        name: 'Empty',
        type: 'column',
        data: [],
      },
    ],

    plotOptions: {
      series: {
        animation: false,
        enableMouseTracking: false,
        dataLabels: { enabled: false },
      },
    },

    credits: { enabled: false },

    responsive: {
      rules: [
        {
          condition: { maxWidth: 500 },
          chartOptions: {
            title: {
              style: { fontSize: '16px' },
            },
          },
        },
      ],
    },
  };

  chartExplanation?: ChartExplanation;

  showExplanation = false;
  constructor(private filterService: FilterService, private aiChartService: AiChartService) {}

  /**
   * Initializes the component and sets up suggested questions for the user.
   */
  ngOnInit() {
    this.suggestedQuestions = [
      {
        label: 'Suggestions',
        items: [
          {
            label: 'Show the trend of Chiffre d’affaires for 4Q.2025.RE',
            value: 'Show the trend of Chiffre d’affaires for 4Q.2025.RE',
          },
          {
            label: 'Compare EBITDA vs Résultat net for 4Q.2025.RE',
            value: 'Compare EBITDA vs Résultat net for 4Q.2025.RE',
          },
          {
            label: 'Display the composition of Compte de résultat metrics for 4Q.2025.RE',
            value: 'Display the composition of Compte de résultat metrics for 4Q.2025.RE',
          },
          {
            label: 'Visualize the distribution of Total Actif by asset type',
            value: 'Visualize the distribution of Total Actif by asset type',
          },
          {
            label: 'Compare Immobilisations nettes, Stocks, and Créances Clients',
            value: 'Compare Immobilisations nettes, Stocks, and Créances Clients',
          },
          {
            label: 'Show the proportion of Dettes fournisseurs relative to Total dettes',
            value: 'Show the proportion of Dettes fournisseurs relative to Total dettes',
          },
          {
            label: 'Compare Total Actif vs Total Passif for 4Q.2025.RE',
            value: 'Compare Total Actif vs Total Passif for 4Q.2025.RE',
          },
          {
            label: 'Highlight key income metrics: Chiffre d’affaires, EBITDA, Résultat net',
            value: 'Highlight key income metrics: Chiffre d’affaires, EBITDA, Résultat net',
          },
        ],
      },
    ];
  }

  /**
   * Filters the suggested questions based on user input.
   * @param event Input event from the query text area
   */
  filterGroupedCity(event: Event): void {
    const query = (event.target as HTMLTextAreaElement).value.toLowerCase();

    this.filteredGroups = this.suggestedQuestions
      .map((group) => {
        const filteredItems = group.items.filter((item) => item.label.toLowerCase().includes(query));
        return filteredItems.length ? { label: group.label, items: filteredItems } : null;
      })
      .filter((group) => group !== null) as any[];
  }

  /**
   * Handles selection of a suggestion and updates the user query.
   * @param value Selected suggestion value
   */
  selectSuggestion(value: string) {
    this.userQuery = value;
    this.filteredGroups = [];
  }

  /**
   * Generates a chart based on the user query.
   * If 'checked' is true, customizes an existing chart; otherwise, generates from metrics.
   * Handles errors including AI service downtime (503) and invalid user queries.
   */
  generateChart() {
    this.isGenerating = true;
    this.errorMessage = '';
    if (this.checked && this.options) {
      // Customize existing chart
      this.aiChartService.customizeChart(this.options, this.userQuery).subscribe({
        next: (res: any) => this.renderChart(res.data),
        error: (err) => this.handleError(err, true),
        complete: () => {
          this.isGenerating = false;
        },
      });
    } else {
      // Generate chart from company metrics
      this.aiChartService.getChartFromCompanyMetrics(this.userQuery).subscribe({
        next: (res: any) => {
          this.options = res.data.chart;
          this.isGenerating = false;
          this.renderChart(res.data.chart);
          this.chartExplanation = res.data.explanation;
        },
        error: (err) => this.handleError(err, false),
        complete: () => {
          this.isGenerating = false;
        },
      });
    }
  }

  /**
   * Handles errors occurring during chart generation or customization.
   * Updates the `errorMessage` for the user and stops the chart generation process.
   *
   * - If the error status is 503, it indicates that the AI service is temporarily unavailable.
   * - Otherwise, it is assumed to be a user query issue (invalid company name or unclear request).
   *
   * @param err The HttpErrorResponse returned from the AI chart service.
   * @param isCustom Optional flag indicating whether the error occurred during custom chart customization. Defaults to false.
   */
  private handleError = (err: HttpErrorResponse, isCustom: boolean = false) => {
    this.options = this.standardChart;
    this.isGenerating = false; // hide loader first
    this.renderChart(this.standardChart); // now chart renders visible
    this.isGenerating = false;
    console.error(isCustom ? 'Customization failed' : 'Chart generation failed', err?.error);

    if (err?.error?.status === 503) {
      this.errorMessage = 'Oops! The AI service is temporarily unavailable. Please try again in a few moments.';
    } else {
      this.errorMessage = isCustom
        ? 'Could not customize chart. Please check clarify your query.'
        : 'Could not generate chart. Please check your company name or clarify your query.';
      // if (!isCustom) this.clearChart();
    }
  };

  /**
   * Clears the currently rendered chart from the container and resets chart options.
   * This is useful when generating a new chart or after an error occurs.
   */
  private clearChart(): void {
    this.options = null;
    const container = document.getElementById('container');
    if (container) container.innerHTML = '';
  }

  /**
   * Renders a Highcharts chart in the container element using the provided chart data.
   * Ensures that chart configuration is properly initialized and styled mode is disabled.
   *
   * @param chartData The Highcharts.Options object containing the chart configuration and series data.
   */
  private renderChart(chartData: Highcharts.Options): void {
    chartData.chart ??= {};
    chartData.chart.styledMode = false;
    Highcharts.chart('container', chartData);
  }

  /**
   * Handles toggle changes for custom chart mode.
   * @param event Event emitted by the toggle switch
   */
  onToggleChange(event: any) {
    if (!this.checked && this.options) {
      Highcharts.chart('container', this.options);
    }
  }

  /**
   * Updates the user query from speech-to-text input.
   * @param text Spoken text to set as query
   */
  handleTranscript(text: string) {
    this.spokenText = text;
    this.userQuery = text;
  }

  toggleExplanation() {
    this.showExplanation = !this.showExplanation;
  }
}
