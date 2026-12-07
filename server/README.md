# PhishLens Cloud Run Proxy

Production-ready, Google Play Policy-safe backend proxy for PhishLens.

## Privacy Guarantees
- **Strict In-Memory Processing**: Content is evaluated solely in-memory for the duration of the HTTP request.
- **Zero Logging Policy**: Raw SMS text, messages, phone numbers, and screenshot images are NEVER written to disk, database, or logging sinks.
- **API Key Isolation**: Safeguards your Gemini API and Google Safe Browsing API credentials on the server side without exposing them in client APKs.
- **Rate-Limiting**: IP-level rate limiting prevents abusive automation.

## Deployment to Google Cloud Run

```bash
# 1. Build and push container to Google Artifact Registry
gcloud builds submit --tag gcr.io/YOUR_PROJECT_ID/phishlens-proxy

# 2. Deploy to Cloud Run with environment secrets
gcloud run deploy phishlens-proxy \
  --image gcr.io/YOUR_PROJECT_ID/phishlens-proxy \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars GEMINI_API_KEY="YOUR_GEMINI_KEY",SAFE_BROWSING_API_KEY="YOUR_SAFE_BROWSING_KEY"
```
