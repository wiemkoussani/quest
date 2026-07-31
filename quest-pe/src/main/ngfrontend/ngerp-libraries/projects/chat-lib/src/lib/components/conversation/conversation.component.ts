import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  ElementRef,
  Inject,
  OnInit,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { Message } from 'models-lib';
import { NewConversationComponent } from '../new-conversation/new-conversation.component';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { ConversationServiceInterface } from '../../interfaces/conversation.service.interface';
import { UploadServiceInterface } from 'utils-lib';
import { MessagesComponent } from '../messages/messages.component';
import SockJS from 'sockjs-client';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { isNil } from 'lodash';
import { Client, IMessage } from '@stomp/stompjs';

@Component({
  selector: 'app-conversation',
  templateUrl: './conversation.component.html',
  styleUrls: ['./conversation.component.css'],
})
export class ConversationComponent implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  @ViewChild('chatList', { static: false }) chatList: ElementRef;

  isLoadingConversation = false;
  LoadViewByIndexMap: Map<number, any> = new Map();
  messages: Observable<Array<Message>>;
  selectedConversation: any;
  selectedMember: any;
  currentMember: any;
  msg: Message = new Message();
  conversations: any[] = [];
  otherMembers: any[] = [];
  nbUnreadConversations: number;
  isGroup: boolean;
  translationData: any;
  searchWord: string = '';
  filteredConversations = [];
  stompClient: Client;
  ws: SockJS;

  page = 1;
  size = 10;
  loading = false;
  noMoreConversations = false;
  previousScrollHeightMinusTop = 0;
  searchSubject = new Subject<string>();
  searchSubscription: any;
  chatBotConversation: any;
  constructor(
    @Inject('ConversationService') private conversationService: ConversationServiceInterface,
    private componentFactoryResolver: ComponentFactoryResolver,
    @Inject('UploadService') private uploadService: UploadServiceInterface,
    @Inject('TranslateService') private translate: any,
    @Inject('CONFIG_WEBSOCKET') private CONFIG_WEBSOCKET: any,
    @Inject('CHAT_VIEW_CONFIG') protected CHAT_VIEW_CONFIG: any,
    private sanitizer: DomSanitizer,
  ) {
    this.translate.get('CHAT').subscribe((res) => {
      this.translationData = res;
    });
    this.LoadViewByIndexMap.set(0, this.messagesComponent);
    this.LoadViewByIndexMap.set(2, this.newConversationComponent);
  }

  webSocketConnection() {
    this.ws = new WebSocket(this.CONFIG_WEBSOCKET.CONNECT_URL);
    this.stompClient = new Client({
      webSocketFactory: () => this.ws,
      forceBinaryWSFrames: true,
      appendMissingNULLonIncoming: true,
      debug: (str: string) => {},
      onConnect: (frame) => {
        console.log(`connected to: ${frame}`);
        this.stompClient.subscribe(this.CONFIG_WEBSOCKET.SUBSCRIBE_URL2, (response: IMessage) => {
          console.log('subscribe');
          let indexOfConversationToBeMoved = this.conversationService.currentMemberConversations.findIndex(
            (objet) => objet.conversation.id === JSON.parse(response.body).conversation,
          );
          if (indexOfConversationToBeMoved !== -1 && indexOfConversationToBeMoved >= this.size) {
            let conversationToBeMoved = this.conversationService.currentMemberConversations.splice(
              indexOfConversationToBeMoved,
              1,
            )[0];
            this.conversationService.currentMemberConversations.unshift(conversationToBeMoved);
            this.conversations = this.conversationService.currentMemberConversations;
          }
          this.getRecentConversations(1, false);
          this.getChatBotConversation();
        });
      },
      onStompError: (error) => this.errorCallBack(error),
    });
    this.stompClient.activate();
  }

  errorCallBack(error) {
    console.log(`errorCallBack -> ${error}`);
    setTimeout(() => this.webSocketConnection(), 5000);
  }

  messagesComponent = () => {
    if (this.isLoadingConversation) {
      return;
    }
    this.isLoadingConversation = true;

    this.conversationService
      .getConversationById(this.selectedConversation.id, this.currentMember.id)
      .subscribe(async (res) => {
        this.isLoadingConversation = false;
        const profileFactory = this.componentFactoryResolver.resolveComponentFactory(MessagesComponent);
        const messagesComponent: ComponentRef<MessagesComponent> = profileFactory.create(this.container.parentInjector);
        messagesComponent.instance.conversation = res;
        messagesComponent.instance.height = '400px';
        messagesComponent.instance.isGroup = this.isGroup;
        messagesComponent.instance.selectedMember = this.selectedMember;
        messagesComponent.instance.conversationModified.subscribe(() => {
          for (let i = 1; i <= this.page; i++) this.getRecentConversations(i, false);
        });
        this.container.insert(messagesComponent.hostView);
      });
  };
  newConversationComponent = () => {
    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(NewConversationComponent);
    const newConversationComponent: ComponentRef<NewConversationComponent> = profileFactory.create(
      this.container.parentInjector,
    );
    newConversationComponent.instance.isGroup = this.isGroup;
    newConversationComponent.instance.conversationModified.subscribe(() => {
      for (let i = 1; i <= this.page; i++) this.getRecentConversations(i, false);
    });
    this.container.insert(newConversationComponent.hostView);
  };

  ngOnInit(): void {
    this.conversationService.currentMemberConversations = [];
    this.conversationService.getCurrentMember().subscribe(async (data) => {
      this.currentMember = data;
      this.getChatBotConversation();
      await this.setCurrentMemberImage();
      this.getRecentConversations(this.page, false);
      this.webSocketConnection();
    });
    this.searchSubscription = this.searchSubject
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        switchMap((term) =>
          this.conversationService.getCurrentMemberConversations(this.currentMember.id, 1, this.size, term),
        ),
      )
      .subscribe(async (results) => {
        await this.handleResults(results);
      });
  }

  async setCurrentMemberImage() {
    if (this.currentMember.member.image)
      await this.conversationService.getMemberImageBlobPath(this.currentMember.member.image);
  }

  sanitizeHtml(html: string, maxLength: number = 100): SafeHtml {
    let sanitizedHtml: SafeHtml = '<p></p>';

    if (html != null) {
      const truncatedContent = html.length > maxLength ? `${html.substring(0, maxLength)}...` : html;

      sanitizedHtml = this.sanitizer.bypassSecurityTrustHtml(truncatedContent);
    }

    return sanitizedHtml;
  }

  isCurrentMemberLeftMemberOfConversation(conversation) {
    let containsIdexists = conversation.leftMembers.some((item) => item.id === this.currentMember.id);
    return containsIdexists;
  }

  stripHtmlTags(html: string): string {
    const doc = new DOMParser().parseFromString(html, 'text/html');
    const mentionedMembersTag = doc.getElementsByClassName('mentioned-user');
    for (let i = 0; i < mentionedMembersTag.length; i++) {
      const member = mentionedMembersTag[i] as HTMLElement;
      member.parentNode?.removeChild(member);
    }

    return doc.body.textContent || '';
  }

  getRecentConversations(page: number, recalculateScrollHeight: boolean): void {
    this.conversationService
      .getCurrentMemberConversations(this.currentMember.id, page, this.size, this.searchWord)
      .subscribe(async (data) => {
        await this.updateConversations(recalculateScrollHeight, data, page);
      });
  }

  async getConversationImage(image: any) {
    if (isNil(image)) return;
    await this.conversationService.getMemberImageBlobPath(image);
    return image;
  }

  setLastMessageSenderName(conversation) {
    let senderFullName =
      conversation.lastMessage.sender.id != this.currentMember.id
        ? `${conversation.lastMessage.sender.name} : `
        : 'You : ';
    if (conversation.lastMessage.type == 'ADD_MEMBER') {
      conversation.lastMessage.content = `${senderFullName} added ${
        conversation.lastMessage.membersUpdates[conversation.lastMessage.membersUpdates.length - 1].name
      }`;
    } else if (conversation.lastMessage.type == 'DELETE_MEMBER') {
      conversation.lastMessage.content = `${senderFullName} removed ${
        conversation.lastMessage.membersUpdates[conversation.lastMessage.membersUpdates.length - 1].name
      }`;
    } else if (conversation.lastMessage.type == 'EDIT_GROUP_IMAGE') {
      conversation.lastMessage.content = `${senderFullName} changed the conversation image `;
    } else if (conversation.lastMessage.type == 'EDIT_GROUP_NAME') {
      conversation.lastMessage.content = `${senderFullName} edited the conversation name to ${conversation.lastMessage.content}`;
    } else if (conversation.lastMessage.type == 'LEAVE_MEMBER') {
      conversation.lastMessage.content = `${senderFullName} left the conversation`;
    } else if (
      conversation.lastMessage.type == 'OTHER' &&
      conversation.lastMessage.content == null &&
      conversation.lastMessage.documents != null &&
      conversation.lastMessage.documents.length > 0
    ) {
      conversation.lastMessage.content = `${senderFullName} sent an attachment`;
    } else if (conversation.group) {
      if (conversation.lastMessage.sender.id == this.currentMember.id) {
        conversation.lastMessage.content = `You : ${this.stripHtmlTags(conversation.lastMessage.content)}`;
      } else {
        conversation.lastMessage.content = senderFullName + this.stripHtmlTags(conversation.lastMessage.content);
      }
    } else {
      if (conversation.lastMessage.sender.id == this.currentMember.id)
        conversation.lastMessage.content = `You : ${this.stripHtmlTags(conversation.lastMessage.content)}`;
      else conversation.lastMessage.content = senderFullName + this.stripHtmlTags(conversation.lastMessage.content);
    }
    if (conversation.lastMessage.deleted) {
      conversation.lastMessage.content = `${senderFullName}deleted message`;
    }
  }

  onSearchChange() {
    this.searchSubject.next(this.searchWord);
  }

  updateFilteredConversations() {
    this.setFilteredConversations();
  }

  setFilteredConversations() {
    this.filteredConversations = this.conversations
      .filter((conv) => conv.conversation && conv.conversation.name)
      .map((conv) => ({
        id: conv.conversation.id,
        label: this.toTitleCase(conv.conversation.name),
        image: conv.image,
        lastMessage: conv.lastMessage,
        group: conv.group,
        seen: conv.seen,
        conversation: conv.conversation,
        command: () => {
          this.onTabChange(0, conv.conversation, true, null);
        },
      }));
    this.filteredConversations.sort((a, b) =>
      a.conversation.dateOfLastMessage <= b.conversation.dateOfLastMessage ? 1 : -1,
    );
    this.selectedConversation = this.filteredConversations[0];
    this.messagesComponent();
  }

  onTabChange(event, conversation: any, isGroup: any, selectedMember: any) {
    this.setSelectedStyleClass(event);
    this.container.clear();
    this.selectedConversation = conversation;
    this.isGroup = isGroup;
    this.selectedMember = selectedMember;
    this.LoadViewByIndexMap.get(event)();
  }

  setSelectedStyleClass(rank: number) {
    this.otherMembers.forEach((item) => {
      item.styleClass = this.otherMembers.indexOf(item) == rank ? 'selectedMenu' : '';
    });
  }

  toTitleCase(str: string): string {
    if (str == null) return '';
    return str
      .toLowerCase()
      .split(' ')
      .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ');
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1000;
    options.height = 700;
    return options;
  }

  onScroll(event) {
    const element = event.target as HTMLElement;
    if (Math.abs(element.scrollHeight - element.scrollTop - element.clientHeight) <= 30) this.loadConversations();
  }

  loadConversations(): void {
    if (this.loading || this.noMoreConversations) return;
    this.loading = true;
    this.page++;
    this.getRecentConversations(this.page, true);
  }

  async handleResults(results: any) {
    this.conversationService.currentMemberConversations = [];
    this.conversations = [];
    this.page = 1;
    this.noMoreConversations = false;
    await this.updateConversations(false, results, 1);
  }

  ngOnDestroy() {
    if (this.searchSubscription) {
      this.searchSubscription.unsubscribe();
    }
  }

  private async updateConversations(recalculateScrollHeight: boolean, data, page: number) {
    this.updateWindowDisplayProperties(recalculateScrollHeight, data);
    this.loading = false;
    const promises = data.map(async (conversation) => {
      if (conversation.image != null) {
        await this.conversationService.getImageBlobPath(conversation);
      }
      if (conversation.lastMessage != null) {
        this.setLastMessageSenderName(conversation);
      }
      if (conversation.members.length == 1 && conversation.group == false) {
        conversation.name = this.currentMember.name;
      }
      if (conversation.members.length == 2 && conversation.group == false) {
        for (const conversationMember of conversation.members) {
          if (conversationMember.id !== this.currentMember.id) {
            conversation.name = conversationMember.name;
            conversation.image = await this.getConversationImage(conversationMember.member.image);
          }
        }
      }

      return {
        label: this.toTitleCase(conversation.name),
        image: conversation.image != null ? conversation.image.blobPath : null,
        lastMessage: !this.isCurrentMemberLeftMemberOfConversation(conversation)
          ? conversation.lastMessage != null
            ? conversation.lastMessage
            : ''
          : 'You : left conversation',
        group: conversation.group,
        seen: conversation.seen,
        conversation,
        command: () => {
          this.onTabChange(0, conversation, true, null);
        },
      };
    });

    this.conversations = await Promise.all(promises);
    this.updateCurrenMemberConversations(page);
    this.conversations = this.conversationService.currentMemberConversations;
    this.updateFilteredConversations();
  }

  private updateWindowDisplayProperties(recalculateScrollHeight: boolean, data) {
    if (this.chatList && recalculateScrollHeight) {
      this.chatList.nativeElement.scrollTop =
        this.chatList.nativeElement.scrollHeight - this.previousScrollHeightMinusTop;
    }
    if (data.length == 0) {
      this.noMoreConversations = true;
    }
  }

  private updateCurrenMemberConversations(page: number) {
    if (this.conversations.length > 0) {
      const start = (page - 1) * this.size;
      const end = start + this.conversations.length;

      if (this.conversationService.currentMemberConversations.length >= end) {
        for (let i = 0; i < this.conversations.length; i++) {
          this.conversationService.currentMemberConversations[start + i] = this.conversations[i];
        }
      } else {
        for (let i = 0; i < this.conversations.length; i++) {
          if (start + i < this.conversationService.currentMemberConversations.length) {
            this.conversationService.currentMemberConversations[start + i] = this.conversations[i];
          } else {
            this.conversationService.currentMemberConversations.push(this.conversations[i]);
          }
        }
      }
    }
  }

  private getChatBotConversation() {
    if (typeof this.conversationService?.getChatBotConversation === 'function') {
      this.conversationService.getChatBotConversation(this.currentMember.id).subscribe((result) => {
        this.chatBotConversation = result;
      });
    }
  }

  openChatBot() {
    this.onTabChange(0, this.chatBotConversation, false, null);
  }
}
