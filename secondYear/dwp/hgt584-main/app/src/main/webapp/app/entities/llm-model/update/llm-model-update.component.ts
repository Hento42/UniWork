import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ILlmModel } from '../llm-model.model';
import { LlmModelService } from '../service/llm-model.service';
import { LlmModelFormGroup, LlmModelFormService } from './llm-model-form.service';

@Component({
  standalone: true,
  selector: 'jhi-llm-model-update',
  templateUrl: './llm-model-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class LlmModelUpdateComponent implements OnInit {
  isSaving = false;
  llmModel: ILlmModel | null = null;

  protected llmModelService = inject(LlmModelService);
  protected llmModelFormService = inject(LlmModelFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: LlmModelFormGroup = this.llmModelFormService.createLlmModelFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ llmModel }) => {
      this.llmModel = llmModel;
      if (llmModel) {
        this.updateForm(llmModel);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const llmModel = this.llmModelFormService.getLlmModel(this.editForm);
    if (llmModel.id !== null) {
      this.subscribeToSaveResponse(this.llmModelService.update(llmModel));
    } else {
      this.subscribeToSaveResponse(this.llmModelService.create(llmModel));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ILlmModel>>): void {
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

  protected updateForm(llmModel: ILlmModel): void {
    this.llmModel = llmModel;
    this.llmModelFormService.resetForm(this.editForm, llmModel);
  }
}
