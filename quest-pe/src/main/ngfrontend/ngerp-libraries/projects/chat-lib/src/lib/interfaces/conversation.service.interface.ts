import { Observable } from 'rxjs';
import { Conversation, PageQuery } from 'models-lib';

export interface ConversationServiceInterface {
  conversationId: number;
  memberId: number;
  selectedMembers: any[];
  openedConversations: any[];
  imageBlobPathCache: { [key: string]: string };
  currentMemberConversations: any;
  getConversationById(conversationId, currentMemberId): Observable<any>;
  getImageBlobPath(conversation);
  getMemberImageBlobPath(image);
  downloadAndSetBlobPath(document): Promise<string>;
  getCurrentMember: () => Observable<any>;
  getCurrentMemberConversations(
    currentMemberId: number,
    page: number,
    size: number,
    searchWord: string,
  ): Observable<any>;
  saveConversation(conversation: Conversation, currentMemberId): Observable<any>;
  addMember(conversationId, addedMembersIds, currentMemberId): Observable<any>;
  muteConversation(conversationId: number, currentMemberId: number, mute: boolean, muteDelay: number): Observable<any>;
  conversationSeen(conversationId: number, currentMemberId: number, mute: boolean): Observable<any>;
  getCountUnReadConversations(currentMemberId): Observable<any>;
  saveReaction(msgReaction: any, msgId: number);
  deleteReaction(msgReaction: any, msgId: number);
  leaveGroupConversation(conversationId, memberId): Observable<any>;
  deleteMultipleMembersFromGroupConversation(conversationId, membersIds, currentMemberId);
  getConversationMembers(conversationId, currentMemberId): Observable<any>;
  getMessageDocumentsByConversationId(conversationId, currentMemberId);
  searchMessagesByWord(searchWord, conversationId, currentMemberId);
  loadMessagesBySearchArrows(messageId, conversationId, currentMemberId);
  loadMessages(endIndex, rows, currentConversationId, currentMemberId);
  getGroupConversationsAsMembers: (requestedPage: PageQuery) => Observable<any>;
  getFilteredMembers: (requestedPage: PageQuery) => Observable<any>;
  deleteConversation(conversationId, currentMemberId);
  updateConversation(conversation, currentMemberId): Observable<any>;
  unmuteConversation(conversationId: number, currentMemberId: number): Observable<any>;
  getSearchedMembers: (word: string) => Observable<any[]>;
  loadMembersPage: (requestedPage: PageQuery) => Observable<any>;
  getChatBotConversation(currentMemberId): Observable<any>;
}
