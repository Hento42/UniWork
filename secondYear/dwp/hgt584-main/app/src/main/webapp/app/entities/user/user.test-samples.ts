import { IUser } from './user.model';

export const sampleWithRequiredData: IUser = {
  id: 22981,
  login: 'c$l@Ag\\pErTwwM',
};

export const sampleWithPartialData: IUser = {
  id: 7735,
  login: 'BX',
};

export const sampleWithFullData: IUser = {
  id: 7420,
  login: 'Uk',
};
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
