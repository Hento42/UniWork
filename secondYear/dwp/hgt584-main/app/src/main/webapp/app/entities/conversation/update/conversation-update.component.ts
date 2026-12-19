import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ILlmModel } from 'app/entities/llm-model/llm-model.model';
import { LlmModelService } from 'app/entities/llm-model/service/llm-model.service';
import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { ConversationService } from '../service/conversation.service';
import { IConversation } from '../conversation.model';
import { ConversationFormGroup, ConversationFormService } from './conversation-form.service';

@Component({
  standalone: true,
  selector: 'jhi-conversation-update',
  templateUrl: './conversation-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class ConversationUpdateComponent implements OnInit {
  isSaving = false;
  conversation: IConversation | null = null;

  llmModelsSharedCollection: ILlmModel[] = [];
  usersSharedCollection: IUser[] = [];

  protected conversationService = inject(ConversationService);
  protected conversationFormService = inject(ConversationFormService);
  protected llmModelService = inject(LlmModelService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ConversationFormGroup = this.conversationFormService.createConversationFormGroup();

  compareLlmModel = (o1: ILlmModel | null, o2: ILlmModel | null): boolean => this.llmModelService.compareLlmModel(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ conversation }) => {
      this.conversation = conversation;
      if (conversation) {
        this.updateForm(conversation);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const conversation = this.conversationFormService.getConversation(this.editForm);
    if (conversation.id !== null) {
      this.subscribeToSaveResponse(this.conversationService.update(conversation));
    } else {
      this.subscribeToSaveResponse(this.conversationService.create(conversation));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IConversation>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(conversation: IConversation): void {
    this.conversation = conversation;
    this.conversationFormService.resetForm(this.editForm, conversation);

    this.llmModelsSharedCollection = this.llmModelService.addLlmModelToCollectionIfMissing<ILlmModel>(
      this.llmModelsSharedCollection,
      conversation.model,
    );
    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(this.usersSharedCollection, conversation.owner);
  }

  protected loadRelationshipsOptions(): void {
    this.llmModelService
      .query()
      .pipe(map((res: HttpResponse<ILlmModel[]>) => res.body ?? []))
      .pipe(
        map((llmModels: ILlmModel[]) =>
          this.llmModelService.addLlmModelToCollectionIfMissing<ILlmModel>(llmModels, this.conversation?.model),
        ),
      )
      .subscribe((llmModels: ILlmModel[]) => (this.llmModelsSharedCollection = llmModels));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.conversation?.owner)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));
  }
}
