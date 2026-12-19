import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../llm-model.test-samples';

import { LlmModelFormService } from './llm-model-form.service';

describe('LlmModel Form Service', () => {
  let service: LlmModelFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LlmModelFormService);
  });

  describe('Service methods', () => {
    describe('createLlmModelFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createLlmModelFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            provider: expect.any(Object),
            contextWindow: expect.any(Object),
            active: expect.any(Object),
          }),
        );
      });

      it('passing ILlmModel should create a new form with FormGroup', () => {
        const formGroup = service.createLlmModelFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            provider: expect.any(Object),
            contextWindow: expect.any(Object),
            active: expect.any(Object),
          }),
        );
      });
    });

    describe('getLlmModel', () => {
      it('should return NewLlmModel for default LlmModel initial value', () => {
        const formGroup = service.createLlmModelFormGroup(sampleWithNewData);

        const llmModel = service.getLlmModel(formGroup) as any;

        expect(llmModel).toMatchObject(sampleWithNewData);
      });

      it('should return NewLlmModel for empty LlmModel initial value', () => {
        const formGroup = service.createLlmModelFormGroup();

        const llmModel = service.getLlmModel(formGroup) as any;

        expect(llmModel).toMatchObject({});
      });

      it('should return ILlmModel', () => {
        const formGroup = service.createLlmModelFormGroup(sampleWithRequiredData);

        const llmModel = service.getLlmModel(formGroup) as any;

        expect(llmModel).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ILlmModel should not enable id FormControl', () => {
        const formGroup = service.createLlmModelFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewLlmModel should disable id FormControl', () => {
        const formGroup = service.createLlmModelFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
