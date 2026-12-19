import dayjs from 'dayjs/esm';

import { IMessage, NewMessage } from './message.model';

export const sampleWithRequiredData: IMessage = {
  id: 6385,
  sequence: 11998,
  content: 'coast except inferior',
  sentAt: dayjs('2026-11-24T09:24'),
  role: 'USER',
};

export const sampleWithPartialData: IMessage = {
  id: 22046,
  sequence: 14003,
  content: 'anti wasabi',
  sentAt: dayjs('2026-11-23T19:55'),
  role: 'TOOL',
};

export const sampleWithFullData: IMessage = {
  id: 18709,
  sequence: 45,
  content: 'expert yippee',
  sentAt: dayjs('2026-11-23T21:34'),
  role: 'SYSTEM',
};

export const sampleWithNewData: NewMessage = {
  sequence: 21479,
  content: 'memorise vivid an',
  sentAt: dayjs('2026-11-23T22:12'),
  role: 'ASSISTANT',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
