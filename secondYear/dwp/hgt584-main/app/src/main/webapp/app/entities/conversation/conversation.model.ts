import dayjs from 'dayjs/esm';
import { ILlmModel } from 'app/entities/llm-model/llm-model.model';
import { IUser } from 'app/entities/user/user.model';

export interface IConversation {
  id: number;
  title?: string | null;
  startedAt?: dayjs.Dayjs | null;
  archived?: boolean | null;
  pinned?: boolean | null;
  model?: ILlmModel | null;
  owner?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewConversation = Omit<IConversation, 'id'> & { id: null };
