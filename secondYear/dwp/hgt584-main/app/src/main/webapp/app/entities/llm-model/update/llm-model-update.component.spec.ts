import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { LlmModelService } from '../service/llm-model.service';
import { ILlmModel } from '../llm-model.model';
import { LlmModelFormService } from './llm-model-form.service';

import { LlmModelUpdateComponent } from './llm-model-update.component';

describe('LlmModel Management Update Component', () => {
  let comp: LlmModelUpdateComponent;
  let fixture: ComponentFixture<LlmModelUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let llmModelFormService: LlmModelFormService;
  let llmModelService: LlmModelService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [LlmModelUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(LlmModelUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(LlmModelUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    llmModelFormService = TestBed.inject(LlmModelFormService);
    llmModelService = TestBed.inject(LlmModelService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const llmModel: ILlmModel = { id: 456 };

      activatedRoute.data = of({ llmModel });
      comp.ngOnInit();

      expect(comp.llmModel).toEqual(llmModel);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ILlmModel>>();
      const llmModel = { id: 123 };
      jest.spyOn(llmModelFormService, 'getLlmModel').mockReturnValue(llmModel);
      jest.spyOn(llmModelService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ llmModel });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: llmModel }));
      saveSubject.complete();

      // THEN
      expect(llmModelFormService.getLlmModel).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(llmModelService.update).toHaveBeenCalledWith(expect.objectContaining(llmModel));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ILlmModel>>();
      const llmModel = { id: 123 };
      jest.spyOn(llmModelFormService, 'getLlmModel').mockReturnValue({ id: null });
      jest.spyOn(llmModelService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ llmModel: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: llmModel }));
      saveSubject.complete();

      // THEN
      expect(llmModelFormService.getLlmModel).toHaveBeenCalled();
      expect(llmModelService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ILlmModel>>();
      const llmModel = { id: 123 };
      jest.spyOn(llmModelService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ llmModel });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(llmModelService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
