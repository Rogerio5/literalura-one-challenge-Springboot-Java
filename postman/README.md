# LiterAlura Enterprise API - Postman

API version: 3.1.0

## Collections

- Enterprise V3.1: reference collection with 13 requests.
- ReadOnly Regression: automated suite with 10 GET requests.
- Local Environment: local API configuration.

## Automated regression

The read-only suite includes 70 Postman test blocks:

- HTTP response status
- JSON parsing and content type
- Book and author response structure
- Actuator health
- Kafka array response
- OpenAPI metadata and operation inventory
- Standard error responses
- Error sanitization
- Request ID presence

## Requirements

- Node.js
- npm
- Newman 6.2.3
- LiterAlura API running on port 8081

## Local execution

Run from the repository root:

```powershell
powershell -NoProfile -File postman/run-regression.ps1
```

The runner uses the isolated Newman installation located at:

LOCALAPPDATA/Sabino/Tools/LiterAlura/Newman-6.2.3

Reports are stored outside the repository in:

LOCALAPPDATA/Sabino/Evidence/LiterAlura

## Safety

The automated runner executes only the read-only collection.

The reference collection contains write operations.
Do not execute it against operational data without explicit approval.
The allowWrites variable is disabled by default but is not a
server-side security control.

## Acceptance

- 10 HTTP requests completed
- 70 assertions passed
- Zero assertion failures
- Zero request failures
- Zero write requests
- JSON and JUnit reports validated

## Known limitations

- Custom Request ID propagation requires investigation.
- Actuator Health does not return X-Request-ID.
- Kafka event item validation requires a populated dataset.
- Complete positive CRUD integration tests are pending.
- CI/CD integration is planned but not yet implemented.

No production deployment or external API security certification
is implied by this local acceptance.