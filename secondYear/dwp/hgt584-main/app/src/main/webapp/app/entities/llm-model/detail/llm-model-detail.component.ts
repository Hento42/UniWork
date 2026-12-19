import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { DurationPipe, FormatMediumDatePipe, FormatMediumDatetimePipe } from 'app/shared/date';
import { ILlmModel } from '../llm-model.model';

@Component({
  standalone: true,
  selector: 'jhi-llm-model-detail',
  templateUrl: './llm-model-detail.component.html',
  imports: [SharedModule, RouterModule, DurationPipe, FormatMediumDatetimePipe, FormatMediumDatePipe],
})
export class LlmModelDetailComponent {
  llmModel = input<ILlmModel | null>(null);

  previousState(): void {
    window.history.back();
  }
}
