# Integração com API do Banco Central do Brasil (BCB)

## Implementação Realizada

### 1. API do BCB Integrada
- **Endpoint**: `https://olinda.bcb.gov.br/olinda/servico/PTAX/versao/v1/odata`
- **Serviço**: Sistema de Taxas de Câmbio (PTAX)
- **Dados**: Cotações oficiais diárias de moedas

### 2. Funcionalidades
- ✅ Busca taxa USD → BRL em tempo real
- ✅ Fallback para taxa mockada em caso de erro de rede
- ✅ Loading state durante requisição
- ✅ Tratamento de erros robusto
- ✅ Fonte oficial "Banco Central do Brasil (BCB)"

### 3. Estrutura da Requisição
```typescript
// URL construída dinamicamente
const url = `${BCB_API_URL}/CotacaoMoedaPeriodo(moeda=@moeda,dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)?@moeda='USD'&@dataInicial='${today}'&@dataFinalCotacao='${today}'&$top=1&$orderby=dataHoraCotacao%20desc&$format=json&$select=cotacaoCompra,cotacaoVenda,dataHoraCotacao`;
```

### 4. Resposta da API
```typescript
interface BCBApiResponse {
  value: Array<{
    cotacaoCompra?: number;
    cotacaoVenda?: number;
    dataHoraCotacao: string;
  }>;
}
```

### 5. Segurança e Compliance
- ✅ HTTPS oficial do governo brasileiro
- ✅ Dados oficiais para conformidade PCI DSS
- ✅ Rate limiting natural (BCB controla requisições)
- ✅ Error handling que não expõe dados sensíveis

### 6. Performance
- ✅ Requisições assíncronas com RxJS
- ✅ Operadores takeUntil para cleanup
- ✅ Fallback instantâneo em caso de erro
- ✅ Dados em tempo real do dia corrente

### 7. Próximos Passos
- [ ] Cache local para reduzir requisições
- [ ] Suporte a outras moedas (EUR, GBP, JPY)
- [ ] Histórico de taxas
- [ ] Alertas de variação cambial

## API do BCB - Detalhes Técnicos

### Parâmetros Utilizados
- `moeda='USD'`: Código da moeda (dólar americano)
- `dataInicial` e `dataFinalCotacao`: Data atual (YYYYMMDD)
- `$top=1`: Apenas a cotação mais recente
- `$orderby=dataHoraCotacao desc`: Ordenação pela data mais recente
- `$format=json`: Formato JSON
- `$select`: Campos específicos para otimizar payload

### Taxas Disponíveis
- **cotacaoCompra**: Taxa para comprar USD com BRL
- **cotacaoVenda**: Taxa para vender USD por BRL (utilizada)

### Horários de Atualização
- Dados atualizados diariamente pelo BCB
- Disponíveis após o fechamento do mercado de câmbio
- Feriados podem afetar a disponibilidade dos dados