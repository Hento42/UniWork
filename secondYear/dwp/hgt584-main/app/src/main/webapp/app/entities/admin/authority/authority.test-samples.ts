import { IAuthority, NewAuthority } from './authority.model';

export const sampleWithRequiredData: IAuthority = {
  name: '1f586bb0-f2f7-454f-b6c0-25bc4f28e087',
};

export const sampleWithPartialData: IAuthority = {
  name: '9817d33a-4828-4828-8e12-4471eaae1758',
};

export const sampleWithFullData: IAuthority = {
  name: 'b8b8b9fa-f91e-446d-8388-e04f4a974c53',
};

export const sampleWithNewData: NewAuthority = {
  name: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
