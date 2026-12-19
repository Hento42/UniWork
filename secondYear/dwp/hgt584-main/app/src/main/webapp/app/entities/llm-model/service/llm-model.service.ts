import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ILlmModel, NewLlmModel } from '../llm-model.model';

export type PartialUpdateLlmModel = Partial<ILlmModel> & Pick<ILlmModel, 'id'>;

export type EntityResponseType = HttpResponse<ILlmModel>;
export type EntityArrayResponseType = HttpResponse<ILlmModel[]>;

@Injectable({ providedIn: 'root' })
export class LlmModelService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/llm-models');

  create(llmModel: NewLlmModel): Observable<EntityResponseType> {
    return this.http.post<ILlmModel>(this.resourceUrl, llmModel, { observe: 'response' });
  }

  update(llmModel: ILlmModel): Observable<EntityResponseType> {
    return this.http.put<ILlmModel>(`${this.resourceUrl}/${this.getLlmModelIdentifier(llmModel)}`, llmModel, { observe: 'response' });
  }

  partialUpdate(llmModel: PartialUpdateLlmModel): Observable<EntityResponseType> {
    return this.http.patch<ILlmModel>(`${this.resourceUrl}/${this.getLlmModelIdentifier(llmModel)}`, llmModel, { observe: 'response' });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<ILlmModel>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<ILlmModel[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getLlmModelIdentifier(llmModel: Pick<ILlmModel, 'id'>): number {
    return llmModel.id;
  }

  compareLlmModel(o1: Pick<ILlmModel, 'id'> | null, o2: Pick<ILlmModel, 'id'> | null): boolean {
    return o1 && o2 ? this.getLlmModelIdentifier(o1) === this.getLlmModelIdentifier(o2) : o1 === o2;
  }

  addLlmModelToCollectionIfMissing<Type extends Pick<ILlmModel, 'id'>>(
    llmModelCollection: Type[],
    ...llmModelsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const llmModels: Type[] = llmModelsToCheck.filter(isPresent);
    if (llmModels.length > 0) {
      const llmModelCollectionIdentifiers = llmModelCollection.map(llmModelItem => this.getLlmModelIdentifier(llmModelItem));
      const llmModelsToAdd = llmModels.filter(llmModelItem => {
        const llmModelIdentifier = this.getLlmModelIdentifier(llmModelItem);
        if (llmModelCollectionIdentifiers.includes(llmModelIdentifier)) {
          return false;
        }
        llmModelCollectionIdentifiers.push(llmModelIdentifier);
        return true;
      });
      return [...llmModelsToAdd, ...llmModelCollection];
    }
    return llmModelCollection;
  }
}
