import { Component, HostListener, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Calculation, CalculatorService } from '../services/calculator.service';

interface Key {
label: string;
value: string;
type: 'num' | 'op' | 'action' | 'equals';
wide?: boolean;
}

const OPERATORS = ['+', '−', '×', '÷', '^'];

@Component({
selector: 'app-calculator',
templateUrl: './calculator.component.html',
styleUrls: ['./calculator.component.css']
})
export class CalculatorComponent implements OnInit {

expression = '';
result = '';
error = '';
loading = false;
history: Calculation[] = [];

// true right after "=", so the next digit starts a new calculation
  private justEvaluated = false;

keys: Key[] = [
{ label: 'C', value: 'clear', type: 'action' },
{ label: '⌫', value: 'back', type: 'action' },
{ label: '(', value: '(', type: 'op' },
{ label: ')', value: ')', type: 'op' },

{ label: '√', value: '√(', type: 'op' },
{ label: 'xʸ', value: '^', type: 'op' },
{ label: '%', value: '%', type: 'op' },
{ label: '÷', value: '÷', type: 'op' },

{ label: '7', value: '7', type: 'num' },
{ label: '8', value: '8', type: 'num' },
{ label: '9', value: '9', type: 'num' },
{ label: '×', value: '×', type: 'op' },

{ label: '4', value: '4', type: 'num' },
{ label: '5', value: '5', type: 'num' },
{ label: '6', value: '6', type: 'num' },
{ label: '−', value: '−', type: 'op' },

{ label: '1', value: '1', type: 'num' },
{ label: '2', value: '2', type: 'num' },
{ label: '3', value: '3', type: 'num' },
{ label: '+', value: '+', type: 'op' },

{ label: '0', value: '0', type: 'num', wide: true },
{ label: '.', value: '.', type: 'num' },
{ label: '=', value: 'equals', type: 'equals' }
];

constructor(private calculatorService: CalculatorService) { }

ngOnInit(): void {
this.loadHistory();
}

onKey(key: Key): void {
switch (key.value) {
case 'clear':
this.clear();
break;
case 'back':
this.backspace();
break;
case 'equals':
this.calculate();
break;
default:
this.append(key.value);
}
}

@HostListener('document:keydown', ['$event'])
handleKeyboard(event: KeyboardEvent): void {
const k = event.key;
const map: { [key: string]: string } = {
'*': '×', 'x': '×', '/': '÷', '-': '−', '+': '+',
'(': '(', ')': ')', '%': '%', '^': '^', '.': '.'
};

if (/^[0-9]$/.test(k)) {
this.append(k);
} else if (map[k]) {
event.preventDefault();
this.append(map[k]);
} else if (k === 'Enter' || k === '=') {
event.preventDefault();
this.calculate();
} else if (k === 'Backspace') {
this.backspace();
} else if (k === 'Escape' || k === 'Delete') {
this.clear();
}
}

append(value: string): void {
this.error = '';

if (this.justEvaluated) {
this.justEvaluated = false;
// continue from the last answer only if the user pressed an operator
      const continues = OPERATORS.indexOf(value) > -1 || value === '%';
this.expression = continues ? this.result : '';
this.result = '';
}

const last = this.expression.slice(-1);

// don't allow two operators in a row, just swap the last one
    // (minus is allowed after another operator for negative numbers)
    if (OPERATORS.indexOf(value) > -1 && OPERATORS.indexOf(last) > -1 && value !== '−') {
this.expression = this.expression.slice(0, -1) + value;
return;
}

if (value === '.' && this.currentNumber().indexOf('.') > -1) {
return;
}

this.expression += value;
}

backspace(): void {
this.error = '';
if (this.justEvaluated) {
this.justEvaluated = false;
this.result = '';
return;
}
// remove "√(" as one piece
    this.expression = this.expression.endsWith('√(')
? this.expression.slice(0, -2)
: this.expression.slice(0, -1);
}

clear(): void {
this.expression = '';
this.result = '';
this.error = '';
this.justEvaluated = false;
}

calculate(): void {
if (!this.expression || this.loading) {
return;
}

this.loading = true;
this.error = '';

this.calculatorService.evaluate(this.toApiFormat(this.expression)).subscribe({
next: res => {
this.result = res.result;
this.justEvaluated = true;
this.loading = false;
this.loadHistory();
},
error: (err: HttpErrorResponse) => {
this.loading = false;
if (err.status === 0) {
this.error = 'Backend not reachable. Is Spring Boot running on 8080?';
} else {
this.error = (err.error && err.error.message) || 'Could not calculate';
}
}
});
}

useFromHistory(item: Calculation): void {
this.expression = this.toDisplayFormat(item.expression);
this.result = item.result;
this.error = '';
this.justEvaluated = true;
}

clearHistory(): void {
this.calculatorService.clearHistory().subscribe({
next: () => this.history = [],
error: () => this.error = 'Could not clear history'
});
}

displayExpression(expr: string): string {
return this.toDisplayFormat(expr);
}

private loadHistory(): void {
this.calculatorService.getHistory().subscribe({
next: list => this.history = list,
error: () => this.history = []
});
}

private currentNumber(): string {
const match = this.expression.match(/[0-9.]*$/);
return match ? match[0] : '';
}

private toApiFormat(expr: string): string {
return expr
.replace(/×/g, '*')
.replace(/÷/g, '/')
.replace(/−/g, '-')
.replace(/√/g, 'sqrt');
}

private toDisplayFormat(expr: string): string {
return expr
.replace(/sqrt/g, '√')
.replace(/\*/g, '×')
.replace(/\//g, '÷')
      .replace(/-/g, '−');
}
}