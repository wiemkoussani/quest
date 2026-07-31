import { Component, EventEmitter, Inject, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { ChatMessageTypeEnum, Conversation, Message, TableFilterConfig, TableUtil } from 'models-lib';
import { TableDirective, ImgUtilsService, UsersServiceInterface } from 'utils-lib';
import { TableConfig } from '../../real-time-chat.config';
import { Subject } from 'rxjs';
import { Table } from 'primeng/table';
import { SafeUrl } from '@angular/platform-browser';
import { ConversationServiceInterface } from '../../interfaces/conversation.service.interface';
import SockJS from 'sockjs-client';
import {Client, IMessage} from "@stomp/stompjs";

@Component({
  selector: 'app-add-member',
  templateUrl: './add-member.component.html',
  styleUrls: ['./add-member.component.css'],
})
export class AddMemberComponent implements OnInit {
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  @ViewChild('tableUser', { static: true }) table: Table;

  tableDirective: TableDirective;
  data: any;
  groupMembers: any[];
  cols = [];
  submitted = false;
  selectedMembers = [];
  itemPerPage: number = 20;
  msg: Message = new Message();
  totalRecords: number = 0;
  group: string;
  conversation: Conversation = new Conversation();
  members: any[];
  currentMember: any;
  currentMemberConversations: any;
  otherMembers: any[] = [];
  invalidGroupName = false;
  membersIds = [];
  tableUtil: TableUtil;
  tableUtil2: TableUtil;
  destroyed$: Subject<{}> = new Subject();
  filterConfig: TableFilterConfig = new TableFilterConfig();
  filterFields: any[] = ['fullName', 'login', 'email'];
  componentName: any;
  transferButton: Map<number, boolean> = new Map<number, boolean>();
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();
  activeTabIndex = 0;
  stompClient: Client;
  ws: SockJS;

  constructor(
    @Inject('ConversationService') private conversationService: ConversationServiceInterface,
    @Inject('TranslateService') private translateService: any,
    @Inject('CONFIG_WEBSOCKET') private CONFIG_WEBSOCKET: any,
  ) {
    this.members = [];
    this.groupMembers = [];
    let translateData;
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });
    this.cols = [{ field: 'User', header: 'User', width: '80%' }];
  }

  async ngOnInit() {
    this.conversationService.memberId = this.data.currentMemberId;
    this.initializeTableUtil();
    this.conversationService.conversationId = this.data.conversation.id;
    this.filterConfig.setConfig(this.table, this.members, this.filterFields);
    this.setMembersIds();
    this.getCurrentMemberConversationsAndConversationMembers();
    await this.connectToChat();
  }

  initializeTableUtil() {
    if (this.data.from == 'add') {
      this.tableUtil = new TableUtil(
        this.conversationService.getFilteredMembers,
        () => TableConfig.getMembersToAddTableColumns(this.translateService),
        null,
        TableConfig.getFieldMapping(),
      );
    } else if (this.data.from == 'transfer') {
      this.tableUtil = new TableUtil(
        this.conversationService.loadMembersPage,
        () => TableConfig.getMembersTableColumns(this.translateService),
        null,
        TableConfig.getFieldMapping(),
      );
      this.tableUtil2 = new TableUtil(
        this.conversationService.getGroupConversationsAsMembers,
        () => TableConfig.getMembersTableColumns(this.translateService),
        this.converter,
        TableConfig.getFieldMapping(),
      );
    }
  }

  converter = (entry): any => {
    return entry;
  };

  setMembersIds() {
    for (let member of this.data.conversation.members) this.membersIds.push(member.id);
  }

  onTabChange(event: any) {
    this.activeTabIndex = event.index;
    this.initializeTableUtil();
  }

  getCurrentMemberConversationsAndConversationMembers() {
    this.conversationService.getCurrentMember().subscribe((data) => {
      this.currentMember = data;
      if (this.data.from == 'transfer') {
        this.getCurrentMemberConversations();
      }
      if (this.data.from == 'removeMember' || this.data.from == 'members') {
        this.getConversationMembers();
      }
    });
  }

  getCurrentMemberConversations() {
    this.currentMemberConversations = this.conversationService.currentMemberConversations;
  }

  getConversationMembers() {
    this.conversationService
      .getConversationMembers(this.data.conversation.id, this.currentMember.id)
      .subscribe((data) => {
        this.members = data;
        this.otherMembers = data;
      });
  }

  async connectToChat() {
    console.log('connecting to chat...');
    const ws = new WebSocket(this.CONFIG_WEBSOCKET.CONNECT_URL);

    // this.stompClient = Stomp.over(ws);
    // await this.stompClient.connect(
    //   { },
    //   (frame) => {
    //     console.log(`connected to: ${frame}`);
    //     this.stompClient.subscribe(this.CONFIG_WEBSOCKET.SUBSCRIBE_URL + this.data.conversation.id, (response) => {});
    //   },
    //   (error) => this.errorCallBack(error),
    // );

    this.stompClient = new Client({
      webSocketFactory: () => this.ws,
      forceBinaryWSFrames: true,
      appendMissingNULLonIncoming: true,
      debug: (str: string) => {
        // console.log(str);
      },
      onConnect: (frame) => {
        console.log(`connected to: ${frame}`);
        this.stompClient.subscribe(this.CONFIG_WEBSOCKET.SUBSCRIBE_URL + this.data.conversation.id, (response: IMessage) => {});
      },
      onStompError: (error) => this.errorCallBack(error)
    });
    this.stompClient.activate();
  }

  errorCallBack(error) {
    console.log(`errorCallBack -> ${error}`);
    setTimeout(() => this.connectToChat(), 5000);
  }

  addMembers() {
    let response = {
      conversation: new Conversation(),
      selectedMembers: [],
      fromDirectConvers: false,
    };
    const regex = /^ *$/;
    if (!this.data.conversation.group) {
      if (this.group == null || regex.test(this.group.trim())) {
        this.invalidGroupName = true;
        return;
      }
      this.data.conversation.members.forEach((member) => this.selectedMembers.push(member));
      this.conversation.name = this.group;
      this.conversation.members = this.selectedMembers;
      this.conversation.group = true;
      this.conversationService.saveConversation(this.conversation, this.currentMember.id).subscribe((res) => {
        response.conversation = res;
        response.selectedMembers = null;
        response.fromDirectConvers = true;
        this.dataChangeEvent.emit(response);
        this.closeEvent.emit('close');
      });
    } else {
      const addedMembers = this.selectedMembers.map((member) => member.id);
      this.conversationService
        .addMember(this.data.conversation.id, addedMembers, this.currentMember.id)
        .subscribe((res) => {
          response.conversation = res;
          response.selectedMembers = this.selectedMembers;
          this.dataChangeEvent.emit(response);
          this.closeEvent.emit('close');
        });
    }
  }

  close() {
    this.closeEvent.emit('close');
  }

  transfer(member: any, isGroup: boolean) {
    this.transferButton.set(member.id, true);
    this.msg.sendingTime = new Date();
    let currentMember = { ...this.currentMember };
    this.msg.sender = currentMember;
    this.msg.content = this.data.msg.content;
    this.msg.documents = this.data.msg.documents;
    this.msg.deleted = false;
    this.msg.forwarded = true;
    this.msg.forwardedFrom = this.data.conversation.name;
    this.msg.fowardedFromDate = this.data.msg.sendingTime;
    if (!isGroup) {
      const conversation = new Conversation();
      conversation.members.push(currentMember);
      conversation.members.push(member);
      conversation.name = this.currentMember.name;
      this.conversationService.saveConversation(conversation, this.currentMember.id).subscribe((savedConversation) => {
        this.msg.conversation = savedConversation.id;
        this.msg.type = ChatMessageTypeEnum.OTHER;
        // this.stompClient!.send(this.CONFIG_WEBSOCKET.SEND_URL + savedConversation.id, {}, JSON.stringify(this.msg));
        this.stompClient!.publish({
          destination: this.CONFIG_WEBSOCKET.SEND_URL + savedConversation.id,
          body: JSON.stringify(this.msg)
        });
      });
    } else if (isGroup) {
      this.msg.conversation = member.id;
      this.msg.type = ChatMessageTypeEnum.OTHER;
      // this.stompClient!.send(this.CONFIG_WEBSOCKET.SEND_URL + member.id, {}, JSON.stringify(this.msg));
      this.stompClient!.publish({
        destination: this.CONFIG_WEBSOCKET.SEND_URL + member.id,
        body: JSON.stringify(this.msg)
      });
    }
  }

  removeMember() {
    let response = { selectedMembers: [] };
    response.selectedMembers = this.selectedMembers;
    this.dataChangeEvent.emit(response);
    this.closeEvent.emit('close');
  }

  isTransferButtonClicked(member: any): boolean {
    return this.transferButton.get(member.id) || false;
  }

  getMemberProfilePicture(image) {
    if (image?.id != undefined) this.conversationService.getMemberImageBlobPath(image);
    return image;
  }
}
