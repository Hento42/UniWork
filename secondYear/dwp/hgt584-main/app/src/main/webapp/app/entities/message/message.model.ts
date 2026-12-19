import dayjs from 'dayjs/esm';
import { IConversation } from 'app/entities/conversation/conversation.model';
import { MessageRole } from 'app/entities/enumerations/message-role.model';

export interface IMessage {
  id: number;
  sequence?: number | null;
  content?: string | null;
  sentAt?: dayjs.Dayjs | null;
  role?: keyof typeof MessageRole | null;
  conversation?: IConversation | null;
}

export type NewMessage = Omit<IMessage, 'id'> & { id: null };
