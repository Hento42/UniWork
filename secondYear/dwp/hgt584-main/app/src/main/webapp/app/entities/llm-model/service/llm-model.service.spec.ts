import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { ILlmModel } from '../llm-model.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../llm-model.test-samples';

import { LlmModelService } from './llm-model.service';

const requireRestSample: ILlmModel = {
  ...sampleWithRequiredData,
};

describe('LlmModel Service', () => {
  let service: LlmModelService;
  let httpMock: HttpTestingController;
  let expectedResult: ILlmModel | ILlmModel[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(LlmModelService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a LlmModel', () => {
      const llmModel = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(llmModel).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a LlmModel', () => {
      const llmModel = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(llmModel).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a LlmModel', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of LlmModel', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a LlmModel', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addLlmModelToCollectionIfMissing', () => {
      it('should add a LlmModel to an empty array', () => {
        const llmModel: ILlmModel = sampleWithRequiredData;
        expectedResult = service.addLlmModelToCollectionIfMissing([], llmModel);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(llmModel);
      });

      it('should not add a LlmModel to an array that contains it', () => {
        const llmModel: ILlmModel = sampleWithRequiredData;
        const llmModelCollection: ILlmModel[] = [
          {
            ...llmModel,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addLlmModelToCollectionIfMissing(llmModelCollection, llmModel);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a LlmModel to an array that doesn't contain it", () => {
        const llmModel: ILlmModel = sampleWithRequiredData;
        const llmModelCollection: ILlmModel[] = [sampleWithPartialData];
        expectedResult = service.addLlmModelToCollectionIfMissing(llmModelCollection, llmModel);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(llmModel);
      });

      it('should add only unique LlmModel to an array', () => {
        const llmModelArray: ILlmModel[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const llmModelCollection: ILlmModel[] = [sampleWithRequiredData];
        expectedResult = service.addLlmModelToCollectionIfMissing(llmModelCollection, ...llmModelArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const llmModel: ILlmModel = sampleWithRequiredData;
        const llmModel2: ILlmModel = sampleWithPartialData;
        expectedResult = service.addLlmModelToCollectionIfMissing([], llmModel, llmModel2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(llmModel);
        expect(expectedResult).toContain(llmModel2);
      });

      it('should accept null and undefined values', () => {
        const llmModel: ILlmModel = sampleWithRequiredData;
        expectedResult = service.addLlmModelToCollectionIfMissing([], null, llmModel, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(llmModel);
      });

      it('should return initial array if no LlmModel is added', () => {
        const llmModelCollection: ILlmModel[] = [sampleWithRequiredData];
        expectedResult = service.addLlmModelToCollectionIfMissing(llmModelCollection, undefined, null);
        expect(expectedResult).toEqual(llmModelCollection);
      });
    });

    describe('compareLlmModel', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareLlmModel(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareLlmModel(entity1, entity2);
        const compareResult2 = service.compareLlmModel(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareLlmModel(entity1, entity2);
        const compareResult2 = service.compareLlmModel(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareLlmModel(entity1, entity2);
        const compareResult2 = service.compareLlmModel(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
