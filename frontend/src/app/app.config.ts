import { ApplicationConfig, inject, provideAppInitializer, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';
import { authInterceptor } from './services/auth.interceptor';
import { AuthService } from './services/auth.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    // HttpClient + our interceptor that adds the Basic Auth header
    provideHttpClient(withInterceptors([authInterceptor])),
    // before the first page is shown: reload the user if credentials are stored (page refresh)
    provideAppInitializer(() => inject(AuthService).restoreSession()),
  ],
};
