import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import LlmModelResolve from './route/llm-model-routing-resolve.service';

const llmModelRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/llm-model.component').then(m => m.LlmModelComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/llm-model-detail.component').then(m => m.LlmModelDetailComponent),
    resolve: {
      llmModel: LlmModelResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/llm-model-update.component').then(m => m.LlmModelUpdateComponent),
    resolve: {
      llmModel: LlmModelResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/llm-model-update.component').then(m => m.LlmModelUpdateComponent),
    resolve: {
      llmModel: LlmModelResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default llmModelRoute;
