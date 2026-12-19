import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'dbwpApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'llm-model',
    data: { pageTitle: 'dbwpApp.llmModel.home.title' },
    loadChildren: () => import('./llm-model/llm-model.routes'),
  },
  {
    path: 'conversation',
    data: { pageTitle: 'dbwpApp.conversation.home.title' },
    loadChildren: () => import('./conversation/conversation.routes'),
  },
  {
    path: 'message',
    data: { pageTitle: 'dbwpApp.message.home.title' },
    loadChildren: () => import('./message/message.routes'),
  },
  {
    path: 'user-profile',
    data: { pageTitle: 'dbwpApp.userProfile.home.title' },
    loadChildren: () => import('./user-profile/user-profile.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
