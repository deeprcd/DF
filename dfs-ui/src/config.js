// Centralized configuration for the application using Vite environment variables
// Defaults to localhost for local development if env vars are missing

export const config = {
    apiBaseUrls: {
        inventory: import.meta.env.VITE_API_INVENTORY || 'http://localhost:8081/api/inventory',
        audit: import.meta.env.VITE_API_AUDIT || 'http://localhost:8084/api/audit-logs',
        chqSavRecord: import.meta.env.VITE_API_CHQ_SAV || 'http://localhost:8082/api/records/chq-sav',
        ccRecord: import.meta.env.VITE_API_CC || 'http://localhost:8083/api/records/cc'
    },
    pollingInterval: 5000
};
