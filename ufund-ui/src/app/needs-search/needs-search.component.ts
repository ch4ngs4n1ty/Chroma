import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Observable, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { Need } from '../needs';
import { NeedsService } from '../needs.service';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-needs-search',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule],
  templateUrl: './needs-search.component.html',
  styleUrls: ['./needs-search.component.css']
})
export class NeedsSearchComponent {

}
