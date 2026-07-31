import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { noop, Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Conversation, PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { UploadService } from 'src/app/utils/services/upload.service';

@Injectable({
  providedIn: 'root',
})
export class ConversationService extends BaseHttpService {
  conversationId: number;
  memberId: number;
  selectedMembers: any[] = [];
  static openedConversations: any[] = [];
  private imageBlobPathCache: { [key: string]: string } = {};
  private idsToBeLoaded: Map<string, number> = new Map<string, number>();
  private readonly maxAttempts: number = 2;
  private readonly retryDelay: number = 1000;
  constructor(private http: HttpClient, private uploadService: UploadService) {
    super('');
  }
  setOpenedConversation(conversationId) {
    ConversationService.openedConversations.push(conversationId);
  }
  removeOpenedConversation(conversationId) {
    const index = ConversationService.openedConversations.indexOf(conversationId, 0);
    if (index > -1) {
      ConversationService.openedConversations.splice(index, 1);
    }
  }

  async getImageBlobPath(conversation) {
    if (this.imageBlobPathCache[conversation.image.id]) {
      conversation.image.blobPath = this.imageBlobPathCache[conversation.image.id];
    } else {
      conversation.image.blobPath = await this.downloadAndSetBlobPath(conversation.image);
      this.imageBlobPathCache[conversation.image.id] = conversation.image.blobPath;
    }
  }
  async getMemberImageBlobPath(image: any): Promise<void> {
    // Check if the image blob path is already cached
    if (this.imageBlobPathCache[image.id]) {
      image.blobPath = this.imageBlobPathCache[image.id];
      return;
    }

    // Check if the image is in the process of being loaded and has attempts left
    const attempts = this.idsToBeLoaded.get(image.id) || 0;
    if (attempts < this.maxAttempts) {
      this.idsToBeLoaded.set(image.id, attempts + 1);
      if (attempts === 0) {
        // First attempt: load immediately
        await this.loadImageBlobPath(image);
      } else {
        // Subsequent attempts: retry after a delay
        setTimeout(() => this.getMemberImageBlobPath(image), this.retryDelay);
      }
    }
  }

  private async loadImageBlobPath(image: any): Promise<void> {
    // Check if the image blob path is already cached
    if (!this.imageBlobPathCache[image.id]) {
      image.blobPath = await this.downloadAndSetBlobPath(image);
      this.imageBlobPathCache[image.id] = image.blobPath;
    } else {
      image.blobPath = this.imageBlobPathCache[image.id];
    }
  }
  async downloadAndSetBlobPath(document): Promise<string> {
    const img = await this.uploadService.downloadFile(document.id).toPromise();
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.addEventListener('load', () => {
        resolve(reader.result as string);
      });
      reader.readAsDataURL(img);
    });
  }
  public getCurrentMember = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/conversations/members/login`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.get(uri, options);
  };

  getCurrentMemberConversations(
    currentMemberId: number,
    page: number,
    size: number,
    searchWord: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/current/${currentMemberId}`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = size;
    params.page = page;
    params.searchTerm = searchWord;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  saveConversation(conversation: Conversation, currentMemberId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, conversation);
  }
  addMember(conversationId, addedMembersIds, currentMemberId): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/members/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, addedMembersIds);
  }

  muteConversation(conversationId: number, currentMemberId: number, mute: boolean, muteDelay: number): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/members/mute-conversation/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    let params: any = {};
    params.muteDelay = muteDelay;
    params.mute = mute;
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any>(uri, {}, options);
  }

  conversationSeen(conversationId: number, currentMemberId: number, mute: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/members/seen-conversation/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, options);
  }

  getCountUnReadConversations(currentMemberId): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/count-unread/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  saveReaction(msgReaction: any, msgId: number) {
    let uri = `${this.baseResourceURI}/conversations/messages/reaction/${msgId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, msgReaction);
  }

  deleteReaction(msgReaction: any, msgId: number) {
    let uri = `${this.baseResourceURI}/conversations/messages/reaction/${msgId}`;
    let options = { ...this.options, body: msgReaction };
    options.params = {};
    options.withCredentials = true;
    return this.http.delete<any>(uri, options);
  }

  leaveGroupConversation(conversationId, memberId): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/leave-group/${conversationId}/${memberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  deleteMultipleMembersFromGroupConversation(conversationId, memberIds, currentMemberId) {
    let uri = `${this.baseResourceURI}/conversations/members/group/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, memberIds);
  }

  getConversationMembers(conversationId, currentMemberId): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/members/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getMessageDocumentsByConversationId(conversationId, currentMemberId) {
    let uri = `${this.baseResourceURI}/conversations/messages/documents/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, conversationId);
  }
  searchMessagesByWord(searchWord, conversationId, currentMemberId) {
    let uri = `${this.baseResourceURI}/conversations/messages/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, searchWord);
  }

  loadMessagesBySearchArrows(messageId, conversationId, currentMemberId) {
    let uri = `${this.baseResourceURI}/conversations/messages/search-arrows/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, messageId);
  }

  loadMessages(endIndex, rows, currentConversationId, currentMemberId) {
    let uri = `${this.baseResourceURI}/conversations/messages/${endIndex}/${rows}/${currentConversationId}/${currentMemberId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = {};
    options.withCredentials = true;
    return this.http.post<any>(uri, options);
  }

  getGroupConversationsAsMembers = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/conversations/members/asGroups/${this.memberId}`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;

    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };
  getFilteredMembers = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/conversations/members/${this.conversationId}`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;

    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

  getConversationById(conversationId, currentMemberId): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = {};
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getConversationByInvestorId(investorId, investorType): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/${investorId}`;
    let options = { ...this.options };
    let params: any = {};
    params.investorType = investorType;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  setConversationId(conversationId) {
    this.conversationId = conversationId;
  }
  setMemberId(memberId) {
    this.memberId = memberId;
  }

  deleteConversation(conversationId, currentMemberId) {
    let uri = `${this.baseResourceURI}/conversations/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = {};
    options.withCredentials = true;
    return this.http.delete<any>(uri, options);
  }

  updateConversation(conversation, currentMemberId): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/${currentMemberId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, conversation, options);
  }

  public getSearchedMembers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/conversations/members/search`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  };

  unmuteConversation(conversationId: number, currentMemberId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/conversations/members/unmute-conversation/${conversationId}/${currentMemberId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any>(uri, {});
  }

  loadMembersPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/conversations/members/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    params.memberId = this.memberId;
    options.params = params;

    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

    getChatBotConversation(currentMemberId): Observable<any> {
    let uri = this.baseResourceURI + '/conversations/chat-bot-conversation/'+currentMemberId;
    let options = {...this.options};
    options.params = {};
    options.withCredentials = true;
    return this.http.get<any>( uri, options);
  }
}
