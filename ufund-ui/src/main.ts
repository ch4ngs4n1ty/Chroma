// Angular function to bootstrap a standalone app
import { bootstrapApplication } from '@angular/platform-browser';
// Router provider to enable routing
import { provideRouter } from '@angular/router';
// HTTP provider to enable HttpClient throughout the app
import { provideHttpClient } from '@angular/common/http';

// Root component of the application
import { AppComponent } from './app/app.component';
// Import routes for the router
import { routes } from './app/app.routes';

// Bootstraps (starts) the Angular app
bootstrapApplication(AppComponent, {
  providers: [
    provideRouter(routes),   // enable routing with defined routes
    provideHttpClient()      // enable HttpClient for API calls
  ]
})
// Catch and log any errors during bootstrap
.catch(err => console.error(err));
