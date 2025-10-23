import { Component } from '@angular/core';
import { MessageService } from '../services/message.service';
import { NgFor, NgIf } from '@angular/common';

@Component({
  selector: 'app-messages', // HTML tag <app-messages>
  standalone: true,
  imports: [NgFor, NgIf],
  templateUrl: './messages.component.html',
  styleUrls: ['./messages.component.css']
})
export class MessagesComponent {
  // constructor makes messageService available in template
  constructor(public messageService: MessageService) {}
}
