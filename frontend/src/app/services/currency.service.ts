import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, retry } from 'rxjs/operators';
import { ConversionRequest, ConversionResponse, ExchangeRate } from '../models/currency.models';

@Injectable({
    providedIn: 'root'
})
export class CurrencyService {
    private readonly baseUrl = 'http://localhost:8080/api/v1/currency';

    constructor(private http: HttpClient) { }

    /**
     * Converts currency from one type to another.
     */
    convertCurrency(request: ConversionRequest): Observable<ConversionResponse> {
        return this.http.post<ConversionResponse>(`${this.baseUrl}/convert`, request)
            .pipe(
                retry(2),
                catchError(this.handleError)
            );
    }

    /**
     * Converts currency using GET method (alternative endpoint).
     */
    convertCurrencyGet(from: string, to: string, amount: number): Observable<ConversionResponse> {
        const params = new HttpParams()
            .set('from', from)
            .set('to', to)
            .set('amount', amount.toString());

        return this.http.get<ConversionResponse>(`${this.baseUrl}/convert`, { params })
            .pipe(
                retry(2),
                catchError(this.handleError)
            );
    }

    /**
     * Gets the current exchange rate between two currencies.
     */
    getExchangeRate(from: string, to: string): Observable<ExchangeRate> {
        const params = new HttpParams()
            .set('from', from)
            .set('to', to);

        return this.http.get<ExchangeRate>(`${this.baseUrl}/rate`, { params })
            .pipe(
                retry(2),
                catchError(this.handleError)
            );
    }

    /**
     * Gets all available exchange rates for a base currency.
     */
    getAllRatesForCurrency(currency: string): Observable<ExchangeRate[]> {
        return this.http.get<ExchangeRate[]>(`${this.baseUrl}/rates/${currency}`)
            .pipe(
                retry(2),
                catchError(this.handleError)
            );
    }

    /**
     * Gets list of supported currencies.
     */
    getSupportedCurrencies(): string[] {
        return ['USD', 'BRL', 'EUR', 'GBP', 'JPY', 'CAD', 'AUD', 'CHF'];
    }

    /**
     * Error handler for HTTP requests.
     */
    private handleError(error: any): Observable<never> {
        console.error('Currency service error:', error);

        let errorMessage = 'An error occurred while processing your request.';

        if (error.error?.message) {
            errorMessage = error.error.message;
        } else if (error.status === 0) {
            errorMessage = 'Unable to connect to the server. Please check your connection.';
        } else if (error.status >= 400 && error.status < 500) {
            errorMessage = 'Invalid request. Please check your input.';
        } else if (error.status >= 500) {
            errorMessage = 'Server error. Please try again later.';
        }

        return throwError(() => new Error(errorMessage));
    }
}