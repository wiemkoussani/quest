export interface ReportTemplate {
  id: string;
  name: string;
  description: string;
  previewImage: string;
  primaryColor: string;
  accentColor: string;
  backgroundColor: string;
  textColor: string;
  headingFont: string;
  bodyFont: string;
  layoutStyle: 'dense' | 'spacious' | 'compact';
}

export const REPORT_TEMPLATES: ReportTemplate[] = [
  {
    id: 'corporate',
    name: 'Corporate Professional',
    description: 'Traditional blue/white design with formal sections',
    previewImage: '/assets/templates/corporate-preview.png',
    primaryColor: '#2C3E50',
    accentColor: '#3498DB',
    backgroundColor: '#FFFFFF',
    textColor: '#2C3E50',
    headingFont: "'Georgia', serif",
    bodyFont: "'Segoe UI', sans-serif",
    layoutStyle: 'spacious',
  },
  {
    id: 'modern',
    name: 'Modern Minimal',
    description: 'Clean sans-serif, spacious layout with accent colors',
    previewImage: '/assets/templates/modern-preview.png',
    primaryColor: '#FFFFFF',
    accentColor: '#FF6B6B',
    backgroundColor: '#F8F9FA',
    textColor: '#333333',
    headingFont: "'Inter', sans-serif",
    bodyFont: "'Inter', sans-serif",
    layoutStyle: 'spacious',
  },
  {
    id: 'executive',
    name: 'Executive Brief',
    description: 'Condensed format with key metrics highlighted',
    previewImage: '/assets/templates/executive-preview.png',
    primaryColor: '#1A3B5C',
    accentColor: '#F39C12',
    backgroundColor: '#F5F5F5',
    textColor: '#1A3B5C',
    headingFont: "'Montserrat', sans-serif",
    bodyFont: "'Open Sans', sans-serif",
    layoutStyle: 'compact',
  },
  {
    id: 'data-focused',
    name: 'Data-Focused',
    description: 'Charts and visuals prominent, infographic style',
    previewImage: '/assets/templates/data-focused-preview.png',
    primaryColor: '#2E86AB',
    accentColor: '#A23B72',
    backgroundColor: '#FFFFFF',
    textColor: '#2E86AB',
    headingFont: "'Poppins', sans-serif",
    bodyFont: "'Roboto', sans-serif",
    layoutStyle: 'dense',
  },
  {
    id: 'pe-classic',
    name: 'PE Classic',
    description: 'Dark header with gold accents, formal data presentation',
    previewImage: '/assets/templates/pe-classic-preview.png',
    primaryColor: '#1C1C1C',
    accentColor: '#D4AF37',
    backgroundColor: '#FFFFFF',
    textColor: '#1C1C1C',
    headingFont: "'Times New Roman', serif",
    bodyFont: "'Calibri', sans-serif",
    layoutStyle: 'spacious',
  },
];
