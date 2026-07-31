import { FormattedContent } from './FormattedContent';
export interface AttachedFileDto {
    fileName: string;
}

export interface MessageDto {
  id?: number;
  content: string;
  timestamp?: string;
  sender: 'USER' | 'BOT';
  conversationId: number;
  attachedFiles?: AttachedFileDto[];
  formattedContent?: FormattedContent;
}
