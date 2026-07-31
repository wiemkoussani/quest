import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import {
  AiReportingService,
  BackendOutlineDto,
  BackendOutlineResponse,
  MarkTemplateResponse,
  SavedReport,
} from '../../services/ai-reporting.service';

export type ReportingPhase = 1 | 2 | 3 | 4;

export interface OutlineSubsection {
  id: string;
  title: string;
}

export interface OutlineSection {
  id: string;
  title: string;
  agentName?: string;
  focus?: string;
  subsections: OutlineSubsection[];
}

export interface ReportDraft {
  prompt: string;
  reportTitle: string | null;
  detectedType: string | null;
  outline: OutlineSection[];
  templateId: string | null;
  generatedSections: unknown[];
  uploadedTemplate: File | null;
}

export type ChatRole = 'user' | 'assistant';

export interface ChatBubble {
  id: string;
  role: ChatRole;
  text: string;
  suggestions?: string[];
}

function uid(): string {
  return Math.random().toString(36).slice(2, 10);
}

function mapBackendOutline(dto: BackendOutlineDto): OutlineSection[] {
  return (dto.sections || []).map((s) => ({
    id: uid(),
    title: s.title,
    agentName: s.agentName,
    focus: s.focus,
    subsections: (s.subsections || []).map((title) => ({ id: uid(), title })),
  }));
}


@Injectable()
export class ReportingStateService {
  private readonly _phase = new BehaviorSubject<ReportingPhase>(1);
  readonly phase$: Observable<ReportingPhase> = this._phase.asObservable();

  private readonly _outline = new BehaviorSubject<OutlineSection[]>([]);
  readonly outline$: Observable<OutlineSection[]> = this._outline.asObservable();

  private readonly _generating = new BehaviorSubject<boolean>(false);
  readonly generating$: Observable<boolean> = this._generating.asObservable();

  private readonly _chat = new BehaviorSubject<ChatBubble[]>([]);
  readonly chat$: Observable<ChatBubble[]> = this._chat.asObservable();

  private _markResult: MarkTemplateResponse | null = null;

  // A saved report reopened from history: its html is shown directly in the Generate phase (no
  // regeneration), and its id lets a subsequent Save overwrite the same record.
  private _loadedReportHtml: string | null = null;
  private _openedReportId: number | null = null;

  /**
   * Template-fill sub-view within the Generate phase: false = mark review, true = filled result.
   * Lets "Previous" step filled → marks within the phase before leaving the flow, and keeps the
   * template-fill flow separate from the from-scratch step ladder.
   */
  private readonly _templateFilledView = new BehaviorSubject<boolean>(false);
  readonly templateFilledView$: Observable<boolean> = this._templateFilledView.asObservable();

  private readonly _draft: ReportDraft = {
    prompt: '',
    reportTitle: null,
    detectedType: null,
    outline: [],
    templateId: null,
    generatedSections: [],
    uploadedTemplate: null,
  };

  constructor(private readonly api: AiReportingService) {}

  get phase(): ReportingPhase {
    return this._phase.value;
  }

  get draft(): ReportDraft {
    return this._draft;
  }

  get isTemplateMode(): boolean {
    return this._draft.uploadedTemplate !== null;
  }

  /** Html of a report reopened from history, or null when generating a fresh report. */
  get loadedReportHtml(): string | null {
    return this._loadedReportHtml;
  }

  /** Id of the currently-open saved report (from history or after auto-save), or null. */
  get openedReportId(): number | null {
    return this._openedReportId;
  }

  setOpenedReportId(id: number | null): void {
    this._openedReportId = id;
  }

  /** Reopen a saved report from history in the Generate phase for editing + re-export. */
  openSavedReport(report: SavedReport): void {
    this._draft.uploadedTemplate = null; // from-scratch view, never template-fill
    this._draft.reportTitle = report.title;
    this._draft.templateId = report.templateId;
    this._draft.prompt = report.subject || '';
    this._loadedReportHtml = report.html;
    this._openedReportId = report.id;
    this.resetChat();
  }

  private clearLoadedReport(): void {
    this._loadedReportHtml = null;
    this._openedReportId = null;
  }

  goToPhase(p: ReportingPhase): void {
    this._phase.next(p);
  }

  resetChat(): void {
    this._chat.next([]);
  }

  private pushBubble(bubble: ChatBubble): void {
    this._chat.next([...this._chat.value, bubble]);
  }

  submitPrompt(text: string): void {
    if (this._generating.value) return;
    this._draft.prompt = text;
    this._draft.uploadedTemplate = null;
    this.clearLoadedReport();

    this.pushBubble({ id: uid(), role: 'user', text });
    this._generating.next(true);

    this.api.generateOutline(text).subscribe({
      next: (resp: BackendOutlineResponse) => {
        this._generating.next(false);

        const dto: BackendOutlineDto | null = resp.outline;
        if (resp.kind === 'OUTLINE' && dto) {
          this._draft.reportTitle = dto.title;
          const sections = mapBackendOutline(dto);
          this._draft.outline = sections;
          this._outline.next(sections);
          this.goToPhase(2);
          return;
        }

        this.pushBubble({
          id: uid(),
          role: 'assistant',
          text: resp.message || 'I couldn\'t process that request. Please try rephrasing.',
          suggestions: resp.suggestions || [],
        });
      },
      error: (err) => {
        console.error('Outline generation failed', err);
        this._generating.next(false);
        this.pushBubble({
          id: uid(),
          role: 'assistant',
          text:
            err?.error?.message
              || 'Something went wrong on my side while preparing the outline. Please try again in a moment.',
          suggestions: [],
        });
      },
    });
  }

  /** Phase 1 of template mode — upload an unmarked template; the system marks it for review. */
  submitPromptWithTemplate(text: string, file: File): void {
    if (this._generating.value) return;
    this._draft.prompt = text;
    this._draft.uploadedTemplate = file;
    this._markResult = null;
    this._templateFilledView.next(false);
    this.clearLoadedReport();

    this.pushBubble({ id: uid(), role: 'user', text: `${text} [${file.name}]` });
    this._generating.next(true);

    this.api.markTemplate(file, text).subscribe({
      next: (resp: MarkTemplateResponse) => {
        this._generating.next(false);

        if (resp.kind === 'MARKED') {
          this._markResult = resp;
          this.goToPhase(4);
          return;
        }

        this.pushBubble({
          id: uid(),
          role: 'assistant',
          text: resp.message || 'I couldn\'t mark that template. Please try a different file.',
          suggestions: [],
        });
      },
      error: (err) => {
        console.error('Template marking failed', err);
        this._generating.next(false);
        this.pushBubble({
          id: uid(),
          role: 'assistant',
          text:
            err?.error?.message
              || 'Something went wrong while marking the template. Please try again.',
          suggestions: [],
        });
      },
    });
  }

  get markResult(): MarkTemplateResponse | null {
    return this._markResult;
  }

  get templateFilledView(): boolean {
    return this._templateFilledView.value;
  }

  setTemplateFilledView(filled: boolean): void {
    this._templateFilledView.next(filled);
  }

  private commitOutline(outline: OutlineSection[]): void {
    this._draft.outline = outline;
    this._outline.next(outline);
  }

  addSection(): void {
    const next = [
      ...this._outline.value,
      {
        id: uid(),
        title: `Section ${this._outline.value.length + 1}`,
        subsections: [],
      },
    ];
    this.commitOutline(next);
  }

  removeSection(sectionId: string): void {
    this.commitOutline(this._outline.value.filter((s) => s.id !== sectionId));
  }

  renameSection(sectionId: string, title: string): void {
    this.commitOutline(
      this._outline.value.map((s) => (s.id === sectionId ? { ...s, title } : s)),
    );
  }

  moveSection(fromIndex: number, toIndex: number): void {
    const list = [...this._outline.value];
    const [moved] = list.splice(fromIndex, 1);
    list.splice(toIndex, 0, moved);
    this.commitOutline(list);
  }

  addSubsection(sectionId: string): void {
    this.commitOutline(
      this._outline.value.map((s) =>
        s.id === sectionId
          ? {
              ...s,
              subsections: [
                ...s.subsections,
                { id: uid(), title: `subsection ${s.subsections.length + 1}` },
              ],
            }
          : s,
      ),
    );
  }

  removeSubsection(sectionId: string, subsectionId: string): void {
    this.commitOutline(
      this._outline.value.map((s) =>
        s.id === sectionId
          ? { ...s, subsections: s.subsections.filter((sub) => sub.id !== subsectionId) }
          : s,
      ),
    );
  }

  renameSubsection(sectionId: string, subsectionId: string, title: string): void {
    this.commitOutline(
      this._outline.value.map((s) =>
        s.id === sectionId
          ? {
              ...s,
              subsections: s.subsections.map((sub) =>
                sub.id === subsectionId ? { ...sub, title } : sub,
              ),
            }
          : s,
      ),
    );
  }

  moveSubsection(sectionId: string, fromIndex: number, toIndex: number): void {
    this.commitOutline(
      this._outline.value.map((s) => {
        if (s.id !== sectionId) return s;
        const list = [...s.subsections];
        const [moved] = list.splice(fromIndex, 1);
        list.splice(toIndex, 0, moved);
        return { ...s, subsections: list };
      }),
    );
  }

  submitOutline(): void {
    // Template mode skips the visual template picker (phase 3) — go straight to fill
    this.goToPhase(this.isTemplateMode ? 4 : 3);
  }

  setTemplate(templateId: string): void {
    this._draft.templateId = templateId;
  }

  editOutlineViaChat(text: string): void {
    if (this._generating.value) return;

    this.pushBubble({ id: uid(), role: 'user', text });
    this._generating.next(true);

    // Build current outline DTO to send as context
    const currentOutlineDto: BackendOutlineDto = {
      title: this._draft.reportTitle || 'Report',
      sections: this._draft.outline.map((s) => ({
        title: s.title,
        agentName: s.agentName || '',
        focus: s.focus || '',
        subsections: s.subsections.map((sub) => sub.title),
      })),
    };

    this.api.editOutline(text, currentOutlineDto).subscribe({
      next: (resp: BackendOutlineResponse) => {
        this._generating.next(false);

        const dto: BackendOutlineDto | null = resp.outline;
        if (resp.kind === 'OUTLINE' && dto) {
          const sections = mapBackendOutline(dto);
          this._draft.outline = sections;
          this._outline.next(sections);

          // Send confirmation message to user
          this.pushBubble({
            id: uid(),
            role: 'assistant',
            text: 'Done! I\'ve updated the outline based on your suggestions. You can see the changes on the right.',
            suggestions: [],
          });
          return;
        }

        // MESSAGE — push assistant bubble, keep current outline unchanged.
        this.pushBubble({
          id: uid(),
          role: 'assistant',
          text: resp.message || 'I couldn\'t process that request. Please try rephrasing.',
          suggestions: resp.suggestions || [],
        });
      },
      error: (err) => {
        console.error('Outline editing failed', err);
        this._generating.next(false);
        this.pushBubble({
          id: uid(),
          role: 'assistant',
          text:
            err?.error?.message
              || 'Something went wrong while updating the outline. Please try again in a moment.',
          suggestions: [],
        });
      },
    });
  }
}
