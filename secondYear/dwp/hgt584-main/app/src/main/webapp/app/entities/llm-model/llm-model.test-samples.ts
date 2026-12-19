import { ILlmModel, NewLlmModel } from './llm-model.model';

export const sampleWithRequiredData: ILlmModel = {
  id: 28486,
  name: 'unkempt',
  provider: 'supplier',
  contextWindow: 11492,
  active: true,
};

export const sampleWithPartialData: ILlmModel = {
  id: 18318,
  name: 'bog circle wherever',
  provider: 'mobilize though',
  contextWindow: 19008,
  active: false,
};

export const sampleWithFullData: ILlmModel = {
  id: 23511,
  name: 'if writ',
  provider: 'agitated really turbulent',
  contextWindow: 18920,
  active: false,
};

export const sampleWithNewData: NewLlmModel = {
  name: 'ecstatic outlandish salty',
  provider: 'shyly ad',
  contextWindow: 14121,
  active: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
