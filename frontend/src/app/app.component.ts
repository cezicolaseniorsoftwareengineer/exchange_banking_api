import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, MatToolbarModule, MatIconModule, CommonModule],
  template: `
    <div class="app-container">
      <!-- Header Corporativo -->
      <header class="app-header">
        <div class="header-content">
          <div class="logo">
            <div class="logo-icon">
              <mat-icon class="exchange-icon">currency_exchange</mat-icon>
            </div>
            <span class="logo-text">
              <span class="logo-line1">Cezi Exchange</span>
              <span class="logo-line2">Banking</span>
            </span>
          </div>
          <div class="header-subtitle">
            <small>Itaú Experience</small>
          </div>
        </div>
      </header>
      
      <!-- Conteúdo Principal -->
      <main class="main-content">
        <div class="container">
          <router-outlet></router-outlet>
        </div>
      </main>
      
      <!-- Footer Corporativo -->
      <footer class="app-footer">
        <div class="footer-content">
          <div class="company-info">
            Desenvolvido por <span class="company-name">Cezi Cola Senior Software Engineer</span><br>
            <strong>Bio Code Technology Ltda</strong><br>
            Todos os Direitos Reservados © 2025
          </div>
        </div>
      </footer>
    </div>
  `,
  styles: [`
    .app-container {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
    }
    
    .main-content {
      flex: 1;
      padding: var(--spacing-xl) var(--spacing-lg);
      display: flex;
      justify-content: center;
      align-items: flex-start;
    }
    
    .container {
      width: 100%;
      max-width: 600px;
    }
    
    .header-subtitle {
      font-size: var(--font-size-md);
      font-weight: var(--font-weight-semibold);
      color: var(--itau-orange-primary);
      opacity: 1;
      text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
      margin-top: var(--spacing-xs);
    }
    
    /* Responsividade Mobile */
    @media (max-width: 768px) {
      .main-content {
        padding: var(--spacing-md);
      }
      
      .header-content {
        flex-direction: column;
        gap: var(--spacing-sm);
        text-align: center;
      }
      
      .logo {
        justify-content: center;
      }
    }
  `]
})
export class AppComponent {
  title = 'Cezi Exchange Banking';
}