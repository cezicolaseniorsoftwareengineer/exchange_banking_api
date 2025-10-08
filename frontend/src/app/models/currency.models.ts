export interface ConversionRequest {
    fromCurrency: string;
    toCurrency: string;
    amount: number;
}

export interface ConversionResponse {
    fromCurrency: string;
    toCurrency: string;
    originalAmount: number;
    convertedAmount: number;
    exchangeRate: number;
    timestamp: string;
    rateSource: string;
}

export interface ExchangeRate {
    fromCurrency: string;
    toCurrency: string;
    rate: number;
    timestamp: string;
    source: string;
}

export interface ApiError {
    message: string;
    status: number;
    timestamp: string;
}