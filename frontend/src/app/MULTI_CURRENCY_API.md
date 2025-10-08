# Implementação de Múltiplas Moedas - APIs de Conversão

## ✅ Moedas Implementadas

### 1. **USD → BRL** (Dólar Americano)
- **API**: Banco Central do Brasil (BCB)
- **Endpoint**: `/CotacaoMoedaPeriodo`
- **Moeda BCB**: 'USD'
- **Tipo**: Oficial, dados diários

### 2. **EUR → BRL** (Euro)
- **API**: Banco Central do Brasil (BCB)
- **Endpoint**: `/CotacaoMoedaPeriodo`
- **Moeda BCB**: 'EUR'
- **Tipo**: Oficial, dados diários

### 3. **GBP → BRL** (Libra Esterlina)
- **API**: Banco Central do Brasil (BCB)
- **Endpoint**: `/CotacaoMoedaPeriodo`
- **Moeda BCB**: 'GBP'
- **Tipo**: Oficial, dados diários

### 4. **XAU → BRL** (Ouro - Onça Troy)
- **API**: ExchangeRate-API
- **Endpoint**: `https://api.exchangerate-api.com/v4/latest/XAU`
- **Fallback**: R$ 350.000 por onça troy
- **Tipo**: Dados de mercado

### 5. **BTC → BRL** (Bitcoin)
- **API**: Coinbase API
- **Endpoint**: `https://api.coinbase.com/v2/exchange-rates?currency=BTC`
- **Fallback**: R$ 350.000 por BTC
- **Tipo**: Dados de criptomoeda em tempo real

### 6. **BRL** (Real Brasileiro)
- **Conversão**: Inversa das taxas acima
- **Método**: Taxa original / 1
- **Exemplo**: BRL → USD = 1 / (USD → BRL)

## 🔄 Tipos de Conversão Suportados

### Para BRL (Real Brasileiro)
```typescript
USD → BRL  // BCB Oficial
EUR → BRL  // BCB Oficial  
GBP → BRL  // BCB Oficial
XAU → BRL  // ExchangeRate-API
BTC → BRL  // Coinbase API
```

### A partir de BRL
```typescript
BRL → USD  // BCB Inverso
BRL → EUR  // BCB Inverso
BRL → GBP  // BCB Inverso
BRL → XAU  // ExchangeRate-API Inverso
BRL → BTC  // Coinbase Inverso
```

### Conversões Cruzadas
```typescript
USD → EUR  // ExchangeRate-API
EUR → GBP  // ExchangeRate-API
XAU → BTC  // ExchangeRate-API
// ... todas as combinações
```

## 📡 APIs Utilizadas

### 1. Banco Central do Brasil (BCB)
```typescript
const BCB_URL = 'https://olinda.bcb.gov.br/olinda/servico/PTAX/versao/v1/odata';
// Moedas: USD, EUR, GBP
// Dados oficiais diários
// Sem necessidade de API key
```

### 2. ExchangeRate-API
```typescript
const EXCHANGE_URL = 'https://api.exchangerate-api.com/v4/latest/';
// Moedas: XAU (Ouro) e conversões cruzadas
// Gratuito até 1500 requests/mês
// Sem necessidade de API key
```

### 3. Coinbase API
```typescript
const COINBASE_URL = 'https://api.coinbase.com/v2/exchange-rates';
// Criptomoedas: BTC, ETH, etc.
// Gratuito para consultas básicas
// Sem necessidade de API key
```

## 🎨 Interface de Usuário

### Seletor de Moedas
```html
USD → 🇺🇸 Dólar Americano
EUR → 🇪🇺 Euro
GBP → 🇬🇧 Libra Esterlina
XAU → 🥇 Ouro (Onça Troy)
BTC → ₿ Bitcoin
BRL → 🇧🇷 Real Brasileiro
```

### Fonte da Taxa
- **BCB**: "Banco Central do Brasil (BCB)"
- **Ouro**: "ExchangeRate-API (Ouro)"
- **Bitcoin**: "Coinbase API (Bitcoin)"
- **Cruzada**: "ExchangeRate-API (Conversão Cruzada)"
- **Inversa**: "BCB (Inverso)"

## 🛡️ Tratamento de Erros

### Fallback por Moeda
```typescript
USD: 5.36   // Taxa aproximada atual
EUR: 5.8    // Taxa aproximada atual
GBP: 6.7    // Taxa aproximada atual
XAU: 350000 // ~R$ 350k por onça troy
BTC: 350000 // ~R$ 350k por Bitcoin
```

### Estratégia de Fallback
1. **Tentativa 1**: API principal (BCB/Coinbase/ExchangeRate)
2. **Tentativa 2**: API alternativa (se aplicável)
3. **Fallback**: Taxa fixa predefinida
4. **Error Display**: Mostra fonte "Taxa de fallback (erro na API)"

## 📊 Códigos de Moeda

| Código | Nome | Emoji | Tipo |
|--------|------|-------|------|
| USD | Dólar Americano | 🇺🇸 | Fiat |
| EUR | Euro | 🇪🇺 | Fiat |
| GBP | Libra Esterlina | 🇬🇧 | Fiat |
| XAU | Ouro (Onça Troy) | 🥇 | Commodity |
| BTC | Bitcoin | ₿ | Crypto |
| BRL | Real Brasileiro | 🇧🇷 | Fiat |

## 🔧 Métodos Implementados

### Principais
```typescript
getExchangeRateFromBCB(from, to)  // Router principal
getRateToBRL(currency)            // Para conversões → BRL
getCrossRate(from, to)           // Para conversões cruzadas
```

### Por Moeda
```typescript
getUSDToBRL()  // BCB USD
getEURToBRL()  // BCB EUR
getGBPToBRL()  // BCB GBP
getGoldToBRL() // ExchangeRate XAU
getBTCToBRL()  // Coinbase BTC
```

### Utilitários
```typescript
getCurrencyName(code)    // Nome amigável + emoji
getRateSource(from, to)  // Fonte da taxa
```

## 🚀 Próximas Melhorias

1. **Cache Local**: Armazenar taxas por 5-15 minutos
2. **Mais Criptos**: ETH, ADA, DOT, MATIC
3. **Histórico**: Gráficos de variação
4. **Alertas**: Notificações de mudança de taxa
5. **Offline**: Service Worker com últimas taxas
6. **API Keys**: Configuração de chaves próprias