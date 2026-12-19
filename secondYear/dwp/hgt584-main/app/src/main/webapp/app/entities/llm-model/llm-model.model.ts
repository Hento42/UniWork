export interface ILlmModel {
  id: number;
  name?: string | null;
  provider?: string | null;
  contextWindow?: number | null;
  active?: boolean | null;
}

export type NewLlmModel = Omit<ILlmModel, 'id'> & { id: null };
