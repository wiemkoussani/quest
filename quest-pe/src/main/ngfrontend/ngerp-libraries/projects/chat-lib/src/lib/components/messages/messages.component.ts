import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  HostListener,
  Inject,
  Input,
  OnDestroy,
  OnInit,
  Output,
  QueryList,
  Renderer2,
  ViewChild,
  ViewChildren,
  ViewContainerRef,
} from '@angular/core';
import { UntypedFormControl, UntypedFormGroup } from '@angular/forms';
import { isNil } from 'lodash';
import { noop, Observable, of } from 'rxjs';
import {
  ChatMessageTypeEnum,
  Conversation,
  Message,
  MessageDocument,
  MessageReaction,
  MessageSeen,
  NotificationStatusEnum,
} from 'models-lib';
import { FroalaEditorDirective } from 'angular-froala-wysiwyg';
import { MenuItem } from 'primeng/api';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { AddMemberComponent } from '../add-member/add-member.component';
import { saveAs } from 'file-saver';
import { MenubarSub } from 'primeng/menubar';
import Tribute from 'tributejs';
import { filter, map } from 'rxjs/operators';
import { MessageDocumentsComponent } from '../message-documents/message-documents.component';
import {
  DocumentPreviewComponent,
  AuditComponent,
  MEDIUM,
  MessageRefDirective,
  NotificationServiceInterface,
  SharedAuditServiceInterface,
  UploadServiceInterface,
} from 'utils-lib';
import { GroupDetailsComponent } from '../group-details/group-details.component';
import { formatDate } from '@angular/common';
import { ConversationServiceInterface } from '../../interfaces/conversation.service.interface';
import SockJS from 'sockjs-client';
import { Client, IMessage } from '@stomp/stompjs';
import { globalMessageServiceInterface } from '../../interfaces/global-message-service.interface';

@Component({
  selector: 'app-messages',
  templateUrl: './messages.component.html',
  styleUrls: ['./messages.component.css'],
})
export class MessagesComponent extends AuditComponent implements OnInit, OnDestroy, AfterViewInit {
  @Input() isGroup: boolean;
  @Input() conversation: any;
  @Input() height: string;
  @Input() values: any;
  @Input() content: Text = new Text('');
  @Input() selectedMember: any;

  @Output() plainText: EventEmitter<string> = new EventEmitter();
  @Output() ContentChanged: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() documentDeleteEvent: EventEmitter<any> = new EventEmitter<any>();
  @Output() conversationModified = new EventEmitter<string>();

  @ViewChild('component', { read: ViewContainerRef, static: true }) component: ViewContainerRef;
  @ViewChild('menu', { read: ViewContainerRef, static: true }) menu: MenubarSub;
  @ViewChild('froalaTextarea', { static: false }) froalaTextarea: ElementRef;

  @ViewChildren(MessageRefDirective) messageRefs: QueryList<MessageRefDirective>;
  @ViewChildren('scrollDiv', { read: ElementRef }) messageContainer: QueryList<ElementRef>;
  @ViewChildren(FroalaEditorDirective) froalaEditors: QueryList<any>;

  tribute: Tribute<any>;
  messages: Observable<Array<Message>> = of([]);
  currentMember: any;
  msg: Message = new Message();
  dialogContent: string = '';
  groupMembers: any[] = [];
  membersLogin: string[] = [];
  documents: any[] = [];
  isGroupConversation: boolean;
  addedMemberMsg: Message = new Message();
  conversationEdited: Message = new Message();
  conversationConfig: MenuItem[];
  groupConversationConfig: MenuItem[];
  groupConversationConfigForLeftMember: MenuItem[];
  messageSentOptions: MenuItem[];
  messageReceivedOptions: MenuItem[];
  emojis: MenuItem[];
  selectedItems: any[] = [];
  membersNames = [];
  froalaOptions: Object;
  msgReaction: MessageReaction = new MessageReaction();
  form: UntypedFormGroup;
  display: boolean = false;
  selectedMsg: any;
  currentConversation: Conversation;
  searchInputDisplay = false;
  searchWord: string = '';
  searchedMessagesCount: number;
  searchMessagesResult: Message[];
  searchArrowIndex: number = 0;
  scrollMessageId: number = -1;
  searchMode: boolean = false;
  showScrollButton = false;
  conversationMuted: boolean = false;
  showSeenContactsList: boolean = false;
  seenContactsList: string[] = [];
  isLastMessageFromCurrentMember: boolean;
  countSeen: number;
  lastSeen: string;
  currentMemberLeftGroup: boolean = false;
  msgToReply: any;
  isResponse = false;
  leftMemberMsg: Message = new Message();
  deleteMemberMsg: Message = new Message();
  deletedDocs: any[] = [];
  i: number = 0;
  endIndex = -24;
  PAGE_SIZE = 25;
  loading: boolean = false;
  translationData: any;
  leftGroup: boolean = false;
  previousHeight: number = 0;
  currentConversationImage: any;
  isEditing = false;
  isTyping = false;
  muteDelay: string;
  displayDialog = false;
  conversationMembers: any[] = [];
  typingMemberName: string;
  resizedStateMap = new Map<number, boolean>();
  conversationMembersAndLeftMembers = [];
  stompClient: Client;
  ws: SockJS;

  constructor(
    @Inject('ConversationService') private conversationService: ConversationServiceInterface,
    @Inject('NotificationService') private notificationService: NotificationServiceInterface,
    @Inject('UploadService') private uploadService: UploadServiceInterface,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Inject('TranslateService') private translate: any,
    @Inject('CONFIG_WEBSOCKET') private CONFIG_WEBSOCKET: any,
    @Inject('CHAT_VIEW_CONFIG') private CHAT_VIEW_CONFIG: any,
    @Inject('SharedAuditService') sharedService: SharedAuditServiceInterface,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.translate.get('CHAT').subscribe((res) => (this.translationData = res));
    this.form = new UntypedFormGroup({
      formModel: new UntypedFormControl(),
    });
  }

  ngOnInit(): void {
    this.conversationService.getCurrentMember().subscribe(async (res) => {
      this.currentMember = res;
      this.getCurrentConversation();
      this.setGroupConversation();
      this.markChatMessagesAsSeen();
      await this.loadMembersImages();
      this.initializeMenus();
      this.initializeFroala();
      this.sendSeenEvent();
      if (this.currentMemberLeftGroup) {
        this.ws.close();
      }
    });
  }

  ngAfterViewInit() {
    this.checkAndExecute();
    this.messageContainer.changes.subscribe(() => this.checkAndExecute());
    super.ngAfterViewInit();
  }
  private checkAndExecute() {
    const container = this.messageContainer.first?.nativeElement;
    if (container) {
      container.scrollTop = container.scrollHeight;
    }
  }

  getFileType(fileUrl: string): string {
    const fileExtension = fileUrl.split('.').pop().toLowerCase();
    switch (fileExtension) {
      case 'jpg':
      case 'jpeg':
      case 'png':
      case 'gif':
        return 'IMAGE';
      case 'pdf':
        return 'PDF';
      case 'doc':
      case 'docx':
        return 'DOCUMENT';
      default:
        return 'UNKNOWN';
    }
  }

  isImageResized(documentId: number): boolean {
    return this.resizedStateMap.get(documentId) || false;
  }

  toggleImageSize(documentId: number): void {
    const currentResizedState = this.resizedStateMap.get(documentId) || false;
    this.resizedStateMap.set(documentId, !currentResizedState);
  }

  getCurrentConversation() {
    if (this.conversation != undefined) {
      this.currentConversation = this.conversation;
    }
    this.setCurrentMemberLeftGroup();
    this.setCurrentConversationImage();
    this.setMuted();
  }

  markChatMessagesAsSeen() {
    this.notificationService.markChatMessagesAsSeen().subscribe(() => {
      this.notificationService.updateChatMessagesNumber(0);
    });
  }

  setGroupConversation() {
    this.isGroupConversation = this.isGroup;
  }

  getSenderBlobPath(image: any): any {
    this.conversationService.getMemberImageBlobPath(image);
    return image;
  }

  async loadMembersImages() {
    if (this.currentMember.member.image) {
      await this.conversationService.getMemberImageBlobPath(this.currentMember.member.image);
    }

    if (isNil(this.currentConversation.group) || !this.currentConversation.group) {
      if (this.currentConversation.members.length == 1) {
        this.selectedMember = { ...this.currentMember };
      }
      if (this.currentConversation.members.length == 2) {
        if (this.currentConversation.members[0].id != this.currentMember.id) {
          this.selectedMember = this.currentConversation.members[0];
        } else {
          this.selectedMember = this.currentConversation.members[1];
        }
      }
    } else {
      await this.getCurrentGroupConversationImage();
    }
    await this.getCurrentConversationMembersImage();
    await this.connectToChat();
  }

  async getCurrentConversationMembersImage() {
    this.conversationMembersAndLeftMembers = [
      ...this.currentConversation.members,
      ...this.currentConversation.leftMembers,
    ];

    for (let member of this.conversationMembersAndLeftMembers) {
      if (member.id != this.currentMember.id) {
        this.selectedMember = member;
        if (member.image != null && member.image.blobPath == null) {
          await this.conversationService.getMemberImageBlobPath(this.selectedMember.image);
        }
      } else {
        if (this.currentMember.member.image != null && this.currentMember.member.image.blobPath == null) {
          member.image.blobPath = this.currentMember.member.image.blobPath;
        }
      }
      this.conversationMembers.push(member);
    }
  }

  async getCurrentGroupConversationImage() {
    if (this.currentConversation.image !== null) {
      await this.conversationService.getMemberImageBlobPath(this.currentConversation.image);
      this.currentConversationImage = this.currentConversation.image.blobPath;
    }
  }

  initializeFroala() {
    this.membersNames = this.currentConversation.members.map((member) => ({
      key: member.name,
      value: member.name,
      id: member.id,
    }));
    this.membersNames = this.membersNames.filter((member) => member.id !== this.currentMember.id);
    let self = this;
    this.tribute = new Tribute({
      values: this.membersNames,
      selectTemplate(item) {
        self.selectedItems.push(item.original);
        return `<span class="fr-deletable fr-tribute" contenteditable="false" style="background-color:gray">@${item.original.key}</a><a class="mentioned-user" style="display: none">${item.original.id}</a></span>`;
      },
      menuItemTemplate(item) {
        return item.string;
      },
    });
    this.froalaOptions = {
      heightMin: 100,
      heightMax: 100,
      toolbarButtons: [
        'bold',
        'italic',
        'underline',
        'strikeThrough',
        '|',
        'embedly',
        'insertLink',
        'insertTable',
        'quickInsert',
        '|',
        'emoticons',
        'specialCharacters',
        'insertHR',
        'selectAll',
        'clearFormatting',
        '|',
        'spellChecker',
        'html',
        '|',
        'undo',
        'redo',
      ],
      quickInsertTags: [''],
      key: '8SXSJ1LHAFJVCXCLS==',
      placeholderText: 'New Message',
      events: {
        initialized: (e) => {
          const editor = e._editor;
          self.tribute.attach(editor.el);
          document.getElementById('froala-editor').addEventListener('tribute-replaced', (e) => {
            console.log(e);
          });

          editor.events.on('keydown', async (e) => {
            if (e.which == 13 && self.tribute.isActive) {
              return false;
            } else if (e.keyCode === 13 && e.ctrlKey) {
              editor.html.insert('<br>', true);
              e.preventDefault();
              e.stopPropagation();
            } else if (e.keyCode === 13) {
              e.preventDefault();
              let currentContent = editor.html.get();
              await self.sendMsg(currentContent);
              setTimeout(() => {
                if (currentContent === editor.html.get()) {
                  editor.html.set('');
                }
              }, 0);
            }
          });
        },
      },
      attribution: false,
    };
  }

  initializeMenus() {
    const memberActions = [
      {
        icon: 'pi pi-users',
        label: this.translationData.MEMBERS,
        command: () => this.show('Members'),
        visible: this.CHAT_VIEW_CONFIG.VIEW_CONVERSATION_MEMBERS && !this.currentConversation.chatBot,
      },
      {
        icon: 'pi pi-paperclip',
        label: this.translationData.DOCUMENTS,
        command: () => this.show('documents'),
        visible: this.CHAT_VIEW_CONFIG.MESSAGE_DOCUMENTS && !this.currentConversation.chatBot,
      },
      {
        icon: 'pi pi-plus',
        label: this.translationData.ADD_MEMBER,
        command: () => this.show('selectMember', 'add'),
        visible: this.CHAT_VIEW_CONFIG.ADD_MEMBER && !this.currentConversation.chatBot,
      },
      {
        icon: 'pi pi-trash',
        label: this.translationData.DELETE_CONVERSATION,
        command: () => this.show('deleteConversation'),
        visible: this.CHAT_VIEW_CONFIG.DELETE_CONVERSATION,
      },
      {
        icon: this.conversationMuted ? 'pi pi-volume-up' : 'pi pi-volume-off',
        label: this.conversationMuted ? this.translationData.UNMUTE : this.translationData.MUTE,
        command: () => this.show(this.conversationMuted ? 'unmute' : 'mute'),
        visible: (this.conversationMuted || !this.conversationMuted) && !this.currentConversation.chatBot,
      },
    ];

    this.conversationConfig = [{ icon: 'pi pi-cog', items: memberActions }];

    this.messageReceivedOptions = [
      {
        icon: 'pi pi-arrow-up',
        label: this.translationData.TRANSFER,
        command: () => this.show('selectMember', 'transfer'),
        visible: this.CHAT_VIEW_CONFIG.TRANSFER,
      },
      { icon: 'pi pi-comments', label: this.translationData.REPLY, command: () => this.show('reply') },
    ];

    this.emojis = [
      {
        icon: 'fa fa-thumbs-up fa-1x',
        command: () => {
          this.saveReaction('Like');
        },
      },
      {
        icon: 'fa fa-heart fa-1x',
        command: () => {
          this.saveReaction('Heart');
        },
      },
      {
        icon: 'fa fa-check fa-1x',
        command: () => {
          this.saveReaction('Check');
        },
      },
      {
        icon: 'fa fa-smile-o fa-1x',
        command: () => {
          this.saveReaction('Smile');
        },
      },
      {
        icon: 'far fa-laugh fa-1x',
        command: () => {
          this.saveReaction('Laugh');
        },
      },
      {
        icon: 'fa fa-meh-o fa-1x',
        command: () => {
          this.saveReaction('Unsatisfied');
        },
      },
      {
        icon: 'fa fa-frown-o fa-1x',
        command: () => {
          this.saveReaction('Sad');
        },
      },
    ];

    const messageSentOptions = [
      {
        icon: 'pi pi-arrow-up',
        label: this.translationData.TRANSFER,
        command: () => this.show('selectMember', 'transfer'),
        visible: this.CHAT_VIEW_CONFIG.TRANSFER,
      },
      { icon: 'pi pi-comments', label: this.translationData.REPLY, command: () => this.show('reply') },
      { icon: 'pi pi-trash', label: this.translationData.DELETE_MSG, command: () => this.removeMsg() },
      { icon: 'pi pi-pencil', label: this.translationData.EDIT_MSG, command: () => this.editMsg() },
    ];

    this.messageSentOptions = [...messageSentOptions];

    const groupActions = [
      ...memberActions,
      {
        icon: 'pi pi-pencil',
        label: this.translationData.MODIFY_GROUP_INFORMATION,
        command: () => this.show('modifyGroupInformation'),
        visible: this.CHAT_VIEW_CONFIG.GROUP_DETAILS,
      },
      {
        icon: 'pi pi-user-minus',
        label: this.translationData.DELETE_MEMBER,
        command: () => this.show('RetirerMembre'),
        visible: this.currentConversation.currentMemberAdmin && this.CHAT_VIEW_CONFIG.DELETE_MEMBER,
      },
      {
        icon: 'pi pi-user-minus',
        label: this.translationData.LEAVE_GROUP,
        command: () => this.show('QuitterGroupe'),
        visible: this.CHAT_VIEW_CONFIG.LEAVE_GROUP,
      },
    ];

    this.groupConversationConfig = [{ icon: 'pi pi-cog', items: groupActions }];

    this.groupConversationConfigForLeftMember = [
      {
        icon: 'pi pi-cog',
        items: [
          {
            icon: 'pi pi-paperclip',
            label: this.translationData.DOCUMENTS,
            command: () => this.show('documents'),
            visible: this.CHAT_VIEW_CONFIG.MESSAGE_DOCUMENTS,
          },
          {
            icon: 'pi pi-trash',
            label: this.translationData.DELETE_CONVERSATION,
            command: () => this.show('deleteConversation'),
            visible: this.CHAT_VIEW_CONFIG.DELETE_CONVERSATION,
          },
        ],
      },
    ];
  }

  show(component: string, param?: string): void {
    const data: any = { conversation: this.currentConversation };
    switch (component) {
      case 'selectMember':
        switch (param) {
          case 'transfer':
            data.from = 'transfer';
            data.msg = { ...this.selectedMsg };
            data.currentMemberId = this.currentMember.id;
            this.openAddMemberWindow(data, this.translationData.TRANSFER);
            break;

          case 'add':
            data.from = 'add';
            this.openAddMemberWindow(data, this.translationData.ADD_MEMBER);
            break;
        }
        break;

      case 'reply':
        this.selectMessageToReply();
        break;

      case 'Members':
        data.from = 'members';
        this.openAddMemberWindow(data, this.translationData.Members);
        break;

      case 'QuitterGroupe':
        this.leaveGroupConversation();
        break;

      case 'RetirerMembre':
        data.from = 'removeMember';
        this.openRemoveMemberWindow(data);
        break;

      case 'documents':
        this.openDocumentsWindow();
        break;

      case 'deleteConversation':
        this.deleteConversation();
        break;

      case 'modifyGroupInformation':
        this.openGroupDetailsWindow();
        break;

      case 'mute':
        this.showDialog();
        break;

      case 'unmute':
        this.unmuteConversation();
        break;
    }
  }

  openAddMemberWindow = (data: any, title: string): void => {
    this.windowService.openWindowDeprecated(AddMemberComponent, data, { width: 500, title }).then((window) => {
      window.onDataChange.subscribe((res) => {
        this.handleAddMemberWindowResult(res, data.from);
      });
    });
  };
  handleAddMemberWindowResult = (res: any, from: string): void => {
    this.currentConversation = res.conversation;
    switch (from) {
      case 'transfer':
        this.handleTransferResult(res);
        break;

      case 'add':
        this.handleAddResult(res);
        break;
    }
  };

  handleTransferResult = (res: any): void => {
    this.currentConversation = res.conversation;
    if (this.currentConversation.image != null) this.currentConversation.image.blobPath = this.currentConversationImage;
    this.endIndex = 0;
    this.loadChat(this.endIndex);
  };

  handleAddResult = (res: any): void => {
    this.currentConversation = res.conversation;
    this.setCurrentConversationImage();
    if (!res.fromDirectConvers) {
      this.addedMemberMsg.conversation = res.conversation.id;
      this.addedMemberMsg.sender = { ...this.currentMember };
      this.addedMemberMsg.deleted = false;
      this.addedMemberMsg.type = ChatMessageTypeEnum.ADD_MEMBER;
      this.addedMemberMsg.membersUpdates = [];
      res.selectedMembers.forEach((member) => {
        this.addedMemberMsg.membersUpdates.push({ ...member });
      });
      this.addedMemberMsg.mentions = null;
      this.sendMessageWithWebSocket(this.addedMemberMsg);

      this.addedMemberMsg.type = 'ADD_MEMBER';
    } else {
      this.messages = of([]);
      this.connectToChat().then();
    }
  };

  openRemoveMemberWindow(data: any): void {
    this.windowService
      .openWindowDeprecated(AddMemberComponent, data, {
        width: 500,
        title: this.translationData.DELETE_MEMBER,
      })
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.handleRemoveMemberWindowResult(res);
        });
      });
  }

  handleRemoveMemberWindowResult(res: any): void {
    let selectedMembersIds: number[] = [];
    let selectedMembersNames = '';

    res.selectedMembers.forEach((member) => {
      selectedMembersIds.push(member.id);
      selectedMembersNames += `${member.name},`;
    });

    selectedMembersNames = selectedMembersNames.slice(0, -1);

    this.confirmationDialogService
      .displayConfirmModal(`${this.translationData.ASK_TO_DELETE_MEMBERS} ${selectedMembersNames}?`)
      .subscribe(() => {
        const deleteMembersPromise = new Promise<string>((resolve, reject) => {
          this.conversationService
            .deleteMultipleMembersFromGroupConversation(
              this.currentConversation.id,
              selectedMembersIds,
              this.currentMember.id,
            )
            .subscribe((data) => {
              this.currentConversation = data;
              this.currentMemberLeftGroup = this.currentConversation.currentMemberLeftGroup;
              this.setCurrentConversationImage();
            });

          setTimeout(() => {
            const isSuccess = true;
            isSuccess ? resolve('Promise resolved successfully.') : reject('Promise rejected due to some error.');
          }, 2000);
        });

        deleteMembersPromise
          .then(() => {
            this.deleteMemberMsg.conversation = this.currentConversation.id;
            this.deleteMemberMsg.sender = { ...this.currentMember };
            this.deleteMemberMsg.deleted = false;
            this.deleteMemberMsg.type = ChatMessageTypeEnum.DELETE_MEMBER;
            this.deleteMemberMsg.mentions = null;
            this.deleteMemberMsg.membersUpdates = [];
            res.selectedMembers.forEach((member) => {
              this.deleteMemberMsg.membersUpdates.push({ ...member });
            });
            this.sendMessageWithWebSocket(this.deleteMemberMsg);

            this.deleteMemberMsg.type = 'DELETE_MEMBER';
          })
          .catch((error) => {
            console.error(error);
          });
      });
  }

  async connectToChat() {
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.unsubscribe(this.CONFIG_WEBSOCKET.SUBSCRIBE_URL + this.currentConversation.id);
      await this.stompClient.deactivate();
    }
    if (this.currentMemberLeftGroup) {
      this.endIndex = 0;
      this.loading = true;
      this.loadChat(this.endIndex);
      this.scrollToBottom();
    } else {
      this.endIndex = 0;
      this.loading = true;
      this.loadChat(this.endIndex).then(() => {
        this.scrollToBottom();
      });
      console.log('connecting to chat...');
      this.ws = new WebSocket(this.CONFIG_WEBSOCKET.CONNECT_URL);

      // this.stompClient = Stomp.over(this.ws);
      // this.stompClient.connect({ }, (frame: string) => {
      //   console.log(`connected to: ${frame}`);
      //   this.stompClient.subscribe(
      //     this.CONFIG_WEBSOCKET.SUBSCRIBE_URL + this.currentConversation.id,
      //     (response: any) => {
      //       this.endIndex = 0;
      //       let messageObj = JSON.parse(response.body);
      //       if (messageObj?.memberTyping) {
      //         this.handleReceivedTypingMessage(messageObj);
      //       } else if (messageObj?.reactions?.length > 0 || messageObj?.edited || messageObj?.deleted) {
      //         this.updateMessage(messageObj);
      //       } else if (messageObj?.dateOfSight) {
      //         this.updateSeenStatus(messageObj);
      //       } else {
      //         this.addMessage(messageObj);
      //       }
      //       this.sendConversationEvent(this.currentConversation.id, true);
      //     },
      //     (error: any) => this.errorCallBack(error),
      //   );
      // });
      this.stompClient = new Client({
        webSocketFactory: () => this.ws,
        forceBinaryWSFrames: true,
        appendMissingNULLonIncoming: true,
        debug: (str: string) => {
          console.log(str);
        },
        onConnect: (frame) => {
          console.log(`connected to: ${frame}`);
          this.stompClient.subscribe(
            this.CONFIG_WEBSOCKET.SUBSCRIBE_URL + this.currentConversation.id,
            (response: IMessage) => {
              this.endIndex = 0;
              const messageObj = JSON.parse(response.body);
              if (messageObj?.memberTyping) {
                this.handleReceivedTypingMessage(messageObj);
              } else if (messageObj?.reactions?.length > 0 || messageObj?.edited || messageObj?.deleted) {
                this.updateMessage(messageObj);
              } else if (messageObj?.dateOfSight) {
                this.updateSeenStatus(messageObj);
              } else {
                this.addMessage(messageObj);
              }
              this.sendConversationEvent(this.currentConversation.id, true);
            },
          );
        },
        onStompError: (error) => this.errorCallBack(error),
      });
      this.stompClient.activate();
    }
  }

  errorCallBack(error) {
    console.log(`errorCallBack -> ${error}`);
    setTimeout(() => this.connectToChat(), 5000);
  }

  async loadChat(index, conversId?): Promise<void> {
    new Promise<void>(async (resolve, reject) => {
      try {
        let allMessages: Array<Message>;
        let mgs: Array<any> = await this.conversationService
          .loadMessages(index, this.PAGE_SIZE, conversId ?? this.currentConversation.id, this.currentMember.id)
          .toPromise();
        mgs.sort((a, b) => (a.sendingTime > b.sendingTime ? 1 : -1));
        await this.processMessages(mgs);

        if (this.endIndex != 0) {
          this.messages.subscribe((msg) => {
            allMessages = msg as Array<Message>;
            for (let message of allMessages) {
              if (!mgs.some((existingMsg) => existingMsg.id === message.id)) {
                mgs.push(message);
              }
            }
            mgs.sort((a, b) => (a.sendingTime > b.sendingTime ? 1 : -1));
            this.messages = of(mgs);
          });
        } else {
          this.messages = of(mgs);
          this.setIsLastMessageFromCurrentMember(mgs);
          this.seenMembers(mgs);
        }

        this.loading = false;
        resolve();
      } catch (error) {
        console.error('Error loading messages:', error);
        reject(error);
      }

      this.getCurrentConversationFromService(this.currentConversation.id);
    });
  }

  isDifferentDate(messages: any[], index: number): boolean {
    if (index === 0) {
      return true;
    }

    const prevDate = new Date(messages[index - 1].sendingTime).toLocaleDateString('en-GB');
    const currentDate = new Date(messages[index].sendingTime).toLocaleDateString('en-GB');

    return prevDate !== currentDate;
  }

  formatDateForDisplay(sendingTime: number): string {
    const currentDate = new Date();
    const messageDate = new Date(sendingTime);

    if (this.isSameDay(currentDate, messageDate)) {
      return this.translationData.TODAY;
    } else if (this.isSameDay(new Date(currentDate.getTime() - 24 * 60 * 60 * 1000), messageDate)) {
      return this.translationData.YESTERDAY;
    }
    return formatDate(messageDate, 'dd/MM/yyyy', 'en-GB');
  }

  getReactions(msg: any): any[] {
    const reactions = [];
    const reactionMap = new Map<string, any[]>();

    msg.reactions.forEach((reaction) => {
      const { member, reaction: reactionType } = reaction;
      const members = this.toTitleCase(member.name);

      if (!reactionMap.has(reactionType)) {
        reactionMap.set(reactionType, []);
      }

      reactionMap.get(reactionType).push(members);
    });

    reactionMap.forEach((members, reactionType) => {
      if (members.length > 0) {
        reactions.push({
          reaction: reactionType,
          count: members.length,
          members: members.join(' \n '),
        });
      }
    });

    return reactions;
  }

  toTitleCase(str: string): string {
    return str
      .toLowerCase()
      .split(' ')
      .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ');
  }

  sendConversationEvent(conversationId: number, open: boolean) {
    const openConversationMessage: any = {
      memberId: this.currentMember.id,
      conversationId,
      open,
    };
    this.stompClient.publish({
      destination: this.CONFIG_WEBSOCKET.OPENED_CONVERSATION_URL + conversationId,
      body: JSON.stringify(openConversationMessage),
    });
  }

  sendTypingEvent(conversationId: number) {
    const typingMessage: TypingMessage = {
      memberId: this.currentMember.id,
      conversationId: this.currentConversation.id,
      memberTyping: true,
      typingMemberName: this.currentMember.name,
    };
    this.stompClient.publish({
      destination: this.CONFIG_WEBSOCKET.TYPING_URL + conversationId,
      body: JSON.stringify(typingMessage),
    });
  }

  sendSeenEvent() {
    if (!this.hasCurrentMemberSeenTheMessage()) {
      const messageSeen: MessageSeen = {
        memberId: this.currentMember.id,
        dateOfSight: new Date().getTime(),
      };
      this.stompClient.publish({
        destination: this.CONFIG_WEBSOCKET.SEEN_URL + this.conversation.id,
        body: JSON.stringify(messageSeen),
      });
    }
  }

  handleReceivedTypingMessage(receivedTypingMessage: TypingMessage) {
    if (receivedTypingMessage.memberId && receivedTypingMessage.memberId !== this.currentMember.id) {
      this.showTypingIndicator();
      this.showTypingMemberName(receivedTypingMessage.typingMemberName);
      setTimeout(() => this.hideTypingIndicator(), 1000);
    }
  }

  showTypingMemberName(memberName: string) {
    this.typingMemberName = memberName;
  }

  showTypingIndicator() {
    this.isTyping = true;
  }

  hideTypingIndicator() {
    this.isTyping = false;
  }

  triggerTypingEvent() {
    this.sendTypingEvent(this.currentConversation.id);
  }

  sendMsg(content?) {
    let ids;
    let msgToSend;
    let msgContent = this.dialogContent.replace(/<a\s+href=/g, '<a target="_blank" href=');
    this.dialogContent = '';
    const parser = new DOMParser();
    const parsedDialogContent = parser.parseFromString(msgContent, 'text/html');
    const parsedContent = parser.parseFromString(content, 'text/html');
    const plainDialogTextContent = parsedDialogContent.documentElement.textContent;
    const plainTextContent = parsedContent.documentElement.textContent;
    const isPlainTextContentEmojiOnly = /^[\p{Emoji}\s]+$/u.test(plainTextContent);
    const isPlainDialogTextContentEmojiOnly = /^[\p{Emoji}\s]+$/u.test(plainDialogTextContent);
    const isDialogContentNotWhiteSpace = msgContent.replace(/&nbsp;/g, '').trim() !== '';

    let replyMsgImage: any;
    if (
      (msgContent != '' && plainDialogTextContent.replace(/\s/g, '') != '') ||
      (isPlainTextContentEmojiOnly && isDialogContentNotWhiteSpace) ||
      (isPlainDialogTextContentEmojiOnly && isDialogContentNotWhiteSpace) ||
      this.documents.length > 0
    ) {
      if (msgContent !== '') ids = this.getMentionedMembersIds();
      if (this.isEditing) msgToSend = this.createEditMsg(msgContent, ids);
      else if (this.isResponse) msgToSend = this.createReplyMsg(msgContent, ids);
      else msgToSend = this.createMsg(msgContent, ids);
      let image = { ...msgToSend.sender.member.image };
      msgToSend.sender.member.image = null;
      if (msgToSend.message) {
        replyMsgImage = { ...msgToSend.message.sender.member.image };
        msgToSend.message.sender.member.image = null;
      }
      this.sendMessageWithWebSocket(msgToSend);
      msgToSend.sender.member.image = image;
      if (msgToSend.message) {
        msgToSend.message.sender.member.image = replyMsgImage;
      }
    } else if (
      (content != null && content != '' && plainTextContent.replace(/\s/g, '') != '') ||
      this.documents.length > 0
    ) {
      let searchStr = '<p><br></p>';
      if (content !== '') ids = this.getMentionedMembersIds();
      if (content.endsWith(searchStr)) {
        const lastIndexOfNewLine: number = content.lastIndexOf(searchStr);
        content = content.slice(0, lastIndexOfNewLine) + content.slice(lastIndexOfNewLine + searchStr.length);
      }
      if (this.isResponse) msgToSend = this.createReplyMsg(content, ids);
      else msgToSend = this.createMsg(content, ids);
      let image = { ...msgToSend.sender.member.image };
      msgToSend.sender.member.image = null;
      if (msgToSend.message) {
        replyMsgImage = { ...msgToSend.message.sender.member.image };
        msgToSend.message.sender.member.image = null;
      }
      this.sendMessageWithWebSocket(msgToSend);
      msgToSend.sender.member.image = image;
      if (msgToSend.message) {
        msgToSend.message.sender.member.image = replyMsgImage;
      }
    }
    this.reinitializeFroala();
  }

  createReplyMsg(msgContent, ids): Message {
    let replyMsg = new Message();
    replyMsg.deleted = false;
    replyMsg.sender = { ...this.currentMember };
    replyMsg.content = msgContent !== '' ? msgContent : null;
    replyMsg.mentions = ids && ids.length > 0 ? this.findMembersById(ids) : [];
    replyMsg.documents = this.documents.map((document) => new MessageDocument(document));
    replyMsg.conversation = this.currentConversation.id;
    replyMsg.message = { ...this.selectedMsg };
    replyMsg.message.documents.forEach((item) => {
      item.document.blobPath = null;
    });
    replyMsg.message.sender = { ...this.selectedMsg.sender };
    replyMsg.type = ChatMessageTypeEnum.OTHER;
    return replyMsg;
  }

  createEditMsg(msgContent, ids): Message {
    let editMsg: any;
    editMsg = { ...this.selectedMsg };
    editMsg.sender.image = null;
    if (msgContent !== '') {
      if (ids != undefined) editMsg.mentions = this.findMembersById(ids);
      editMsg.content = msgContent;
    } else editMsg.content = null;
    if (this.documents.length > 0) {
      this.documents.forEach((document) => editMsg.documents.push(new MessageDocument(document)));
    } else editMsg.documents = [];
    editMsg.edited = true;
    return editMsg;
  }

  createMsg(msgContent, ids): Message {
    let msg = new Message();
    let sender = { ...this.currentMember };
    msg.sender = sender;
    msg.deleted = false;
    msg.mentions = ids && ids.length > 0 ? this.findMembersById(ids) : [];
    msg.content = msgContent !== '' ? msgContent : null;
    msg.documents = this.documents.map((document) => new MessageDocument(document));
    msg.conversation = this.currentConversation.id;
    msg.type = ChatMessageTypeEnum.OTHER;
    return msg;
  }

  reinitializeFroala() {
    this.isResponse = false;
    this.msgToReply = null;
    this.documents.length = 0;
    this.msg.documents = [];
    this.isEditing = false;
    const frElement = this.elementRef.nativeElement.querySelector('.fr-box.fr-basic .fr-element');
    this.renderer.setProperty(frElement, 'innerHTML', '<span></span>');
    this.scrollToBottom();
  }

  sendMessageWithWebSocket(msg) {
    this.stompClient.publish({
      destination: this.CONFIG_WEBSOCKET.SEND_URL + this.currentConversation.id,
      body: JSON.stringify(msg),
    });
  }

  getIndicesOf(searchStr, str, caseSensitive) {
    let searchStrLen = searchStr.length;
    if (searchStrLen == 0) {
      return [];
    }
    let startIndex = 0,
      index,
      indices = [];
    if (!caseSensitive) {
      str = str.toLowerCase();
      searchStr = searchStr.toLowerCase();
    }
    while ((index = str.indexOf(searchStr, startIndex)) > -1) {
      indices.push(index);
      startIndex = index + searchStrLen;
    }
    return indices;
  }

  cancelModifyMsg() {
    this.isEditing = false;
    this.dialogContent = '';
  }

  downloadFile(fileId, fileName) {
    this.uploadService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
    });
  }

  getSelectedMsg(msg: any) {
    this.selectedMsg = msg;
  }

  removeMsg() {
    this.confirmationDialogService.displayConfirmModal(this.translationData.ASK_TO_DELETE_MSG).subscribe(() => {
      let msgToRemove = { ...this.selectedMsg };
      if (msgToRemove.documents != null) {
        for (let document of msgToRemove.documents) document.document.blobPath = null;
      }
      if (msgToRemove.message) {
        msgToRemove.message.documents.forEach((item) => {
          item.document.blobPath = null;
        });
      }
      msgToRemove.sender = { ...this.selectedMsg.sender };
      msgToRemove.sender.image = null;
      msgToRemove.deleted = true;
      this.sendMessageWithWebSocket(msgToRemove);
    });
  }

  editMsg() {
    if (this.selectedMsg.documents != null) {
      for (let document of this.selectedMsg.documents) document.document.blobPath = null;
    }

    this.dialogContent = this.selectedMsg.content;
    this.isEditing = true;
  }

  displaySearchInput() {
    this.searchInputDisplay = !this.searchInputDisplay;
  }

  searchMessages(searchWord) {
    if (searchWord.length > 0) {
      this.reInitializeSearch();
      this.searchMode = true;
      this.conversationService
        .searchMessagesByWord(searchWord, this.currentConversation.id, this.currentMember.id)
        .subscribe((result) => {
          this.searchedMessagesCount = result.length;
          this.searchMessagesResult = result.sort((a, b) => (a.sendingTime < b.sendingTime ? 1 : -1));
        });
    }
  }

  onScroll(event) {
    const element = event.target as HTMLElement;
    if (element.scrollTop === 0) {
      this.previousHeight = element.scrollHeight;
      this.endIndex += 25;
      this.loadChat(this.endIndex).then(() => {});
    }
    this.toggleScrollButton();
    this.sendSeenEvent();
  }

  selectMessageToReply() {
    this.msgToReply = { ...this.selectedMsg };
    this.isResponse = true;
  }

  dropReplyMsg() {
    this.msgToReply = null;
    this.isResponse = false;
  }

  viewFile(id: number, name: string) {
    this.windowService
      .openWindowDeprecated(
        DocumentPreviewComponent,
        { id, name },
        this.windowConfigService.createConfig(
          {
            width: 1000,
            title: '',
          },
          this.translationData.PREVIEW,
        ),
      )
      .then(() => {});
  }

  deleteFile(fileId: number) {
    this.documents.find((doc) => doc.id == fileId) ? this.deletedDocs.push(fileId) : noop();
    let index = this.documents.findIndex((d) => d.id == fileId);
    this.documents.splice(index, 1);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Document had been removed',
      'Success',
    );
    this.documentDeleteEvent.emit(this.deletedDocs);
  }

  getReactionClass(reaction: string): string {
    const reactionClassMap = {
      LIKE: 'fa fa-thumbs-up emoji-reaction-msg-rcvd',
      HEART: 'fa fa-heart emoji-reaction-msg-rcvd',
      CHECK: 'fa fa-check emoji-reaction-msg-rcvd',
      SMILE: 'fa fa-smile-o emoji-reaction-msg-rcvd',
      LAUGH: 'far fa-laugh emoji-reaction-msg-rcvd',
      UNSATISFIED: 'fa fa-meh-o emoji-reaction-msg-rcvd',
      DEFAULT: 'fa fa-frown-o emoji-reaction-msg-rcvd',
    };

    return reactionClassMap[reaction] ?? reactionClassMap.DEFAULT;
  }

  getCurrentMemberMessagesReactionClass(reaction: string): string {
    const reactionClassMap = {
      LIKE: 'fa fa-thumbs-up emoji-reaction-msg-sent',
      HEART: 'fa fa-heart emoji-reaction-msg-sent',
      CHECK: 'fa fa-check emoji-reaction-msg-sent',
      SMILE: 'fa fa-smile-o emoji-reaction-msg-sent',
      LAUGH: 'far fa-laugh emoji-reaction-msg-sent',
      UNSATISFIED: 'fa fa-meh-o emoji-reaction-msg-sent',
      DEFAULT: 'fa fa-frown-o emoji-reaction-msg-sent',
    };

    return reactionClassMap[reaction] ?? reactionClassMap.DEFAULT;
  }

  setCurrentConversationImage() {
    if (this.currentConversation.image != null) this.currentConversation.image.blobPath = this.currentConversationImage;
  }

  setCurrentMemberLeftGroup() {
    this.currentMemberLeftGroup = this.currentConversation.currentMemberLeftGroup;
  }

  getCurrentConversationFromService(conversationId) {
    this.conversationService.getConversationById(conversationId, this.currentMember.id).subscribe((conversation) => {
      this.currentConversation = conversation;
      this.setCurrentMemberLeftGroup();
      this.setCurrentConversationImage();
      this.setMuted();
      this.sendSeenEvent();
      if (this.currentMemberLeftGroup) {
        this.ws.close();
      }
    });
  }

  @HostListener('window:beforeunload', ['$event'])
  unloadNotification(): void {
    this.sendConversationEvent(this.currentConversation.id, false);
  }

  ngOnDestroy() {
    if (this.stompClient && this.stompClient.connected) {
      this.sendConversationEvent(this.currentConversation.id, false);
      this.stompClient.unsubscribe(this.CONFIG_WEBSOCKET.SUBSCRIBE_URL + this.currentConversation.id);
      this.stompClient.deactivate().then((r) => {});
    }
    this.ws.close();
  }

  getDialogContent(event) {
    this.dialogContent = event;
    this.triggerTypingEvent();
  }

  isContainingLink(message: string) {
    const urlRegex = /<a href=['"](.*?)['"]/;
    return message.match(urlRegex);
  }

  searchArrowUp() {
    let message = this.searchMessagesResult[this.searchArrowIndex];
    this.loadMessagesBySearch(message);
    this.searchArrowIndex++;
  }

  searchArrowDown() {
    if (this.searchArrowIndex == 0) {
      this.searchArrowIndex = this.searchedMessagesCount;
    } else {
      this.searchArrowIndex--;
    }
    let message = this.searchMessagesResult[this.searchArrowIndex - 1];
    this.loadMessagesBySearch(message);
  }

  isDownArrowDisabled() {
    return (
      this.searchWord == '' ||
      this.searchedMessagesCount == null ||
      this.searchedMessagesCount == 0 ||
      this.searchArrowIndex == 1
    );
  }

  isUpArrowDisabled() {
    return (
      this.searchWord == '' ||
      this.searchedMessagesCount == null ||
      this.searchedMessagesCount == 0 ||
      this.searchArrowIndex == this.searchedMessagesCount
    );
  }

  loadMessagesBySearch(message: Message) {
    this.conversationService
      .loadMessagesBySearchArrows(message.id, this.currentConversation.id, this.currentMember.id)
      .subscribe(async (result) => {
        let mgs: Array<Message> = result;
        mgs.sort((a, b) => (a.sendingTime > b.sendingTime ? 1 : -1));
        await this.processMessages(mgs);
        this.messages = of(mgs);
        this.scrollMessageId = message.id;
      });
  }

  scrollToMessage(message: Message) {
    if (message.id == this.scrollMessageId) {
      const messageRef = this.getMessageRefForMessage(message);
      if (messageRef !== undefined && messageRef !== null) {
        this.scrollToPosition(messageRef);
        this.scrollMessageId = -1;
      } else {
        setTimeout(() => this.scrollToMessage(message), 100);
      }
    }
  }

  scrollToPosition(messageRef: any) {
    const containerElement = this.messageContainer.first?.nativeElement;
    const messageRect = messageRef.elementRef.nativeElement.getBoundingClientRect();
    const scrollToPosition = messageRect.top + containerElement.scrollTop - containerElement.clientHeight / 2;
    containerElement.scrollTop = scrollToPosition - 220;
  }

  toggleScrollButton() {
    const container = this.messageContainer.first.nativeElement;
    if (container) {
      const isAtBottom = container.scrollHeight - container.scrollTop === container.clientHeight;
      this.showScrollButton = !isAtBottom;
    }
  }

  scrollToBottom() {
    if (this.searchMode) {
      this.resetSearch();
      this.endIndex = 0;
      this.loadChat(this.endIndex);
    }
    setTimeout(() => {
      const container = this.messageContainer.first?.nativeElement;
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    }, 1500);
  }

  scrollToEndButton() {
    if (this.searchMode) {
      this.resetSearch();
      this.endIndex = 0;
      this.loadChat(this.endIndex);
    } else {
      const container = this.messageContainer.first.nativeElement;
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    }
  }

  resetSearch() {
    this.searchMode = false;
    this.searchWord = null;
    this.searchInputDisplay = false;
    this.reInitializeSearch();
  }

  reInitializeSearch() {
    this.searchArrowIndex = 0;
    this.searchedMessagesCount = null;
  }

  cancelSearch() {
    this.endIndex = 0;
    this.loadChat(this.endIndex).then(() => {
      this.resetSearch();
      const container = this.messageContainer.first.nativeElement;
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    });
  }

  setMsgSenderImage(msg) {
    if (msg.sender.id === this.currentMember.id) {
      if (this.currentMember.member.image != null) msg.sender.image = this.currentMember.member.image;
    } else {
      msg.sender = this.conversationMembersAndLeftMembers.find((member) => member.id === msg.sender.id);
    }
  }

  async processMessages(messages: any[]) {
    for (const msg of messages) {
      this.setMsgSenderImage(msg);

      await this.processMessageDocuments(msg.documents);
      await this.processMessageDocuments(msg.message?.documents);
      this.processContentWithLink(msg.content);
      this.processContentWithLink(msg.message?.content);
    }
  }

  muteConversation() {
    const numericDelay = parseFloat(this.muteDelay);
    this.conversationMuted = !this.conversationMuted;
    this.conversationService
      .muteConversation(this.currentConversation.id, this.currentMember.id, this.conversationMuted, numericDelay)
      .subscribe();
    this.displayDialog = false;
    this.initializeMenus();
  }

  setMuted() {
    this.conversationMuted = this.currentConversation.conversationMuted;
    this.initializeMenus();
  }

  updateSeenStatus(messageSeen: MessageSeen) {
    this.currentConversation.membersSeenList.push(messageSeen);
    this.messages.subscribe((mgs) => {
      this.setIsLastMessageFromCurrentMember(mgs);
      this.seenMembers(mgs);
    });
  }

  setMembersSeenToNull() {
    this.currentConversation.membersSeenList = [];
  }

  hasMembersSeen() {
    if (this.currentConversation.membersSeenList != null) {
      let messageSeenList = this.currentConversation.membersSeenList;
      return messageSeenList.length > 0;
    }
    return false;
  }

  getTimeOfSeen() {
    for (let member of this.currentConversation.members) {
      const messageSeen: MessageSeen = this.currentConversation.membersSeenList.find(
        (messageSeen) => messageSeen.memberId === member.id,
      );
      if (member.id !== this.currentMember.id && messageSeen != undefined) {
        const dateObj: Date = new Date(messageSeen.dateOfSight);
        const formattedDate: string = dateObj.toLocaleDateString();
        const formattedTime: string = dateObj.toLocaleTimeString();
        return `seen at ${formattedTime} ${formattedDate}`;
      }
    }
  }

  hasCurrentMemberSeenTheMessage() {
    const messageSeen: MessageSeen = this.currentConversation.membersSeenList.find(
      (messageSeen) => messageSeen.memberId === this.currentMember.id,
    );
    return !isNil(messageSeen);
  }

  seenMembers(msgs: Array<Message>) {
    if (this.isGroup) {
      this.countSeen = 0;
      this.seenContactsList = [];
      let message: any = msgs[msgs.length - 1];
      if (message && message.sender) {
        this.isLastMessageFromCurrentMember = message.sender.id == this.currentMember.id;
        for (let member of this.currentConversation.members) {
          if (
            member.id !== this.currentMember.id &&
            message.sender.id != member.id &&
            this.currentConversation.membersSeenList.find((messageSeen) => messageSeen.memberId === member.id) !=
              undefined
          ) {
            this.countSeen++;
            this.lastSeen = member.name;
            this.addMemberToSeenContactsList(member);
          }
        }
      }
    }
  }

  seenGroupMessage() {
    if (this.countSeen > 1) {
      return `seen by ${this.lastSeen} and ${this.countSeen - 1} more`;
    } else if (this.countSeen > 0) {
      return `seen by ${this.lastSeen}`;
    }
  }

  showSeenContacts() {
    this.showSeenContactsList = true;
  }

  hideSeenContacts() {
    this.showSeenContactsList = false;
  }

  addMemberToSeenContactsList(member: any) {
    this.seenContactsList.push(member.name);
  }

  setIsLastMessageFromCurrentMember(msgs: Array<Message>) {
    if (msgs.length > 0) {
      let message: any = msgs[msgs.length - 1];
      if (message.sender) this.isLastMessageFromCurrentMember = message.sender.id == this.currentMember.id;
    }
  }

  showDialog() {
    this.displayDialog = true;
  }

  async addMessage(msg: Message) {
    let allMessages: Array<Message>;
    const messageExists = await this.checkMessageExisting(msg);

    if (!messageExists) {
      await this.processMessages([msg]);
      this.messages.subscribe((message) => {
        allMessages = message as Array<Message>;
        msg = this.messageReplaceDateWithTimeStamp(msg);
        allMessages = [...allMessages, msg];
        this.sortMessagesWithDiffPatterns(allMessages);
        this.messages = of(allMessages);
      });
      this.setMembersSeenToNull();
    } else {
      await this.updateMessage(msg);
    }
  }

  async updateMessage(updatedMsg: Message) {
    await this.processMessages([updatedMsg]);
    this.messages
      .pipe(
        map((value: Message[]) => {
          return value.map((message) => (message.id === updatedMsg.id ? updatedMsg : message));
        }),
      )
      .subscribe((updatedMessages) => {
        this.messages = of(updatedMessages);
      });
  }

  sortMessagesWithDiffPatterns(allMessages: Message[]) {
    allMessages.sort((a, b) => {
      const sendingTimeA = new Date(a.sendingTime);
      const sendingTimeB = new Date(b.sendingTime);

      if (sendingTimeA > sendingTimeB) {
        return 1;
      } else if (sendingTimeA < sendingTimeB) {
        return -1;
      }
      return 0;
    });
  }

  messageReplaceDateWithTimeStamp(message: Message) {
    message.sendingTime = new Date(message.sendingTime).getTime();
    return message;
  }

  async checkMessageExisting(msg: Message) {
    return this.messages
      .pipe(filter((currentMessages) => currentMessages.some((existingMsg) => existingMsg.id === msg.id)))
      .toPromise();
  }

  private isSameDay(date1: Date, date2: Date): boolean {
    return (
      date1.getFullYear() === date2.getFullYear() &&
      date1.getMonth() === date2.getMonth() &&
      date1.getDate() === date2.getDate()
    );
  }

  private getMentionedMembersIds(): Array<any> {
    let content = this.dialogContent;
    let idsIndexes = this.getIndicesOf('<a class="mentioned-user" style="display: none">', content, true);
    let ids = [];
    for (const element of idsIndexes) {
      ids.push(content.substring(element + 25).split('<')[0]);
    }
    return ids.map((i) => Number(i));
  }

  private findMembersById(ids): Array<any> {
    let mentionedMembers = [];
    for (const element of ids) {
      this.currentConversation.members.forEach((member) => {
        if (member.id == element) mentionedMembers.push(member);
      });
    }
    return mentionedMembers;
  }

  private saveReaction(reaction: string) {
    let member = { ...this.currentMember };
    // member.member = null;
    this.msgReaction.member = member;
    this.msgReaction.reaction = reaction.toUpperCase();
    if (this.reactionExists(this.selectedMsg, reaction.toUpperCase())) {
      this.conversationService.deleteReaction(this.msgReaction, this.selectedMsg.id).subscribe();
    } else {
      this.conversationService.saveReaction(this.msgReaction, this.selectedMsg.id).subscribe();
    }
  }

  private getMessageRefForMessage(message: Message): MessageRefDirective | undefined {
    return this.messageRefs.find((ref) => ref.message === message);
  }

  private async processMessageDocuments(documents) {
    if (documents) {
      for (const messageDocument of documents) {
        if (messageDocument.document) {
          await this.conversationService.getMemberImageBlobPath(messageDocument.document);
        }
      }
    }
  }

  private processContentWithLink(content: string) {
    if (content) {
      const match = this.isContainingLink(content);
      if (match && match.length >= 2) {
        const url = match[1];
        // this.setEmbeddedHtmlUrl(url);
      }
    }
  }

  // private setEmbeddedHtmlUrl(url: string) {
  //   this.embedService.embed(url);
  // }

  private unmuteConversation() {
    this.conversationService.unmuteConversation(this.currentConversation.id, this.currentMember.id).subscribe();
  }

  private openGroupDetailsWindow() {
    let data = { conversation: this.currentConversation };
    let window;
    this.windowService
      .openWindowDeprecated(
        GroupDetailsComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, this.translationData.MODIFY_GROUP_INFORMATION),
      )
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe(async (res) => {
          window.close(true);
          this.currentConversation = res.conversation;
          this.conversationEdited.conversation = res.conversation.id;
          this.conversationEdited.mentions = null;
          this.conversationEdited.sender = { ...this.currentMember };
          if (this.currentConversation.image != null) {
            await this.conversationService.getMemberImageBlobPath(this.currentConversation.image);
            if (res.isGroupImageEdit) {
              this.conversationEdited.type = ChatMessageTypeEnum.EDIT_GROUP_IMAGE;
              this.sendMessageWithWebSocket(this.conversationEdited);

              this.conversationEdited.type = 'EDIT_GROUP_IMAGE';
            }
          }
          if (res.isGroupNameEdit) {
            this.conversationEdited.type = ChatMessageTypeEnum.EDIT_GROUP_NAME;
            this.conversationEdited.content = res.conversation.name;
            this.sendMessageWithWebSocket(this.conversationEdited);

            this.conversationEdited.type = 'EDIT_GROUP_NAME';
          }
          this.conversationModified.emit(res);
        });
      });
  }

  private deleteConversation() {
    this.confirmationDialogService
      .displayConfirmModal(this.translationData.ASK_TO_DELETE_CONVERSATION)
      .subscribe(() => {
        this.conversationService
          .deleteConversation(this.currentConversation.id, this.currentMember.id)
          .subscribe(() => {
            this.endIndex = 0;
            this.loadChat(this.endIndex).then();
            this.conversationModified.emit();
          });
      });
  }

  private openDocumentsWindow() {
    let data = { conversation: this.currentConversation };
    this.windowService.openWindowDeprecated(MessageDocumentsComponent, data, {
      width: 500,
      title: this.translationData.DOCUMENTS,
      centered: true,
    });
  }

  private leaveGroupConversation() {
    this.confirmationDialogService.displayConfirmModal(this.translationData.ASK_TO_LEAVE_GROUP).subscribe(() => {
      this.conversationService
        .leaveGroupConversation(this.currentConversation.id, this.currentMember.id)
        .subscribe((res) => {
          this.currentConversation = res;
          this.setCurrentConversationImage();
          this.leftGroup = true;
          this.leftMemberMsg.conversation = res.id;
          this.leftMemberMsg.sender = { ...this.currentMember };
          this.leftMemberMsg.deleted = false;
          this.leftMemberMsg.type = ChatMessageTypeEnum.LEAVE_MEMBER;
          this.sendMessageWithWebSocket(this.leftMemberMsg);

          this.leftMemberMsg.type = 'LEAVE_MEMBER';
          this.currentMemberLeftGroup = true;
          this.currentConversation.currentMemberLeftGroup = true;
          this.ws.close();
          this.connectToChat();
        });
    });
  }

  private reactionExists(concernedMessage: Message, newReaction: string) {
    for (let reaction of concernedMessage.reactions) {
      if (reaction.member.id == this.currentMember.id && reaction.reaction == newReaction) {
        return true;
      }
    }
    return false;
  }
}

export class TypingMessage {
  memberId: number;
  conversationId: number;
  memberTyping: boolean;
  typingMemberName: string;
}
