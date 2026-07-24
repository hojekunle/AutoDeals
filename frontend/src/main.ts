import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

// SockJS / STOMP expect a Node-like global in the browser
const g = globalThis as typeof globalThis & { global?: typeof globalThis };
if (typeof g.global === 'undefined') {
  g.global = globalThis;
}

bootstrapApplication(App, appConfig).catch((err) => console.error(err));
