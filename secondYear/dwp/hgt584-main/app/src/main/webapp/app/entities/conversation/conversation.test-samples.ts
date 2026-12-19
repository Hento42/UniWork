import dayjs from 'dayjs/esm';

import { IConversation, NewConversation } from './conversation.model';

export const sampleWithRequiredData: IConversation = {
  id: 16834,
  title: 'lest hmph whereas',
  startedAt: dayjs('2026-11-23T22:15'),
  archived: true,
};

export const sampleWithPartialData: IConversation = {
  id: 18480,
  title: 'notwithstanding in like',
  startedAt: dayjs('2026-11-23T22:34'),
  archived: true,
};

export const sampleWithFullData: IConversation = {
  id: 17966,
  title: 'given mortally',
  startedAt: dayjs('2026-11-24T03:57'),
  archived: true,
  pinned: false,
};

export const sampleWithNewData: NewConversation = {
  title: 'tromp blossom that',
  startedAt: dayjs('2026-11-24T09:15'),
  archived: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
