import { Component, ChangeDetectorRef } from '@angular/core';
import { HttpClient } from '@angular/common/http';

interface Message {
  role: 'user' | 'assistant';
  content: string;
  sources?: string[];
  loading?: boolean;
}

@Component({
  selector: 'app-chatbot',
  standalone: false,
  templateUrl: './chatbot.html',
  styleUrl: './chatbot.scss'
})
export class ChatbotComponent {
  isOpen = false;
  messages: Message[] = [
    {
      role: 'assistant',
      content: 'Bonjour ! Je suis votre assistant de recherche. Posez-moi des questions sur les publications de la plateforme.',
    }
  ];
  input = '';
  loading = false;
  isAuthenticated = false;

  constructor(private http: HttpClient, private cdr: ChangeDetectorRef) {}

  
  toggle() {
    this.isOpen = !this.isOpen;
    this.cdr.detectChanges();
  }

  sendMessage() {
    if (!this.input.trim() || this.loading) return;

    const userMsg = this.input.trim();
    this.input = '';
    this.loading = true;

    this.messages.push({ role: 'user', content: userMsg });
    this.messages.push({ role: 'assistant', content: '', loading: true });
    this.cdr.detectChanges();

    this.http.post<{ reply: string; sources: string[] }>(
      'http://localhost:8081/api/ai/chat',
      { message: userMsg, history: [] }
    ).subscribe({
      next: res => {
        this.messages[this.messages.length - 1] = {
          role: 'assistant',
          content: res.reply,
          sources: res.sources,
          loading: false
        };
        this.loading = false;
        this.cdr.detectChanges();
        setTimeout(() => this.scrollToBottom(), 50);
      },
      error: () => {
        this.messages[this.messages.length - 1] = {
          role: 'assistant',
          content: 'Désolé, le service IA est temporairement indisponible.',
          loading: false
        };
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  scrollToBottom() {
    const el = document.getElementById('chat-messages');
    if (el) el.scrollTop = el.scrollHeight;
  }

  onKeydown(event: KeyboardEvent) {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }
}