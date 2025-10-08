# Deploy no Netlify - Cezi Exchange Banking

## Como fazer o deploy

### Opção 1: Deploy Manual (Drag & Drop)
1. Acesse [netlify.com](https://netlify.com)
2. Faça login ou crie uma conta
3. Clique em "Deploy manually"
4. Arraste a pasta `frontend/dist/currency-converter` para a área de upload
5. Aguarde o deploy ser concluído

### Opção 2: Deploy via Git
1. Conecte o repositório GitHub no Netlify
2. Configure:
   - **Build command**: `cd frontend && npm run build`
   - **Publish directory**: `frontend/dist/currency-converter`
   - **Node version**: 18

## URLs de Demonstração

Após o deploy, a aplicação estará disponível em:
- URL temporária: `https://random-name-123456.netlify.app`
- Domínio customizado (opcional): `cezi-exchange-banking.netlify.app`

## Funcionalidades Disponíveis

### Conversão de Moedas
- USD (Dólar Americano)
- EUR (Euro)
- GBP (Libra Esterlina)
- BRL (Real Brasileiro)
- XAU (Ouro)
- BTC (Bitcoin)

### APIs Integradas
- **BCB (Banco Central do Brasil)**: Taxa oficial para BRL
- **ExchangeRate-API**: Taxas internacionais
- **CoinAPI**: Criptomoedas e metais preciosos

### Interface
- Design moderno com Angular Material
- Responsivo para mobile e desktop
- Tema inspirado no Itaú
- Animações suaves e intuitivas

## Configuração de API Backend

Para conectar com o backend local (desenvolvimento):
```typescript
// Em src/app/services/currency.service.ts
private baseUrl = 'http://localhost:8080/api/v1/currency';
```

Para conectar com backend em produção:
```typescript
// Configurar URL do backend em produção
private baseUrl = 'https://seu-backend.herokuapp.com/api/v1/currency';
```

## Monitoramento

O Netlify fornece:
- Analytics de acesso
- Logs de deploy
- Forms de contato
- Functions serverless (se necessário)

## Segurança

Configurações aplicadas via `netlify.toml`:
- Headers de segurança (XSS, CSRF protection)
- Content Security Policy
- Cache otimizado para performance
- Redirect rules para SPA Angular

## Status de Demonstração

✅ **Frontend Angular**: Totalmente funcional  
✅ **Conversão de moedas**: Operacional com APIs externas  
✅ **Interface responsiva**: Mobile-first design  
⚠️ **Backend**: Requer deploy separado (Heroku, Railway, ou similar)  
⚠️ **Autenticação JWT**: Funcional quando backend estiver online  

---

**Desenvolvido por**: Cezi Cola Senior Software Engineer  
**Arquitetura**: Enterprise-grade Angular + Spring Boot  
**Deploy**: Netlify (Frontend) + Heroku/Railway (Backend)