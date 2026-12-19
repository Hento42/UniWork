import { IUserProfile, NewUserProfile } from './user-profile.model';

export const sampleWithRequiredData: IUserProfile = {
  id: 13763,
  displayName: 'whether kaleidoscopic',
};

export const sampleWithPartialData: IUserProfile = {
  id: 10948,
  displayName: 'thankfully snow',
};

export const sampleWithFullData: IUserProfile = {
  id: 29017,
  displayName: 'beside capitalise as',
  bio: 'linear',
};

export const sampleWithNewData: NewUserProfile = {
  displayName: 'old alongside',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
