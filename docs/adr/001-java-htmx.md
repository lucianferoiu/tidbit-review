# ADR 001: Use Java and Server-Side Rendering (Thymeleaf + HTMX) over a Separate SPA

- **Date:** 2026-12-02
- **Status:** Accepted

## Context

We need a reliable server and responsive, modern UI interactions (inline editing, dynamic filtering, modals) without the overhead of maintaining two separate codebases, duplicating validation logic, or managing complex client-side state.

## Decision

Java is known to the Developers and is a solid choice for a server-side application. With it, we will render HTML on the server using **Spring Boot + Thymeleaf**, style it with **Tailwind CSS**, and use **HTMX** for dynamic partial-page updates over HTTP.

## Consequences

### Positive

- **Unified Stack:** Developers write Java and HTML templates in one repository with compile-time safety and shared validation.
- **Faster Delivery:** No need to build and version a separate JSON REST API just for our own frontend.
- **Low Runtime Overhead:** Minimal JavaScript shipped to the browser; fast initial page loads.

### Negative / Trade-offs

- **Offline Capabilities:** Not suitable if the product later requires complex offline-first browser state.
- Technical Limitations: If later it turns out we need a more complex JS SPA, we will have to adapt it.
