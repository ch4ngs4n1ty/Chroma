// Angular core + forms + browser imports
import { FormsModule } from "@angular/forms";
import { NgModule } from '@angular/core';
import { BrowserModule } from "@angular/platform-browser";
import { AppRoutingModule } from './app-routing.module';

// Import root and feature components
import { AppComponent } from "./app.component";
import { MessagesComponent } from "./messages/messages.component";
import { DashboardComponent } from "./dashboard/dashboard.component";
import { SubscriptionDetailComponent } from "./subscriptions_component/subscriptions-detail/subscriptions-detail.component";
import { SubscriptionsComponent } from "./subscriptions_component/subscriptions/subscriptions.component";
import { SubscriptionSearchComponent } from "./subscriptions_component/subscriptions-search/subscriptions-search.component";
import { HomepageComponent } from "./homepage/homepage.component";
import { BundlesComponent } from './bundles_components/bundles/bundles.component';
import { BundlesDetailComponent } from './bundles_components/bundles-detail/bundles-detail.component';


// Root Angular module (used in older Angular setups)
@NgModule({
    // Components declared in this module
    declarations: [
        AppComponent,
        // Old commented declarations left in for reference
        // HeroesComponent,
        // DashboardComponent,
        // MessagesComponent,
        // HeroDetailComponent
    ],

    // Other Angular modules and standalone components to import
    imports: [
        SubscriptionDetailComponent,
        SubscriptionsComponent,
        SubscriptionSearchComponent,
        HomepageComponent,
        BrowserModule,              // required for running app in browser
        FormsModule,                // for template-driven forms
        AppRoutingModule,           // routing setup
        MessagesComponent,          // standalone component
        DashboardComponent,         // standalone component
        SubscriptionDetailComponent,// standalone component
        SubscriptionsComponent,     // standalone component
        SubscriptionSearchComponent,// standalone component
        HomepageComponent,          // standalone component
        // Manager Bundles (standalone components)
        BundlesComponent,
        BundlesDetailComponent
    ],

    providers: [],                  // dependency injection providers
    bootstrap: [] // AppComponent]  // normally AppComponent goes here to auto-start app
})
export class AppModule {}
