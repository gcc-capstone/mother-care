# API contract

## Endpoint and callers

- HTTP method and full path
- Purpose and consuming app or service
- Source revision and controller or router

## Authentication and permissions

Document the authentication mechanism, required roles, and record-level
scope the server enforces. Include session and CSRF requirements where
they apply.

## Request

List path and query parameters, required headers, and any request body.
Include validation rules and defaults that affect callers.

## Responses

| Status | Condition | Response body or headers |
| --- | --- | --- |
| | | |

Document success and error behavior verified in the controller, security
filters, or exception handling. Include response fields and caching behavior
when relevant to the caller.

## Side effects

Describe persistent writes, downstream actions, and retry behavior when
applicable. Identify any consequence a caller should account for.

## Examples, verification, and sources

Provide a synthetic request and response if they clarify the contract. Link
the implementation, relevant frontend clients, and tests. Record the
revision and checks run, and mark runtime behavior that remains unverified.
