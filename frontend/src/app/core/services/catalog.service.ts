import { Injectable, signal } from '@angular/core';
import { catchError, Observable, of, tap } from 'rxjs';
import { Make, Model } from '../models/vehicle.model';
import { ApiBase } from './api-base';

const DEMO_MAKES: Make[] = [
  { id: 'mk-bmw', name: 'BMW' },
  { id: 'mk-audi', name: 'Audi' },
  { id: 'mk-merc', name: 'Mercedes-Benz' },
  { id: 'mk-vw', name: 'Volkswagen' },
  { id: 'mk-ford', name: 'Ford' },
  { id: 'mk-toyota', name: 'Toyota' },
  { id: 'mk-tesla', name: 'Tesla' },
];

const DEMO_MODELS: Record<string, Model[]> = {
  'mk-bmw': [
    { id: 'md-3', name: '3 Series', makeId: 'mk-bmw' },
    { id: 'md-5', name: '5 Series', makeId: 'mk-bmw' },
    { id: 'md-x5', name: 'X5', makeId: 'mk-bmw' },
  ],
  'mk-audi': [
    { id: 'md-a4', name: 'A4', makeId: 'mk-audi' },
    { id: 'md-a6', name: 'A6', makeId: 'mk-audi' },
    { id: 'md-q5', name: 'Q5', makeId: 'mk-audi' },
  ],
  'mk-merc': [
    { id: 'md-c', name: 'C Class', makeId: 'mk-merc' },
    { id: 'md-e', name: 'E Class', makeId: 'mk-merc' },
  ],
  'mk-vw': [
    { id: 'md-golf', name: 'Golf', makeId: 'mk-vw' },
    { id: 'md-tiguan', name: 'Tiguan', makeId: 'mk-vw' },
  ],
  'mk-ford': [
    { id: 'md-focus', name: 'Focus', makeId: 'mk-ford' },
    { id: 'md-puma', name: 'Puma', makeId: 'mk-ford' },
  ],
  'mk-toyota': [
    { id: 'md-yaris', name: 'Yaris', makeId: 'mk-toyota' },
    { id: 'md-rav4', name: 'RAV4', makeId: 'mk-toyota' },
  ],
  'mk-tesla': [
    { id: 'md-m3', name: 'Model 3', makeId: 'mk-tesla' },
    { id: 'md-my', name: 'Model Y', makeId: 'mk-tesla' },
  ],
};

@Injectable({ providedIn: 'root' })
export class CatalogService extends ApiBase {
  private readonly makesSignal = signal<Make[]>([]);
  private readonly modelsSignal = signal<Model[]>([]);

  readonly makes = this.makesSignal.asReadonly();
  readonly models = this.modelsSignal.asReadonly();

  loadMakes(): void {
    this.http
      .get<Make[]>(this.url('/catalog/makes'))
      .pipe(
        catchError(() => of(DEMO_MAKES)),
        tap((makes) => this.makesSignal.set(makes?.length ? makes : DEMO_MAKES))
      )
      .subscribe();
  }

  loadModels(makeId: string): Observable<Model[]> {
    return this.http.get<Model[]>(this.url(`/catalog/makes/${makeId}/models`)).pipe(
      catchError(() => of(DEMO_MODELS[makeId] ?? [])),
      tap((models) => this.modelsSignal.set(models))
    );
  }

  clearModels(): void {
    this.modelsSignal.set([]);
  }
}
