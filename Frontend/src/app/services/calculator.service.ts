import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Calculation {
expression: string;
result: string;
calculatedAt: string;
}

@Injectable({ providedIn: 'root' })
export class CalculatorService {

private readonly baseUrl = '/api/calculator';

constructor(private http: HttpClient) { }

evaluate(expression: string): Observable<Calculation> {
return this.http.post<Calculation>(`${this.baseUrl}/evaluate`, { expression });
}

getHistory(): Observable<Calculation[]> {
return this.http.get<Calculation[]>(`${this.baseUrl}/history`);
}

clearHistory(): Observable<void> {
return this.http.delete<void>(`${this.baseUrl}/history`);
}
}