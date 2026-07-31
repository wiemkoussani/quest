export type SectionType =
  | { type: 'heading_main'; text: string }
  | { type: 'heading_section'; text: string }
  | { type: 'heading_sub'; text: string }
  | { type: 'paragraph'; text: string }
  | { type: 'keyvalue'; label: string; value: string }
  | { type: 'bullets'; items: string[] }
  | { type: 'table'; headers: string[]; rows: string[][] }
  | { type: 'chart'; chartType: 'bar' | 'line' | 'doughnut'; chartTitle: string; labels: string[]; values: number[] }
  | { type: 'diagram'; diagramTitle?: string; diagramType: string; mermaidDefinition: string }
  | { type: 'raw_html'; html: string }
  | { type: 'no_results'; explanation: string; suggestion: string }
  | { type: 'error'; explanation: string; suggestion: string };

export interface FormattedContent {
  sections: SectionType[];
  suggestions?: string[];
}
