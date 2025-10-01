import { FormsModule } from "@angular/forms";
import { NgModule } from '@angular/core';
import { BrowserModule } from "@angular/platform-browser";
import { AppRoutingModule } from './app-routing.module';

import { AppComponent } from "./app.component";
import { MessagesComponent } from "./messages/messages.component";
import { DashboardComponent } from "./dashboard/dashboard.component";
import { HeroDetailComponent } from "./hero-detail/hero-detail.component";
import { HeroesComponent } from "./heroes/heroes.component";
import { HeroSearchComponent } from "./hero-search/hero-search.component";
//

@NgModule({
    declarations: [
        AppComponent,
        // HeroesComponent,
        // DashboardComponent,
        // MessagesComponent,
        // HeroDetailComponent
    ],
    imports: [
        BrowserModule,
        FormsModule,
        AppRoutingModule,
        MessagesComponent,
        DashboardComponent,
        HeroDetailComponent,
        HeroesComponent,
        HeroSearchComponent,
    ],
    providers: [],
    bootstrap: []//AppComponent]
})

export class AppModule {}