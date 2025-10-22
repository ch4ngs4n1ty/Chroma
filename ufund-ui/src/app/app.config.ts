// Import core Angular config type
import { ApplicationConfig } from '@angular/core';
// Import helper to set up routing
import { provideRouter } from '@angular/router';
import { provideHttpClient, withFetch } from '@angular/common/http';

// Import app routes from app.routes.ts
import { routes } from './app.routes';
// Import hydration support (for SSR / Angular Universal)
import { provideClientHydration } from '@angular/platform-browser';

// Main application configuration
export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),       // set up routing with your routes
    provideClientHydration(),     // enable client-side hydration (SSR support)
    provideHttpClient(withFetch()),
  ]
};
