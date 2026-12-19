import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ILlmModel } from '../llm-model.model';
import { LlmModelService } from '../service/llm-model.service';

@Component({
  standalone: true,
  templateUrl: './llm-model-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class LlmModelDeleteDialogComponent {
  llmModel?: ILlmModel;

  protected llmModelService = inject(LlmModelService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.llmModelService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
