import { Component } from '@angular/core';
import { Sistema } from './sistema/sistema';

export class App {}

Component({
  selector: 'app-root',
  standalone: true,
  imports: [Sistema],
  template: '<app-sistema></app-sistema>'
})(App);
