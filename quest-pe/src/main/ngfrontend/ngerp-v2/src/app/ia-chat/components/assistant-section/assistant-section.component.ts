import { ChangeDetectorRef, Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { AiConversationService } from '../../services/ai-conversation.service';
import { DocumentUploadService } from '../../services/document-upload.service';
import { DocumentsService } from '../../../documents/services/documents.service';
import { DocumentLinkedToEnum, NotificationStatusEnum } from 'models-lib';
import { DocumentsFilter } from '../../../documents/models/documentsFilter';
import { TranslateService } from '@ngx-translate/core';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { MessageDto } from '../../models/MessageDto';
import { AIConversation } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/chatbot/ai-conversation';
import mermaid from 'mermaid';
import 'prismjs/components/prism-csharp.min';
import 'prismjs/components/prism-css.min';
import 'prismjs/plugins/line-numbers/prism-line-numbers';
import 'prismjs/plugins/line-highlight/prism-line-highlight';
import 'prismjs/plugins/command-line/prism-command-line';
import jsPDF from 'jspdf';
import html2canvas from 'html2canvas';
import * as XLSX from 'xlsx-js-style';
import { FormattedContent } from '../../models/FormattedContent';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

@Component({
  selector: 'app-assistant-section',
  templateUrl: './assistant-section.component.html',
  styleUrl: './assistant-section.component.css',
})
export class AssistantSectionComponent implements OnInit {

  /* ================================
   * View References
   * ================================ */
  @ViewChild('chatHistory') chatHistory!: ElementRef<HTMLDivElement>;
  @ViewChild('allConversations') allConversations!: ElementRef<HTMLDivElement>;
  @ViewChild('editableDiv') editableDiv!: ElementRef<HTMLDivElement>;
  @ViewChild('localFileInput') localFileInput!: ElementRef<HTMLInputElement>;

  /* ================================
   * Conversation State
   * ================================ */
  userInput: string = '';
  protected firstUserInput: string = '';
  messages: MessageDto[] = [];
  protected conversations: AIConversation[] = [];
  protected selectedConversation: AIConversation | null = null;
  protected selectedConversationId: number | null = null;
  protected editedName: string = '';
  isResponding: boolean = false;
  copyButtonVisible: boolean[] = [];
  downloadMenuVisible: boolean[] = [];
  editingIndex: number = -1;
  editingContent: string = '';

  /* ================================
   * Local File Upload — "+" icon
   * Pending file shown as chip inside input (ChatGPT-style)
   * ================================ */
  pendingUploadedFile: { id: number; name: string } | null = null;
  isUploading: boolean = false;

  /* ================================
   * Document Selection Panel
   * ================================ */
  documentPanelOpen: boolean = false;
  isLoadingDocuments: boolean = false;
  availableDocuments: any[] = [];
  documentSelectionMap: { [key: string]: boolean } = {};
  selectedDocumentIds: Set<number> = new Set();
  selectedDocuments: any[] = [];
  ModulesData: any[] = [];
  selectedModules: any[] = [];
  documentLinkedToEnums: DocumentLinkedToEnum[] = [];
  documentSources: any[] = [];
  documentsFilter: DocumentsFilter = new DocumentsFilter();
  translatedData: any;
  documentSearchTerm: string = '';

  /* ================================
   * Delete Dialog
   * ================================ */
  protected openDeleteDialog: boolean = false;
  private conversationIdToDelete: number | null = null;

  constructor(
      private cd: ChangeDetectorRef,
      private aiConversationService: AiConversationService,
      private documentUploadService: DocumentUploadService,
      private documentsService: DocumentsService,
      private translateService: TranslateService,
      private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit(): void {
    mermaid.initialize({ startOnLoad: false });
    this.resetConversationState();
    this.loadConversations();
  }

  /* ================================
   * Conversations
   * ================================ */
  /**
   * IMPORTANT FIX:
   * The sidebar used to only call getAgentConversations() (GET /ai/chatbot/agent),
   * which the backend only populates with conversations created through
   * POST /ai/chatbot/agent (createAgentModeConversation()).
   *
   * "Upload a file" conversations are created through
   * POST /ai/chatbot/upload (createUploadModeConversation()), which is a
   * different conversation type on the backend and is only returned by
   * GET /ai/chatbot/rag (getRagConversations()).
   *
   * That's why an upload-mode chat worked live (it was already in `messages`)
   * but vanished after a refresh: loadConversations() never asked the backend
   * for it, so it wasn't in `this.conversations` and couldn't be reselected.
   *
   * Fix: fetch both lists and merge them into one history.
   */
  loadConversations(): void {
    forkJoin({
      agent: this.aiConversationService.getAgentConversations().pipe(
          catchError((err) => {
            console.error('Failed to load agent conversations', err);
            return of([]);
          }),
      ),
      rag: this.aiConversationService.getRagConversations().pipe(
          catchError((err) => {
            console.error('Failed to load rag/upload conversations', err);
            return of([]);
          }),
      ),
    }).subscribe({
      next: ({ agent, rag }) => {
        const agentList: AIConversation[] = Array.isArray(agent) ? agent : [];
        const ragList: AIConversation[] = Array.isArray(rag) ? rag : [];

        // Merge + dedupe by id (in case a conversation is ever returned by both endpoints)
        const merged = [...agentList, ...ragList];
        const deduped = Array.from(
            new Map(merged.map((c) => [c.id, c])).values(),
        );

        // Most recent first. Falls back to id ordering if there's no
        // createdAt/updatedAt field on AIConversation — swap this for the
        // real timestamp field if your model has one, for correct ordering.
        deduped.sort((a: any, b: any) => {
          const aKey = a.updatedAt ?? a.createdAt ?? a.id;
          const bKey = b.updatedAt ?? b.createdAt ?? b.id;
          return aKey > bKey ? -1 : aKey < bKey ? 1 : 0;
        });

        this.conversations = deduped;
        this.cd.detectChanges();
      },
    });
  }

  protected selectConversation(id: number): void {
    this.aiConversationService.getConversation(id).subscribe({
      next: (conversation) => {
        this.resetConversationState();
        this.loadConversations();
        this.editedName = conversation.name;
        this.selectedConversation = conversation;
        this.selectedConversationId = conversation.id;
        this.messages = conversation.messages.map((m: MessageDto) => this.normalizeLoadedMessage(m));
        this.copyButtonVisible = this.messages.map(() => true);
        this.downloadMenuVisible = this.messages.map(() => false);
        this.cd.detectChanges();
        setTimeout(() => this.scrollChatToBottom());
        this.scrollHistoryToTop();
      },
    });
  }

  private refreshConversationSilently(): void {
    if (!this.selectedConversationId) return;

    this.aiConversationService.getConversation(this.selectedConversationId).subscribe({
      next: (conversation) => {
        if (this.selectedConversationId !== conversation.id) return;

        const freshMessages = conversation.messages.map((m: MessageDto) =>
            this.normalizeLoadedMessage(m),
        );

        this.messages = freshMessages;
        this.copyButtonVisible = this.messages.map(() => true);
        this.downloadMenuVisible = this.messages.map(() => false);
        this.cd.detectChanges();
      },
      error: (err) => {
        console.warn('[refreshConversationSilently] failed to refresh ids', err);
      },
    });
  }
  private resetConversationState(): void {
    this.isResponding = false;
    this.firstUserInput = '';
    this.selectedConversationId = null;
    this.selectedConversation = null;
    this.messages = [];
    this.editingIndex = -1;
    this.editingContent = '';
    this.downloadMenuVisible = [];
    this.documentPanelOpen = false;
    this.ModulesData = [];
    this.selectedModules = [];
    this.selectedDocumentIds = new Set();
    this.selectedDocuments = [];
    this.documentSelectionMap = {};
    this.documentSearchTerm = '';
    this.pendingUploadedFile = null;
    this.isUploading = false;
    if (this.localFileInput) {
      this.localFileInput.nativeElement.value = '';
    }
  }

  /* ================================
   * Messaging
   * ================================ */
  sendMessage(): void {
    console.log('sendMessage called', {
      userInput: this.userInput,
      isResponding: this.isResponding,
      pendingFile: this.pendingUploadedFile,
      selectedDocs: this.selectedDocumentIds.size,
      conversationId: this.selectedConversationId,
    });
    if (!this.userInput.trim() || this.isResponding) return;

    if (this.pendingUploadedFile && this.selectedConversationId) {
      // ── Upload-mode RAG, conversation already open ─────────────────────────
      // A conversation is already selected — attach the uploaded file to THAT
      // conversation instead of spawning a brand-new one (which was the bug:
      // the question used to get saved into a different, newly-created chat).
      const fileNames = [this.pendingUploadedFile.name];
      const docId = this.pendingUploadedFile.id;
      const userMessage: MessageDto = {
        content: this.buildUserMessageContent(this.userInput, fileNames),
        conversationId: this.selectedConversationId,
        sender: 'USER',
        timestamp: new Date().toISOString(),
      };
      this.pushUserMessage(userMessage);

      this.pendingUploadedFile = null;
      if (this.localFileInput) {
        this.localFileInput.nativeElement.value = '';
      }
      this.cd.detectChanges();

      this.streamRagResponse([docId], userMessage);

    } else if (this.pendingUploadedFile) {
      // ── Upload-mode RAG, no conversation open yet: create one then stream ──
      const content = this.userInput;
      const fileNames = [this.pendingUploadedFile.name]; // capture BEFORE it's reset to null
      const docId = this.pendingUploadedFile.id;
      this.userInput = '';
      this.isResponding = true;
      this.cd.detectChanges();

      this.aiConversationService.createUploadModeConversation(docId).subscribe({
        next: (conversationId) => {
          this.aiConversationService.getConversation(conversationId).subscribe({
            next: (conversation) => {
              this.loadConversations();
              this.editedName = conversation.name;
              this.selectedConversation = conversation;
              this.selectedConversationId = conversationId;
              this.messages = [];
              this.copyButtonVisible = [];
              this.downloadMenuVisible = [];
              this.pendingUploadedFile = null;
              if (this.localFileInput) {
                this.localFileInput.nativeElement.value = '';
              }
              this.cd.detectChanges();

              const userMessage: MessageDto = {
                content: this.buildUserMessageContent(content, fileNames),
                conversationId,
                sender: 'USER',
                timestamp: new Date().toISOString(),
              };
              this.messages.push(userMessage);
              this.copyButtonVisible[0] = true;
              this.downloadMenuVisible[0] = false;
              this.cd.detectChanges();
              this.scrollChatToBottom();

              this.streamRagResponse([docId], userMessage);
            },
          });
        },
        error: (err) => {
          this.isResponding = false;
          this.showErrorWithNotification(err);
        },
      });

    } else if (this.selectedDocumentIds.size > 0) {
      // ── Select-mode RAG: stream against selected document IDs ─────────────
      // Capture doc names/ids BEFORE clearing selection & pushUserMessage() mutates state.
      const fileNames = this.selectedDocuments.map((d) => d.documentName ?? d.name);
      const docIds = Array.from(this.selectedDocumentIds);
      const userMessage: MessageDto = {
        content: this.buildUserMessageContent(this.userInput, fileNames),
        conversationId: this.selectedConversationId,
        sender: 'USER',
        timestamp: new Date().toISOString(),
      };
      this.pushUserMessage(userMessage);

      // Clear the selection now that it's been captured in the message —
      // the next question should start clean instead of silently re-using
      // the same documents forever.
      this.selectedDocumentIds = new Set();
      this.selectedDocuments = [];
      this.documentSelectionMap = {};
      this.cd.detectChanges();

      this.streamRagResponse(docIds, userMessage);

    } else {
      // ── Agent/orchestration: no documents selected ────────────────────────
      const userMessage: MessageDto = {
        content: this.buildUserMessageContent(this.userInput),
        conversationId: this.selectedConversationId,
        sender: 'USER',
        timestamp: new Date().toISOString(),
      };
      this.pushUserMessage(userMessage);

      this.aiConversationService
          .askAssistant(userMessage)
          .then((meta) => {
            this.updateBotMessage(meta);
            this.isResponding = false;
            this.scrollChatToBottom();
          })
          .catch((err) => this.handleServiceError(err));
    }
  }

  /** Push user message into the array and reset input */
  private pushUserMessage(msg: MessageDto): void {
    this.userInput = '';
    this.messages.push(msg);
    this.copyButtonVisible[this.messages.length - 1] = true;
    this.downloadMenuVisible[this.messages.length - 1] = false;
    this.isResponding = true;
    this.cd.detectChanges();
    setTimeout(() => this.scrollChatToBottom());
  }

  /** RAG streaming — same logic as ChatSectionComponent.sendMessage() */
  private streamRagResponse(documentIds: number[], userMessage: MessageDto): void {
    let buffer = '';

    this.aiConversationService
        .streamMessage(documentIds, userMessage, (chunk) => {
          buffer += chunk;
        })
        .then(() => {
          this.finalizeRagMessage(buffer);
          this.isResponding = false;
        })
        .catch((err) => this.handleServiceError(err));
  }

  private finalizeRagMessage(buffer: string): void {
    const parsed = this.tryParseFormattedContent(buffer);

    const botMsg: MessageDto = parsed
        ? {
          content: '',
          conversationId: this.selectedConversationId,
          sender: 'BOT',
          timestamp: new Date().toISOString(),
          formattedContent: parsed,
        }
        : {
          content: buffer,
          conversationId: this.selectedConversationId,
          sender: 'BOT',
          timestamp: new Date().toISOString(),
        };

    this.messages.push(botMsg);
    this.copyButtonVisible[this.messages.length - 1] = true;
    this.downloadMenuVisible[this.messages.length - 1] = false;
    this.cd.detectChanges();
    this.scrollChatToBottom();

    this.refreshConversationSilently();
  }

  private tryParseFormattedContent(raw: string): FormattedContent | null {
    if (!raw?.trim()) return null;

    const cleaned = raw
        .trim()
        .replace(/^```json\s*/i, '')
        .replace(/^```\s*/i, '')
        .replace(/```\s*$/i, '')
        .trim();

    // First attempt: parse as-is (covers well-formed responses).
    try {
      const obj = JSON.parse(cleaned);
      if (obj && Array.isArray(obj.sections)) {
        return obj as FormattedContent;
      }
    } catch {
      // fall through to sanitized attempt
    }

    // Second attempt: repair literal newlines/tabs inside string values
    // (the exact failure shown in your screenshot), then retry once.
    try {
      const sanitized = this.sanitizeJsonWhitespace(cleaned);
      const obj = JSON.parse(sanitized);
      if (obj && Array.isArray(obj.sections)) {
        return obj as FormattedContent;
      }
      return null;
    } catch {
      return null;
    }
  }

  private normalizeLoadedMessage(m: MessageDto): MessageDto {
    if (m.sender === 'BOT' && m.content && !m.formattedContent) {
      const parsed = this.tryParseFormattedContent(m.content);
      if (parsed) {
        return { ...m, content: '', formattedContent: parsed };
      }
    }
    return m;
  }
  private sanitizeJsonWhitespace(raw: string): string {
    let result = '';
    let inString = false;
    let escaped = false;

    for (let i = 0; i < raw.length; i++) {
      const ch = raw[i];

      if (inString) {
        if (escaped) {
          result += ch;
          escaped = false;
          continue;
        }
        if (ch === '\\') {
          result += ch;
          escaped = true;
          continue;
        }
        if (ch === '"') {
          result += ch;
          inString = false;
          continue;
        }
        if (ch === '\n') { result += '\\n'; continue; }
        if (ch === '\r') { continue; }
        if (ch === '\t') { result += '\\t'; continue; }
        result += ch;
      } else {
        if (ch === '"') {
          inString = true;
        }
        result += ch;
      }
    }
    return result;
  }
  sendSuggestion(suggestion: string): void {
    this.userInput = suggestion;
    this.sendMessage();
  }

  private updateBotMessage(meta: FormattedContent): void {
    const last = this.messages[this.messages.length - 1];
    if (last?.sender === 'BOT') {
      last.formattedContent = meta;
    } else {
      const botMsg: MessageDto = {
        content: '',
        conversationId: this.selectedConversationId!,
        sender: 'BOT',
        timestamp: new Date().toISOString(),
        formattedContent: meta,
      };
      this.messages.push(botMsg);
      this.copyButtonVisible[this.messages.length - 1] = true;
      this.downloadMenuVisible[this.messages.length - 1] = false;
    }
    this.cd.detectChanges();
    setTimeout(() => this.scrollChatToBottom());

    this.refreshConversationSilently();
  }

    copyMessage(content: string, index: number): void {
        const temp = document.createElement('div');
        temp.innerHTML = content;

        // Strip out the attachment chips (file name / document name pills)
        // so only the actual typed question text gets copied.
        temp.querySelectorAll('i.pi-file').forEach((icon) => {
            icon.closest('div')?.remove();
        });

        const text = (temp.textContent ?? '').trim();
        navigator.clipboard.writeText(text);

        this.copyButtonVisible[index] = false;
        setTimeout(() => (this.copyButtonVisible[index] = true), 500);
    }

  /* ================================
   * Welcome Screen — First Message
   * ================================ */
  protected sendFirstMessage(): void {
    if (!this.firstUserInput.trim() || this.isResponding) return;

    if (this.pendingUploadedFile) {
      // File pending: create upload conversation, switch to chat, send via RAG
      const content = this.firstUserInput;
      const fileNames = [this.pendingUploadedFile.name]; // capture BEFORE it's reset to null
      const docId = this.pendingUploadedFile.id;
      this.firstUserInput = '';
      this.isResponding = true;
      this.cd.detectChanges();

      this.aiConversationService.createUploadModeConversation(docId).subscribe({
        next: (conversationId) => {
          this.aiConversationService.getConversation(conversationId).subscribe({
            next: (conversation) => {
              this.loadConversations();
              this.editedName = conversation.name;
              this.selectedConversation = conversation;
              this.selectedConversationId = conversationId;
              this.messages = [];
              this.copyButtonVisible = [];
              this.downloadMenuVisible = [];
              this.pendingUploadedFile = null;
              if (this.localFileInput) {
                this.localFileInput.nativeElement.value = '';
              }
              this.cd.detectChanges();
              this.scrollHistoryToTop();

              const userMessage: MessageDto = {
                content: this.buildUserMessageContent(content, fileNames),
                conversationId,
                sender: 'USER',
                timestamp: new Date().toISOString(),
              };
              this.messages.push(userMessage);
              this.copyButtonVisible[0] = true;
              this.downloadMenuVisible[0] = false;
              this.cd.detectChanges();
              this.scrollChatToBottom();

              this.streamRagResponse([docId], userMessage);
            },
          });
        },
        error: (err) => {
          this.isResponding = false;
          this.showErrorWithNotification(err);
        },
      });

    } else {
      // No file uploaded locally: normal agent conversation.
      // NOTE: if the user pre-selected documents via the side panel before
      // typing the first message, that flow goes through
      // createFirstConversation() -> selectFirstConversation() -> sendMessage(),
      // which already applies buildUserMessageContent() with the selected
      // document names (see the `selectedDocumentIds.size > 0` branch in
      // sendMessage()). So the chip is correctly included from the very
      // first message too, not just from the second one onward.
      this.createFirstConversation();
    }
  }

  private createFirstConversation(): void {
    this.aiConversationService.createAgentModeConversation().subscribe({
      next: (conversationId) => {
        this.selectedConversationId = conversationId;
        this.userInput = this.firstUserInput;
        this.selectFirstConversation(conversationId);
      },
      error: (error) => this.showErrorWithNotification(error),
    });
  }

  private selectFirstConversation(id: number): void {
    this.aiConversationService.getConversation(id).subscribe({
      next: (conversation) => {
        this.loadConversations();
        this.editedName = conversation.name;
        this.selectedConversation = conversation;
        this.selectedConversationId = conversation.id;
        this.messages = conversation.messages.map((m: MessageDto) => this.normalizeLoadedMessage(m));
        this.copyButtonVisible = this.messages.map(() => true);
        this.downloadMenuVisible = this.messages.map(() => false);
        this.cd.detectChanges();
        setTimeout(() => this.scrollChatToBottom());
        this.scrollHistoryToTop();
        this.sendMessage();
      },
    });
  }
  /* ================================
   * New Conversation
   * ================================ */
  startNewConversation(): void {
    this.resetConversationState();
    this.aiConversationService.createAgentModeConversation().subscribe({
      next: (conversationId) => {
        if (conversationId) {
          this.selectConversation(conversationId);
        }
      },
      error: (error) => this.showErrorWithNotification(error),
    });
  }

  /* ================================
   * Local File Upload — "+" icon
   * Native, invisible <input type="file"> — no more p-fileUpload leaking
   * a stray upload button/toolbar at the top of the page.
   * ================================ */
  triggerLocalUpload(): void {
    this.localFileInput.nativeElement.click();
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files[0];
    if (!file) return;

    this.isUploading = true;
    this.cd.detectChanges();

    this.documentUploadService.uploadDocuments(false, true, [file]).subscribe({
      next: (response) => {
        // Store as pending chip — DON'T create conversation yet.
        // Conversation is created when user actually sends the message.
        this.pendingUploadedFile = {
          id: response.id,
          name: file.name,
        };
        this.isUploading = false;
        this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Document ready — type your question and press Send.',
        );
        this.cd.detectChanges();
        // Reset the native input so selecting the same file again still fires 'change'.
        input.value = '';
      },
      error: (err) => {
        console.error('Upload failed:', err);
        this.isUploading = false;
        this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            `Upload failed: ${err.error?.message || err.message}`,
        );
        this.cd.detectChanges();
        input.value = '';
      },
    });
  }

  removePendingUpload(): void {
    this.pendingUploadedFile = null;
    if (this.localFileInput) {
      this.localFileInput.nativeElement.value = '';
    }
  }

  /* ================================
   * Delete Conversation
   * ================================ */
  protected clickDeleteDialog(conversationId: number): void {
    this.openDeleteDialog = true;
    this.conversationIdToDelete = conversationId;
  }

  protected closeDeleteDialog(): void {
    this.openDeleteDialog = false;
    this.conversationIdToDelete = null;
  }

  deleteConversation(): void {
    if (this.conversationIdToDelete == null) {
      this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error, 'Could not delete conversation.',
      );
      return;
    }
    this.aiConversationService.deleteConversationById(this.conversationIdToDelete).subscribe({
      next: () => {
        this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success, 'Conversation deleted successfully', 'DELETE CONVERSATION',
        );
        if (this.selectedConversationId === this.conversationIdToDelete) {
          this.resetConversationState();
        }
        this.closeDeleteDialog();
        this.loadConversations();
      },
      error: (err) => {
        this.closeDeleteDialog();
        this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error, 'Could not delete conversation.',
        );
        console.error('Failed to delete conversation:', err);
      },
    });
  }

  /* ================================
   * Rename Conversation
   * ================================ */
  onEnterKey(): void {
    if (this.editedName?.trim() && this.editedName !== this.selectedConversation?.name) {
      this.editConversationName(this.selectedConversation?.id, this.editedName);
    }
  }

  protected editConversationName(id: number, editedName: string): void {
    this.aiConversationService.editConversationName(id, editedName).subscribe({
      next: (conversation) => {
        this.selectedConversation = conversation;
        this.loadConversations();
        this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success, 'Name changed successfully', 'RENAME CONVERSATION',
        );
      },
    });
  }

  /* ================================
   * Document Selection Panel
   * ================================ */
  toggleDocumentPanel(): void {
    this.documentPanelOpen = !this.documentPanelOpen;
    if (this.documentPanelOpen && this.ModulesData.length === 0) {
      this.initTreeModules();
    }
  }

  closeDocumentPanel(): void {
    this.documentPanelOpen = false;
  }

  private initTreeModules(): void {
    this.isLoadingDocuments = true;
    this.translateService.get('DOCUMENT').subscribe((res) => {
      this.translatedData = res;

      const parentNodes = [
        { label: this.translatedData.FOLDER?.CONTACT ?? 'Contact', expanded: true, id: 'CONTACT', children: [], selectable: false, leaf: false },
        { label: this.translatedData.FOLDER?.DEAL ?? 'Deal', expanded: false, id: 'DEAL', children: [], selectable: false, leaf: false },
        { label: this.translatedData.FOLDER?.COMPANY ?? 'Company', id: 'COMPANY', expanded: false, children: [], selectable: false, leaf: false },
        { label: this.translatedData.FOLDER?.FUND ?? 'Fund', expanded: false, id: 'FUND', children: [], selectable: false, leaf: false },
        { label: this.translatedData.FOLDER?.INVESTOR ?? 'Investor', expanded: false, id: 'INVESTOR', children: [], selectable: false, leaf: false },
        { label: this.translatedData.FOLDER?.VEHICLE ?? 'Vehicle', expanded: false, id: 'VEHICLE', children: [], selectable: false, leaf: false },
      ];

      this.documentsService.getAllDocumentsSources().subscribe({
        next: (sources: any[]) => {
          sources.forEach((source) => {
            const parent = parentNodes.find((n) => n.id === source.moduleName);
            if (parent) {
              (parent.children as any[]).push({
                label: this.getDirectTranslation(source.sectionName) ?? source.sectionName,
                id: source.id, expanded: true, selectable: true, leaf: true,
              });
            }
          });
          this.ModulesData = parentNodes;
          this.cd.detectChanges();
          this.setFirstModuleByDefault();
        },
        error: (err) => {
          console.error('Failed to load sources', err);
          this.isLoadingDocuments = false;
          this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error, 'Could not load document sources.',
          );
        },
      });
    });
  }

  private getDirectTranslation(key: string): string {
    let t: string = null;
    this.translateService.get(key).subscribe((r) => { t = r; });
    return t;
  }

  private setFirstModuleByDefault(): void {
    const first: any = this.ModulesData[0]?.['children']?.[0];
    if (first) {
      this.selectedModules = [first];
      this.setLinkedEnum(first.id);
      this.setDocumentSource(first.id);
      this.cd.detectChanges();
      this.applyFilterAndLoad();
    } else {
      this.isLoadingDocuments = false;
    }
  }

  protected onModuleSelect(event: any): void {
    const node = event.node;
    this.selectedModules = [node];
    this.setLinkedEnum(node.id);
    this.setDocumentSource(node.id);
    this.applyFilterAndLoad();
  }

  protected onModuleUnselect(): void {
    this.setFirstModuleByDefault();
  }

  private setLinkedEnum(id: string): void {
    const map: { [k: string]: DocumentLinkedToEnum } = {
      CONTACT: DocumentLinkedToEnum.CONTACT, DEAL: DocumentLinkedToEnum.DEAL,
      FUND: DocumentLinkedToEnum.FUND, INVESTOR: DocumentLinkedToEnum.INVESTOR,
      VEHICLE: DocumentLinkedToEnum.VEHICLE, COMPANY: DocumentLinkedToEnum.COMPANY,
    };
    this.documentLinkedToEnums = map[id] ? [map[id]] : [];
  }

  private setDocumentSource(id: string): void {
    this.documentSources = [id];
  }

  private applyFilterAndLoad(): void {
    this.documentsFilter = new DocumentsFilter();
    this.documentsFilter.linkedToEnums = this.documentLinkedToEnums;
    this.documentsFilter.documentSources = this.documentSources;
    this.documentsService.filter.next({ ...this.documentsFilter });
    this.loadAvailableDocuments();
  }

  private loadAvailableDocuments(): void {
    this.isLoadingDocuments = true;
    this.documentsService
        .getQuestDocumentsByStatusNotError({ pageSize: 50, pageNumber: 1 } as any)
        .subscribe({
          next: (response: any) => {
            const c = response?.content ?? response?.items ?? response?.data ?? response?.results ?? response?.list ?? response;
            this.availableDocuments = Array.isArray(c) ? c : [];
            this.isLoadingDocuments = false;
            this.cd.detectChanges();
          },
          error: (err) => {
            console.error('Failed to load documents', err);
            this.isLoadingDocuments = false;
            this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Error, 'Could not load documents.',
            );
          },
        });
  }

  protected onDocumentSearch(): void {
    if (!this.documentSearchTerm?.trim()) {
      this.loadAvailableDocuments();
      return;
    }
    const term = this.documentSearchTerm.toLowerCase();
    this.availableDocuments = this.availableDocuments.filter((d) =>
        (d.documentName ?? d.name ?? '').toLowerCase().includes(term),
    );
  }

  handleDocumentCheckboxChange(isChecked: boolean, doc: any): void {
    const id = doc.id;
    if (isChecked) {
      this.selectedDocumentIds.add(id);
      this.selectedDocuments.push(doc);
    } else {
      this.selectedDocumentIds.delete(id);
      const i = this.selectedDocuments.findIndex((d) => d.id === id);
      if (i !== -1) this.selectedDocuments.splice(i, 1);
    }
    this.documentSelectionMap[id] = isChecked;
  }

  removeDocumentFromSelection(docId: number): void {
    this.selectedDocumentIds.delete(docId);
    const i = this.selectedDocuments.findIndex((d) => d.id === docId);
    if (i !== -1) this.selectedDocuments.splice(i, 1);
    this.documentSelectionMap[docId] = false;
  }

  /* ================================
   * UI Helpers
   * ================================ */
  getInputPlaceholder(): string {
    if (this.pendingUploadedFile) return `Ask something about ${this.pendingUploadedFile.name}...`;
    if (this.selectedDocumentIds.size > 0) {
      const n = this.selectedDocumentIds.size;
      return `Ask about ${n} selected document${n > 1 ? 's' : ''}...`;
    }
    return 'Type your message...';
  }

  getWelcomePlaceholder(): string {
    if (this.pendingUploadedFile) return `Ask something about ${this.pendingUploadedFile.name}...`;
    return 'Type your message...';
  }

  /** True when there is at least one attachment (uploaded file and/or selected documents) to render as a chip. */
  hasAttachments(): boolean {
    return !!this.pendingUploadedFile || this.selectedDocumentIds.size > 0;
  }

  private scrollChatToBottom(): void {
    try { this.chatHistory.nativeElement.scrollTop = this.chatHistory.nativeElement.scrollHeight; } catch {}
  }

  private scrollHistoryToTop(): void {
    try { this.allConversations.nativeElement.scrollTop = 0; } catch {}
  }

  /* ================================
   * User Message Content Builder
   * Renders the file name(s) — uploaded file OR selected documents — as
   * chip(s) ABOVE the question text, exactly like they appear in the
   * input box before hitting Send. Everything (chips + text) is wrapped
   * in ONE outer <div> laid out as a column and left-aligned, so the
   * bubble renders consistently regardless of the surrounding CSS.
   * ================================ */
  private buildUserMessageContent(text: string, fileNames?: string[]): string {
    const safeText = this.escapeHtml(text);
    const names = (fileNames ?? []).filter((n) => !!n);

    if (names.length === 0) {
      return `<div style="display:flex;flex-direction:column;align-items:flex-start;text-align:left;">${safeText}</div>`;
    }

    const chips = names
        .map((name) => `
          <div style="display:inline-flex;align-items:center;gap:6px;background:#eff6ff;
                      border:1px solid #bfdbfe;border-radius:8px;padding:5px 10px;
                      font-size:0.82rem;color:#1d4ed8;max-width:260px;">
            <i class="pi pi-file" style="font-size:0.9rem;flex-shrink:0;"></i>
            <span style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${this.escapeHtml(name)}</span>
          </div>
        `)
        .join('');

    return `
      <div style="display:flex;flex-direction:column;align-items:flex-start;gap:6px;text-align:left;">
        <div style="display:flex;flex-wrap:wrap;gap:6px;">${chips}</div>
        <div>${safeText}</div>
      </div>
    `;
  }

  private escapeHtml(str: string): string {
    const div = document.createElement('div');
    div.textContent = str ?? '';
    return div.innerHTML;
  }

  /* ================================
   * Error Handling
   * ================================ */
  private showErrorWithNotification(error: any): void {
    const msg = error.error?.message || error.statusText || 'Unknown error occurred';
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, msg);
    console.error('Error:', msg);
  }

  private handleServiceError(err: any): void {
    console.error(err);
    this.isResponding = false;
    this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'AI service is currently unavailable. Please try again later.',
        'SERVICE UNAVAILABLE',
    );
  }

  /* ================================
   * Edit
   * ================================ */
  startEditingBotContext(botIndex: number): void {
    this.editingIndex = botIndex;
    this.cd.detectChanges();

    setTimeout(async () => {
      const el = this.editableDiv?.nativeElement;
      if (!el) return;

      const liveNode = this.chatHistory.nativeElement.querySelector(
          `[data-message-index="${botIndex}"]`,
      ) as HTMLElement;
      if (!liveNode) return;

      const cloned = liveNode.cloneNode(true) as HTMLElement;

      const origCanvases = Array.from(liveNode.querySelectorAll('canvas'));
      const clonedCanvases = Array.from(cloned.querySelectorAll('canvas'));
      origCanvases.forEach((canvas, i) => {
        const url = (canvas as HTMLCanvasElement).toDataURL('image/png');
        if (url && url !== 'data:,') {
          const img = document.createElement('img');
          img.src = url; img.style.maxWidth = '100%'; img.style.display = 'block';
          clonedCanvases[i]?.replaceWith(img);
        } else { clonedCanvases[i]?.remove(); }
      });

      const origSvgs = Array.from(liveNode.querySelectorAll('svg'));
      const clonedSvgs = Array.from(cloned.querySelectorAll('svg'));
      for (let i = 0; i < origSvgs.length; i++) {
        try {
          const b64 = await this.svgToBase64Png(origSvgs[i] as SVGElement, 1.5);
          const img = document.createElement('img');
          img.src = b64; img.style.maxWidth = '100%'; img.style.display = 'block';
          clonedSvgs[i]?.replaceWith(img);
        } catch (e) { console.warn('[edit] SVG failed', e); }
      }

      this.editingContent = cloned.innerHTML;
      el.innerHTML = this.editingContent;
      el.focus();
    }, 300);
  }

  onEditInput(event: Event): void {
    this.editingContent = (event.target as HTMLDivElement).innerHTML;
  }

  cancelEdit(): void {
    this.editingIndex = -1;
    this.editingContent = '';
    setTimeout(() => { const el = this.editableDiv?.nativeElement; if (el) el.innerHTML = ''; }, 50);
  }

  saveEdit(botIndex: number): void {
    const el = this.editableDiv?.nativeElement as HTMLDivElement;
    const html = el?.innerHTML ?? '';
    if (!html || html.trim() === '' || html === '<br>') return;

    const message = this.messages[botIndex];
    if (!message.id) {
      this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Cannot edit this message yet. Please reload the conversation first.',
          'EDIT MESSAGE',
      );
      return;
    }

    const updated: FormattedContent = {
      sections: [{ type: 'raw_html', html }],
      suggestions: message.formattedContent?.suggestions ?? [],
    };

    this.aiConversationService.updateMessage(message.id, JSON.stringify(updated)).subscribe({
      next: () => {
        this.messages[botIndex].formattedContent = updated;
        this.editingIndex = -1;
        this.editingContent = '';
        if (el) el.innerHTML = '';
        this.cd.detectChanges();
        this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success, 'Message updated successfully', 'EDIT MESSAGE',
        );
      },
      error: (err) => {
        console.error('[saveEdit] Failed:', err);
        this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error, 'Failed to save edit.', 'EDIT MESSAGE',
        );
      },
    });
  }

  /* ================================
   * Copy
   * ================================ */
  async copyBotMessage(index: number): Promise<void> {
    const liveNode = this.chatHistory.nativeElement.querySelector(`[data-message-index="${index}"]`) as HTMLElement;
    if (!liveNode) return;

    const cloned = liveNode.cloneNode(true) as HTMLElement;
    const origCanvases = liveNode.querySelectorAll('canvas');
    const clonedCanvases = cloned.querySelectorAll('canvas');
    origCanvases.forEach((c, i) => {
      const img = document.createElement('img');
      img.src = (c as HTMLCanvasElement).toDataURL('image/png');
      img.style.maxWidth = '100%';
      clonedCanvases[i]?.replaceWith(img);
    });

    const origSvgs = Array.from(liveNode.querySelectorAll('svg'));
    const clonedSvgs = Array.from(cloned.querySelectorAll('svg'));
    for (let i = 0; i < origSvgs.length; i++) {
      try {
        const b64 = await this.svgToBase64Png(origSvgs[i], 1.5);
        const img = document.createElement('img');
        img.src = b64;
        img.style.maxWidth = '100%';
        clonedSvgs[i]?.replaceWith(img);
      } catch (e) {
        console.warn('SVG copy fail', e);
      }
    }

    const htmlBlob = new Blob([`<html><head><style>
    body{font-family:Inter,'Segoe UI',Arial,sans-serif;font-size:15px;color:#0f172a;}
    table{border-collapse:collapse;width:100%;}
    th{background-color:#1d4ed8!important;color:#fff!important;padding:8px 10px;font-weight:700;}
    td{padding:7px 10px;border-bottom:1px solid #e2e8f0;}
    tr:nth-child(even) td{background-color:#f8fafc;}img{max-width:100%;}
  </style></head><body>${cloned.outerHTML}</body></html>`], { type: 'text/html' });

    const plainText = cloned.textContent?.trim() ?? '';
    const textBlob = new Blob([plainText], { type: 'text/plain' });

    try {
      await navigator.clipboard.write([
        new ClipboardItem({ 'text/html': htmlBlob, 'text/plain': textBlob }),
      ]);
    } catch (e) {
      console.error('Rich copy failed, falling back to plain text', e);
      await navigator.clipboard.writeText(plainText);
    }

    this.copyButtonVisible[index] = false;
    setTimeout(() => (this.copyButtonVisible[index] = true), 500);
  }
  /* ================================
   * Download
   * ================================ */
  toggleDownloadMenu(index: number): void {
    this.downloadMenuVisible = this.downloadMenuVisible.map((v, i) => (i === index ? !v : false));
  }

  downloadAsExcel(index: number): void {
    this.downloadMenuVisible[index] = false;
    const liveNode = this.chatHistory.nativeElement.querySelector(`[data-message-index="${index}"]`) as HTMLElement;
    if (!liveNode) return;

    const tables = Array.from(liveNode.querySelectorAll('table'));
    if (!tables.length) {
      this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error, 'No table data found to export.', 'EXCEL EXPORT',
      );
      return;
    }

    const wb = XLSX.utils.book_new();
    tables.forEach((table, idx) => {
      const headers = Array.from(table.querySelectorAll('thead tr th')).map((th) => th.textContent?.trim() ?? '');
      const rows = Array.from(table.querySelectorAll('tbody tr')).map((tr) =>
          Array.from(tr.querySelectorAll('td')).map((td) => td.textContent?.trim() ?? ''),
      );
      const aoa = [headers, ...rows];
      const ws = XLSX.utils.aoa_to_sheet(aoa);
      ws['!cols'] = Array.from({ length: headers.length }, (_, c) => ({
        wch: Math.min(aoa.reduce((m, r) => Math.max(m, (r[c] ?? '').length), 10) + 4, 50),
      }));
      for (let r = 0; r < aoa.length; r++) {
        for (let c = 0; c < headers.length; c++) {
          const ref = XLSX.utils.encode_cell({ r, c });
          if (!ws[ref]) continue;
          ws[ref].s = {
            font: { name: 'Arial', sz: r === 0 ? 11 : 10, bold: r === 0, color: { rgb: r === 0 ? 'FFFFFF' : '1E293B' } },
            fill: { patternType: 'solid', fgColor: { rgb: r === 0 ? '1D4ED8' : r % 2 === 0 ? 'F8FAFC' : 'FFFFFF' } },
            alignment: { vertical: 'center', horizontal: r === 0 ? 'center' : 'left', wrapText: false },
            border: { top: { style: 'thin', color: { rgb: 'E2E8F0' } }, bottom: { style: 'thin', color: { rgb: 'E2E8F0' } }, left: { style: 'thin', color: { rgb: 'E2E8F0' } }, right: { style: 'thin', color: { rgb: 'E2E8F0' } } },
          };
        }
      }
      ws['!rows'] = aoa.map((_, r) => ({ hpt: r === 0 ? 22 : 18 }));
      XLSX.utils.book_append_sheet(wb, ws, `Table ${idx + 1}`);
    });
    XLSX.writeFile(wb, `quest-export-${Date.now()}.xlsx`, { cellStyles: true });
  }

  downloadAsPdf(index: number): void {
    this.downloadMenuVisible[index] = false;
    const liveNode = this.chatHistory.nativeElement.querySelector(`[data-message-index="${index}"]`) as HTMLElement;
    if (!liveNode) return;

    const wrapper = document.createElement('div');
    wrapper.style.cssText = 'position:fixed;top:-99999px;left:-99999px;width:794px;padding:60px 72px;background:#fff;font-family:Inter,Segoe UI,Arial,sans-serif;font-size:15px;line-height:1.72;color:#0f172a;box-sizing:border-box;';

    const cloned = liveNode.cloneNode(true) as HTMLElement;
    liveNode.querySelectorAll('canvas').forEach((c, i) => {
      const img = document.createElement('img');
      img.src = (c as HTMLCanvasElement).toDataURL('image/png');
      img.style.cssText = 'max-width:100%;display:block;margin-bottom:24px;';
      cloned.querySelectorAll('canvas')[i]?.replaceWith(img);
    });
    liveNode.querySelectorAll('svg').forEach((s, i) => this.inlineSvgStyles(s, cloned.querySelectorAll('svg')[i]));

    const style = document.createElement('style');
    style.innerHTML = '*{box-sizing:border-box;}body{margin:0;padding:0;}h3{font-size:22px;font-weight:800;color:#0b1220;margin:0 0 16px;page-break-after:avoid;}h4{font-size:17px;font-weight:700;color:#1d4ed8;margin:20px 0 10px;page-break-after:avoid;}p{margin:0 0 10px;color:#1e293b;}ul{margin:4px 0 12px;padding-left:22px;}li{margin-bottom:6px;}table{width:100%;border-collapse:collapse;margin:12px 0 20px;font-size:13px;page-break-inside:avoid;}thead{display:table-header-group;}tr{page-break-inside:avoid;page-break-after:auto;}th{background:#1d4ed8;color:#fff;font-weight:700;padding:8px 10px;text-align:left;}td{padding:7px 10px;border-bottom:1px solid #e2e8f0;color:#1e293b;}tr:nth-child(even) td{background:#f8fafc;}img{max-width:100%;display:block;margin-bottom:20px;}';
    wrapper.appendChild(style);
    wrapper.appendChild(cloned);
    document.body.appendChild(wrapper);

    setTimeout(async () => {
      const pdf = new jsPDF('p', 'mm', 'a4');
      const pw = pdf.internal.pageSize.getWidth();
      const ph = pdf.internal.pageSize.getHeight();
      const m = 15;
      const cw = pw - m * 2;
      const ch = ph - m * 2;

      const full = await html2canvas(wrapper, {
        scale: 2, useCORS: true, allowTaint: true, backgroundColor: '#fff',
        windowWidth: 794, width: wrapper.scrollWidth, height: wrapper.scrollHeight,
      });
      document.body.removeChild(wrapper);

      const fw = full.width;
      const fh = full.height;
      const sliceH = Math.round((ch / cw) * fw);
      let yOff = 0;
      let first = true;

      while (yOff < fh) {
        const rem = fh - yOff;
        let cur = Math.min(sliceH, rem);
        if (cur < rem) {
          const ctx = full.getContext('2d')!;
          let safe = cur;
          const range = Math.round(cur * 0.05);
          for (let y = cur; y > cur - range; y--) {
            const px = ctx.getImageData(0, yOff + y, fw, 1).data;
            let white = true;
            for (let x = 0; x < px.length; x += 4) {
              if (px[x] < 240 || px[x + 1] < 240 || px[x + 2] < 240) { white = false; break; }
            }
            if (white) { safe = y; break; }
          }
          cur = safe;
        }
        const sc = document.createElement('canvas');
        sc.width = fw; sc.height = cur;
        const sctx = sc.getContext('2d')!;
        sctx.fillStyle = '#fff'; sctx.fillRect(0, 0, fw, cur);
        sctx.drawImage(full, 0, yOff, fw, cur, 0, 0, fw, cur);
        if (!first) pdf.addPage();
        pdf.addImage(sc.toDataURL('image/png'), 'PNG', m, m, cw, (cur / fw) * cw);
        pdf.setFontSize(11); pdf.setTextColor(150);
        pdf.text(`Page ${pdf.getNumberOfPages()}`, pw / 2, ph - 6, { align: 'center' });
        yOff += cur;
        first = false;
      }
      pdf.save(`quest-export-${Date.now()}.pdf`);
    }, 500);
  }

  async downloadAsDocx(index: number): Promise<void> {
    this.downloadMenuVisible[index] = false;
    const liveNode = this.chatHistory.nativeElement.querySelector(`[data-message-index="${index}"]`) as HTMLElement;
    if (!liveNode) return;

    const cloned = liveNode.cloneNode(true) as HTMLElement;
    liveNode.querySelectorAll('canvas').forEach((c, i) => {
      const img = document.createElement('img');
      img.src = (c as HTMLCanvasElement).toDataURL('image/png');
      img.style.cssText = 'max-width:100%;display:block;margin:12pt 0;';
      cloned.querySelectorAll('canvas')[i]?.replaceWith(img);
    });
    const origSvgs = Array.from(liveNode.querySelectorAll('svg'));
    const clonedSvgs = Array.from(cloned.querySelectorAll('svg'));
    for (let i = 0; i < origSvgs.length; i++) {
      try {
        const b64 = await this.svgToBase64Png(origSvgs[i], 1.5);
        const img = document.createElement('img'); img.src = b64;
        img.style.cssText = 'max-width:100%;display:block;margin:12pt 0;';
        clonedSvgs[i]?.replaceWith(img);
      } catch (e) { console.warn('SVG docx fail', e); }
    }

    const blob = new Blob([`<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' xmlns='http://www.w3.org/TR/REC-html40'>
      <head><meta charset='utf-8'><style>
        body{font-family:Calibri,Arial,sans-serif;font-size:11pt;color:#0f172a;padding:40pt;}
        table{border-collapse:collapse;width:100%;margin:10pt 0;}
        th{background-color:#1d4ed8;color:white;font-weight:bold;padding:6pt 10pt;border:1pt solid #1d4ed8;}
        td{padding:6pt 10pt;border:1pt solid #e2e8f0;color:#1e293b;}
        tr:nth-child(even) td{background:#f8fafc;}
        h1,h2,h3{color:#0b1220;margin:14pt 0 6pt 0;}h4{color:#1d4ed8;margin:10pt 0 4pt 0;}
        p{color:#1e293b;margin:0 0 8pt 0;line-height:1.5;}
        ul,ol{color:#1e293b;padding-left:20pt;margin:6pt 0;}li{margin:0 0 4pt 0;}
        img{max-width:100%;display:block;margin:12pt 0;}
      </style></head><body>${cloned.innerHTML}</body></html>`], { type: 'application/msword' });

    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url; a.download = `quest-export-${Date.now()}.doc`; a.click();
    URL.revokeObjectURL(url);
  }

  /* ================================
   * SVG Helpers
   * ================================ */
  private svgToBase64Png(svgEl: SVGElement, scale = 3): Promise<string> {
    return new Promise((resolve, reject) => {
      try {
        const rect = svgEl.getBoundingClientRect();
        const w = Math.round(rect.width) || svgEl.clientWidth || 900;
        const h = Math.round(rect.height) || svgEl.clientHeight || 600;
        const clone = svgEl.cloneNode(true) as SVGElement;
        clone.setAttribute('width', String(w)); clone.setAttribute('height', String(h));
        const src = Array.from(svgEl.querySelectorAll('*'));
        const dst = Array.from(clone.querySelectorAll('*'));
        const props = ['fill','stroke','stroke-width','stroke-dasharray','color','opacity','font-size','font-family','font-weight','font-style','text-anchor','dominant-baseline','background-color','background','marker-end','marker-start','display','visibility'];
        src.forEach((el, i) => {
          const t = dst[i] as SVGElement; if (!t) return;
          const cs = window.getComputedStyle(el);
          props.forEach((p) => { const v = cs.getPropertyValue(p); if (v && v !== 'none' && v !== '') t.style.setProperty(p, v); });
        });
        const styleEl = document.createElementNS('http://www.w3.org/2000/svg', 'style');
        styleEl.textContent = '.node rect,.node polygon,.node circle,.node ellipse{fill:#eff6ff;stroke:#1d4ed8;stroke-width:2px;}.node .label,.node text,span.nodeLabel{fill:#0b1220;font-family:Inter,Arial,sans-serif;font-size:13px;font-weight:600;}.edgePath .path,.flowchart-link{stroke:#1d4ed8;stroke-width:1.8px;}.arrowheadPath,marker path{fill:#1d4ed8;stroke:#1d4ed8;}.cluster rect{fill:#f8fafc;stroke:#e2e8f0;}.actor{fill:#eff6ff;stroke:#1d4ed8;}';
        clone.insertBefore(styleEl, clone.firstChild);
        const blob = new Blob([new XMLSerializer().serializeToString(clone)], { type: 'image/svg+xml;charset=utf-8' });
        const url = URL.createObjectURL(blob);
        const img = new Image();
        const canvas = document.createElement('canvas');
        img.onload = () => {
          canvas.width = w * scale; canvas.height = h * scale;
          const ctx = canvas.getContext('2d')!;
          ctx.fillStyle = '#fff'; ctx.fillRect(0, 0, canvas.width, canvas.height);
          ctx.scale(scale, scale); ctx.drawImage(img, 0, 0, w, h);
          URL.revokeObjectURL(url); resolve(canvas.toDataURL('image/png'));
        };
        img.onerror = (e) => { URL.revokeObjectURL(url); reject(e); };
        img.src = url;
      } catch (e) { reject(e); }
    });
  }

  private inlineSvgStyles(src: Element, dst: Element): void {
    if (!dst) return;
    const srcEls = src.querySelectorAll('*'); const dstEls = dst.querySelectorAll('*');
    const props = ['fill','stroke','stroke-width','color','font-size','font-weight','font-family','background-color','opacity'];
    srcEls.forEach((el, i) => {
      const t = dstEls[i] as SVGElement; if (!t) return;
      const cs = window.getComputedStyle(el);
      props.forEach((p) => { const v = cs.getPropertyValue(p); if (v) t.style.setProperty(p, v); });
    });
  }
}