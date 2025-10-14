import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, MatToolbarModule, MatIconModule, CommonModule],
  template: `
    <div class="app-container">
      <!-- Header Corporativo -->
      <header class="app-header">
        <div class="header-content">
          <div class="brand-container">
            <div class="logo-section">
              <div class="logo-icon">
                <mat-icon class="exchange-icon">currency_exchange</mat-icon>
              </div>
              <div class="brand-text">
                <h1 class="brand-title">CEZI EXCHANGE BANKING</h1>
                <p class="brand-subtitle">Itaú Experience</p>
              </div>
            </div>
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
      background: #f5f5f5;
    }
    
    .app-header {
      background: linear-gradient(135deg, #003d82 0%, #1976d2 100%);
      color: white;
      padding: 20px 0;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
    }
    
    .header-content {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 24px;
    }
    
    .brand-container {
      display: flex;
      justify-content: center;
      align-items: center;
    }
    
    .logo-section {
      display: flex;
      align-items: center;
      gap: 16px;
    }
    
    .logo-icon {
      width: 60px;
      height: 60px;
      background: rgba(255, 255, 255, 0.15);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 2px solid rgba(255, 255, 255, 0.2);
    }
    
    .exchange-icon {
      font-size: 32px;
      color: #ff8c00;
    }
    
    .brand-text {
      text-align: left;
    }
    
    .brand-title {
      font-size: 1.75rem;
      font-weight: 700;
      margin: 0;
      letter-spacing: 0.5px;
      line-height: 1.2;
    }
    
    .brand-subtitle {
      font-size: 1rem;
      font-weight: 500;
      margin: 4px 0 0 0;
      color: #ff8c00;
      letter-spacing: 0.3px;
    }
    
    .main-content {
      flex: 1;
      padding: 32px 16px;
      display: flex;
      justify-content: center;
      align-items: flex-start;
    }
    
    .container {
      width: 100%;
      max-width: 600px;
    }
    
    .app-footer {
      background: #2c2c2c;
      color: #cccccc;
      text-align: center;
      padding: 24px 16px;
      font-size: 0.875rem;
      line-height: 1.6;
    }
    
    .company-name {
      color: #ff8c00;
      font-weight: 600;
    }
    
    @media (max-width: 768px) {
      .app-header { padding: 16px 0; }
      .header-content { padding: 0 16px; }
      .logo-section { flex-direction: column; gap: 12px; text-align: center; }
      .logo-icon { width: 56px; height: 56px; }
      .exchange-icon { font-size: 28px; }
      .brand-text { text-align: center; }
      .brand-title { font-size: 1.5rem; }
      .brand-subtitle { font-size: 0.875rem; }
      .main-content { padding: 16px 8px; }
      .app-footer { padding: 20px 16px; font-size: 0.8rem; }
    }
    
    @media (max-width: 480px) {
      .brand-title { font-size: 1.25rem; }
      .brand-subtitle { font-size: 0.8rem; }
      .logo-icon { width: 48px; height: 48px; }
      .exchange-icon { font-size: 24px; }
    }
  `]
})
export class AppComponent {
  title = 'Cezi Exchange Banking';
}