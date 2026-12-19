import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ILlmModel } from '../llm-model.model';
import { LlmModelService } from '../service/llm-model.service';

const llmModelResolve = (route: ActivatedRouteSnapshot): Observable<null | ILlmModel> => {
  const id = route.params.id;
  if (id) {
    return inject(LlmModelService)
      .find(id)
      .pipe(
        mergeMap((llmModel: HttpResponse<ILlmModel>) => {
          if (llmModel.body) {
            return of(llmModel.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default llmModelResolve;
