import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { Subject, takeUntil, catchError, of, map, switchMap } from 'rxjs';

interface ConversionResult {
    originalAmount: number;
    convertedAmount: number;
    fromCurrency: string;
    toCurrency: string;
    exchangeRate: number;
    rateSource: string;
    timestamp: Date;
}

interface ExchangeRate {
    fromCurrency: string;
    toCurrency: string;
    rate: number;
    timestamp: Date;
}

// Interface para resposta da API do Banco Central
interface BCBApiResponse {
    value: Array<{
        cotacaoCompra?: number;
        cotacaoVenda?: number;
        dataHoraCotacao: string;
    }>;
}

// Interface para resposta da API de Criptomoedas (CoinAPI)
interface CoinApiResponse {
    rate: number;
    time: string;
}

// Interface para resposta de APIs alternativas (ExchangeRate-API)
interface ExchangeRateApiResponse {
    conversion_rate: number;
    time_last_update_unix: number;
}

@Component({
    selector: 'app-currency-converter',
    standalone: true,
    imports: [
        CommonModule,
        ReactiveFormsModule,
        MatCardModule,
        MatFormFieldModule,
        MatInputModule,
        MatButtonModule,
        MatIconModule,
        MatSelectModule,
        MatTooltipModule,
        MatProgressSpinnerModule,
        MatDividerModule
    ],
    templateUrl: './currency-converter.component.html',
    styleUrls: ['./currency-converter.component.scss']
})
export class CurrencyConverterComponent implements OnInit, OnDestroy {
    conversionForm!: FormGroup;
    supportedCurrencies: string[] = ['USD', 'EUR', 'GBP', 'XAU', 'BTC', 'BRL'];
    isLoading = false;
    conversionResult: ConversionResult | null = null;
    currentRate: ExchangeRate | null = null;
    private destroy$ = new Subject<void>();
    private readonly BCB_API_URL = 'https://olinda.bcb.gov.br/olinda/servico/PTAX/versao/v1/odata';
    private readonly COINAPI_URL = 'https://api.coinapi.io/v1/exchangerate';
    private readonly COINAPI_KEY = 'SUA_CHAVE_AQUI'; // Substituir por chave real

    constructor(private fb: FormBuilder, private http: HttpClient) { }

    getCurrencyName(code: string): string {
        const currencyNames: { [key: string]: string } = {
            'USD': '🇺🇸 Dólar Americano',
            'EUR': '🇪🇺 Euro',
            'GBP': '🇬🇧 Libra Esterlina',
            'XAU': '🏆 Ouro (Onça Troy)',
            'BTC': '₿ Bitcoin',
            'BRL': '🇧🇷 Real Brasileiro'
        };
        return currencyNames[code] || code;
    }

    ngOnInit(): void {
        this.initializeForm();
    }

    ngOnDestroy(): void {
        this.destroy$.next();
        this.destroy$.complete();
    }

    private initializeForm(): void {
        this.conversionForm = this.fb.group({
            fromCurrency: ['USD', Validators.required],
            toCurrency: ['BRL', Validators.required],
            amount: [100, [Validators.required, Validators.min(0.01)]]
        });
    }

    get amount() {
        return this.conversionForm.get('amount');
    }

    onConvert(): void {
        if (this.conversionForm.invalid) return;

        this.isLoading = true;
        const formValue = this.conversionForm.value;

        // Buscar taxa real usando múltiplas APIs
        this.getExchangeRateFromBCB(formValue.fromCurrency, formValue.toCurrency)
            .pipe(takeUntil(this.destroy$))
            .subscribe({
                next: (rate: number) => {
                    this.currentRate = {
                        fromCurrency: formValue.fromCurrency,
                        toCurrency: formValue.toCurrency,
                        rate: rate,
                        timestamp: new Date()
                    };

                    const rateSource = this.getRateSource(formValue.fromCurrency, formValue.toCurrency);

                    this.conversionResult = {
                        originalAmount: formValue.amount,
                        convertedAmount: formValue.amount * rate,
                        fromCurrency: formValue.fromCurrency,
                        toCurrency: formValue.toCurrency,
                        exchangeRate: rate,
                        rateSource: rateSource,
                        timestamp: new Date()
                    };

                    this.isLoading = false;
                },
                error: (error: any) => {
                    console.error('Erro ao buscar taxa de câmbio:', error);
                    // Fallback para taxa mockada em caso de erro
                    const fallbackRate = 5.36;
                    this.currentRate = {
                        fromCurrency: formValue.fromCurrency,
                        toCurrency: formValue.toCurrency,
                        rate: fallbackRate,
                        timestamp: new Date()
                    };

                    this.conversionResult = {
                        originalAmount: formValue.amount,
                        convertedAmount: formValue.amount * fallbackRate,
                        fromCurrency: formValue.fromCurrency,
                        toCurrency: formValue.toCurrency,
                        exchangeRate: fallbackRate,
                        rateSource: 'Taxa de fallback (erro na API)',
                        timestamp: new Date()
                    };

                    this.isLoading = false;
                }
            });
    }

    private getRateSource(fromCurrency: string, toCurrency: string): string {
        if (toCurrency === 'BRL') {
            switch (fromCurrency) {
                case 'USD':
                case 'EUR':
                case 'GBP':
                    return 'Banco Central do Brasil (BCB)';
                case 'XAU':
                    return 'ExchangeRate-API (Ouro)';
                case 'BTC':
                    return 'Coinbase API (Bitcoin)';
                default:
                    return 'BCB';
            }
        } else if (fromCurrency === 'BRL') {
            return 'BCB (Inverso)';
        } else {
            return 'ExchangeRate-API (Conversão Cruzada)';
        }
    }

    private getExchangeRateFromBCB(fromCurrency: string, toCurrency: string) {
        // Se a conversão é para BRL, usar APIs específicas
        if (toCurrency === 'BRL') {
            return this.getRateToBRL(fromCurrency);
        }

        // Se a conversão é a partir de BRL, inverter a taxa
        if (fromCurrency === 'BRL') {
            return this.getRateToBRL(toCurrency).pipe(
                map(rate => 1 / rate)
            );
        }

        // Para conversões entre outras moedas (ex: USD para EUR)
        return this.getCrossRate(fromCurrency, toCurrency);
    }

    private getRateToBRL(currency: string) {
        switch (currency) {
            case 'USD':
                return this.getUSDToBRL();
            case 'EUR':
                return this.getEURToBRL();
            case 'GBP':
                return this.getGBPToBRL();
            case 'XAU':
                return this.getGoldToBRL();
            case 'BTC':
                return this.getBTCToBRL();
            default:
                return of(1); // BRL para BRL
        }
    }

    private getUSDToBRL() {
        const today = new Date().toISOString().split('T')[0].replace(/-/g, '');
        const url = `${this.BCB_API_URL}/CotacaoMoedaPeriodo(moeda=@moeda,dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)?@moeda='USD'&@dataInicial='${today}'&@dataFinalCotacao='${today}'&$top=1&$orderby=dataHoraCotacao%20desc&$format=json&$select=cotacaoCompra,cotacaoVenda,dataHoraCotacao`;

        return this.http.get<BCBApiResponse>(url).pipe(
            takeUntil(this.destroy$),
            catchError((error: any) => {
                console.error('Erro na API do BCB (USD):', error);
                return of({ value: [] });
            }),
            map((response: BCBApiResponse) => {
                if (response.value && response.value.length > 0) {
                    const cotacao = response.value[0];
                    return cotacao.cotacaoVenda || cotacao.cotacaoCompra || 5.36;
                }
                return 5.36; // Fallback
            })
        );
    }

    private getEURToBRL() {
        const today = new Date().toISOString().split('T')[0].replace(/-/g, '');
        const url = `${this.BCB_API_URL}/CotacaoMoedaPeriodo(moeda=@moeda,dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)?@moeda='EUR'&@dataInicial='${today}'&@dataFinalCotacao='${today}'&$top=1&$orderby=dataHoraCotacao%20desc&$format=json&$select=cotacaoCompra,cotacaoVenda,dataHoraCotacao`;

        return this.http.get<BCBApiResponse>(url).pipe(
            takeUntil(this.destroy$),
            catchError((error: any) => {
                console.error('Erro na API do BCB (EUR):', error);
                return of({ value: [] });
            }),
            map((response: BCBApiResponse) => {
                if (response.value && response.value.length > 0) {
                    const cotacao = response.value[0];
                    return cotacao.cotacaoVenda || cotacao.cotacaoCompra || 5.8;
                }
                return 5.8; // Fallback EUR
            })
        );
    }

    private getGBPToBRL() {
        const today = new Date().toISOString().split('T')[0].replace(/-/g, '');
        const url = `${this.BCB_API_URL}/CotacaoMoedaPeriodo(moeda=@moeda,dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)?@moeda='GBP'&@dataInicial='${today}'&@dataFinalCotacao='${today}'&$top=1&$orderby=dataHoraCotacao%20desc&$format=json&$select=cotacaoCompra,cotacaoVenda,dataHoraCotacao`;

        return this.http.get<BCBApiResponse>(url).pipe(
            takeUntil(this.destroy$),
            catchError((error: any) => {
                console.error('Erro na API do BCB (GBP):', error);
                return of({ value: [] });
            }),
            map((response: BCBApiResponse) => {
                if (response.value && response.value.length > 0) {
                    const cotacao = response.value[0];
                    return cotacao.cotacaoVenda || cotacao.cotacaoCompra || 6.7;
                }
                return 6.7; // Fallback GBP
            })
        );
    }

    private getGoldToBRL() {
        // Ouro: Usar API alternativa ou BCB se disponível
        const exchangeUrl = `https://api.exchangerate-api.com/v4/latest/XAU`;

        return this.http.get<any>(exchangeUrl).pipe(
            takeUntil(this.destroy$),
            catchError((error: any) => {
                console.error('Erro na API de Ouro:', error);
                // Fallback: Ouro aproximadamente R$ 350.000 por onça troy
                return of(350000);
            }),
            map((response: any) => {
                if (response.rates && response.rates.BRL) {
                    return response.rates.BRL;
                }
                return 350000; // Fallback
            })
        );
    }

    private getBTCToBRL() {
        // Bitcoin: Usar API gratuita de criptomoedas
        const btcUrl = `https://api.coinbase.com/v2/exchange-rates?currency=BTC`;

        return this.http.get<any>(btcUrl).pipe(
            takeUntil(this.destroy$),
            catchError((error: any) => {
                console.error('Erro na API de Bitcoin:', error);
                // Fallback: Bitcoin aproximadamente R$ 350.000
                return of(350000);
            }),
            map((response: any) => {
                if (response.data && response.data.rates && response.data.rates.BRL) {
                    return parseFloat(response.data.rates.BRL);
                }
                return 350000; // Fallback
            })
        );
    }

    private getCrossRate(fromCurrency: string, toCurrency: string) {
        // Para conversões entre moedas que não são BRL, usar API externa
        const exchangeUrl = `https://api.exchangerate-api.com/v4/latest/${fromCurrency}`;

        return this.http.get<any>(exchangeUrl).pipe(
            takeUntil(this.destroy$),
            catchError((error: any) => {
                console.error('Erro na conversão cruzada:', error);
                return of({ rates: {} });
            }),
            map((response: any) => {
                if (response.rates && response.rates[toCurrency]) {
                    return response.rates[toCurrency];
                }
                return 1; // Fallback
            })
        );
    }

    onSwapCurrencies(): void {
        const from = this.conversionForm.get('fromCurrency')?.value;
        const to = this.conversionForm.get('toCurrency')?.value;

        this.conversionForm.patchValue({
            fromCurrency: to,
            toCurrency: from
        });
    }

    onReset(): void {
        this.conversionForm.reset({
            fromCurrency: 'USD',
            toCurrency: 'BRL',
            amount: 100
        });
        this.conversionResult = null;
        this.currentRate = null;
    }
}
