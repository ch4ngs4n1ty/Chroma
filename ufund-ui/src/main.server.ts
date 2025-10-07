// Angular helper to bootstrap a standalone app in the browser/server
import { bootstrapApplication } from '@angular/platform-browser';

// Root app component
import { AppComponent } from './app/app.component';

// Import server-specific config (for Angular Universal / SSR)
import { config } from './app/app.config.server';

// Function that bootstraps the app using the server config
const bootstrap = () => bootstrapApplication(AppComponent, config);

// Export bootstrap function as default (used by server entry point)
export default bootstrap;
