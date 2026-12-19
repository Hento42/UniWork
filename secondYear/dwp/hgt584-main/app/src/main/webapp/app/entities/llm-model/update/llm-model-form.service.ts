import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ILlmModel, NewLlmModel } from '../llm-model.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ILlmModel for edit and NewLlmModelFormGroupInput for create.
 */
type LlmModelFormGroupInput = ILlmModel | PartialWithRequiredKeyOf<NewLlmModel>;

type LlmModelFormDefaults = Pick<NewLlmModel, 'id' | 'active'>;

type LlmModelFormGroupContent = {
  id: FormControl<ILlmModel['id'] | NewLlmModel['id']>;
  name: FormControl<ILlmModel['name']>;
  provider: FormControl<ILlmModel['provider']>;
  contextWindow: FormControl<ILlmModel['contextWindow']>;
  active: FormControl<ILlmModel['active']>;
};

export type LlmModelFormGroup = FormGroup<LlmModelFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class LlmModelFormService {
  createLlmModelFormGroup(llmModel: LlmModelFormGroupInput = { id: null }): LlmModelFormGroup {
    const llmModelRawValue = {
      ...this.getFormDefaults(),
      ...llmModel,
    };
    return new FormGroup<LlmModelFormGroupContent>({
      id: new FormControl(
        { value: llmModelRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      name: new FormControl(llmModelRawValue.name, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      provider: new FormControl(llmModelRawValue.provider, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      contextWindow: new FormControl(llmModelRawValue.contextWindow, {
        validators: [Validators.required, Validators.min(1)],
      }),
      active: new FormControl(llmModelRawValue.active, {
        validators: [Validators.required],
      }),
    });
  }

  getLlmModel(form: LlmModelFormGroup): ILlmModel | NewLlmModel {
    return form.getRawValue() as ILlmModel | NewLlmModel;
  }

  resetForm(form: LlmModelFormGroup, llmModel: LlmModelFormGroupInput): void {
    const llmModelRawValue = { ...this.getFormDefaults(), ...llmModel };
    form.reset(
      {
        ...llmModelRawValue,
        id: { value: llmModelRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): LlmModelFormDefaults {
    return {
      id: null,
      active: false,
    };
  }
}
