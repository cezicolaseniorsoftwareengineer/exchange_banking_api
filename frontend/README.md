# Frontend README

## Currency Converter Frontend

Angular application for real-time currency conversion with Material Design components.

### Features

- **Real-time Conversion**: Convert currencies using live exchange rates
- **Material Design**: Modern, responsive UI with Angular Material
- **Input Validation**: Client-side validation for all user inputs
- **Error Handling**: Comprehensive error handling with user-friendly messages
- **Responsive Design**: Works on desktop, tablet, and mobile devices
- **Loading States**: Visual feedback during API calls
- **Currency Swapping**: Quick swap between source and target currencies

### Prerequisites

- Node.js 18 or higher
- npm 9 or higher
- Angular CLI 17 or higher

### Installation

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Install Angular CLI globally (if not already installed)
npm install -g @angular/cli
```

### Development

```bash
# Start development server
npm start
# or
ng serve

# The app will be available at http://localhost:4200
```

### Building

```bash
# Build for production
npm run build
# or
ng build --configuration production

# Output will be in dist/ directory
```

### Testing

```bash
# Run unit tests
npm test
# or
ng test

# Run unit tests with code coverage
ng test --code-coverage

# Run linting
npm run lint
# or
ng lint
```

### Project Structure

```
src/
├── app/
│   ├── components/
│   │   └── currency-converter/    # Main conversion component
│   ├── models/                    # TypeScript interfaces
│   ├── services/                  # API services
│   ├── app.component.*           # Root component
│   ├── app.config.ts             # App configuration
│   └── app.routes.ts             # Routing configuration
├── assets/                       # Static assets
├── styles.scss                   # Global styles
└── index.html                    # Main HTML file
```

### Configuration

The frontend connects to the backend API at `http://localhost:8080/api/v1/currency` by default. 

To change the API URL, modify the `baseUrl` in `src/app/services/currency.service.ts`.

### Deployment

For production deployment:

1. Build the application:
   ```bash
   ng build --configuration production
   ```

2. Deploy the `dist/` folder to your web server

3. Ensure your web server is configured to serve the Angular app properly (handle routing, etc.)

### Dependencies

#### Core Dependencies
- **@angular/core**: Angular framework core
- **@angular/material**: Material Design components
- **@angular/cdk**: Component Development Kit
- **rxjs**: Reactive extensions for JavaScript

#### Development Dependencies
- **@angular/cli**: Angular command line interface
- **typescript**: TypeScript compiler
- **jasmine**: Testing framework
- **karma**: Test runner

### API Integration

The frontend communicates with the Spring Boot backend through the `CurrencyService`, which provides:

- `convertCurrency()`: Convert amounts between currencies
- `getExchangeRate()`: Get current exchange rate between two currencies
- `getAllRatesForCurrency()`: Get all rates for a base currency

### Error Handling

The application includes comprehensive error handling:

- **Network Errors**: Connection issues with the backend
- **Validation Errors**: Invalid input data
- **API Errors**: Server-side errors from the backend
- **Rate Limiting**: Handling of API rate limits

All errors are displayed to users through Material Design snackbars with appropriate messaging.

### Responsive Design

The application is fully responsive and works on:

- **Desktop**: Full-featured interface
- **Tablet**: Optimized layout for medium screens
- **Mobile**: Simplified layout with touch-friendly controls

### Browser Support

- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

### Contributing

1. Follow Angular style guide
2. Use Material Design components
3. Include unit tests for new features
4. Follow TypeScript strict mode
5. Use reactive programming patterns with RxJS