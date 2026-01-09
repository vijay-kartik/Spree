# Spree

A backend server for a personal finance management app.

## Running the Application

```bash
./gradlew run
```

The server will start on `http://localhost:8080`

## API Endpoints

### Auth

- `POST /auth/login`
- `POST /auth/refresh`

### Plans

- `POST /plans`
- `GET /plans`
- `GET /plans/{planId}`

### Budget / Months

- `GET /plans/{planId}/months/{yyyy-mm}` - Returns month header + categories state
- `POST /plans/{planId}/assignments:batch` - Apply assignment deltas

### Accounts / Register

- `POST /plans/{planId}/accounts`
- `GET /plans/{planId}/accounts`
- `GET /accounts/{accountId}/transactions?since=...`
- `POST /accounts/{accountId}/transactions`
- `PATCH /transactions/{transactionId}`

### Reconcile

- `POST /accounts/{accountId}/reconcile`

### Sync

- `GET /plans/{planId}/sync?sinceToken=...`
- `POST /plans/{planId}/mutations` - Batch push of client mutations

## Building

```bash
./gradlew build
```

## Testing

```bash
./gradlew test
```
