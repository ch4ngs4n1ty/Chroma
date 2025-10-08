import { Component, OnInit } from '@angular/core';
import { Need } from '../needs';
import { NgFor, NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NeedsDetailComponent } from '../needs-detail/needs-detail.component';
import { NeedsService } from '../needs.service';
import { MessageService } from '../message.service';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-needs',
  standalone: true,
  imports: [],
  templateUrl: './needs.component.html',
  styleUrls: ['./needs.component.css']
})
export class NeedsComponent {

}
