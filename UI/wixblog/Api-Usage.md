# OpenAPI API Client Integration Guide

This document establishes the official guidelines and architectural standards for interacting with remote backend endpoints inside the smart components (pages) and state engines of this Angular application. 

---

## 📐 Architecture Paradigm
All outbound data transfers must bypass raw `HttpClient` structures. Instead, use the generated OpenAPI module architecture, executing calls using a single unified invocation layer. This guarantees exact type-safety across requests, responses, query parameters, and JSON payloads.

---

## ⚙️ Core Integration Conventions

### 1. Injected Reference
To communicate with any endpoint, inject the central token interface:
* **Import path:** `@core/service/api/api`
* **Symbol:** `Api`

### 2. Functional Endpoint Imports
Every distinct endpoint operation is generated as a standalone operational function inside the `fn` partition of your module layer.
* **Import path schema:** `@core/service/api/fn/[domain]/[operationName]`

### 3. Execution Pattern
Always pass the functional endpoint reference as the primary argument into the `Api.invoke()` engine runner.

---

## 📝 Reference Code Archetype

Apply this boilerplate configuration across your feature smart components and page nodes:

```typescript
import { Component, OnInit, inject, signal } from '@angular/core';
import { Api } from '@core/service/api/api';
import { login } from '@core/service/api/fn/auth/login';

@Component({
  selector: 'app-login-page',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginPageComponent implements OnInit {
  // 1. Inject the central API client engine
  private api = inject(Api);

  // 2. Manage clean state tracking using local signals
  loading = signal<boolean>(false);
  errorMessage = signal<string | null>(null);

  async onFormSubmit(credentials: any) {
    this.loading.set(true);
    this.errorMessage.set(null);

    try {
      // 3. Execute the endpoint function via the .invoke wrapper method
      const response = await this.api.invoke(login, { 
        body: { 
          username: credentials.username, 
          password: credentials.password 
        } 
      });
      
      // 4. The response object is the typed JSON response directly:
      // { accessToken: 'jwt...', expiresIn: 1800, tokenType: 'Bearer', userRole: 'USER' }
      if (response?.accessToken) {
        localStorage.setItem('wixblog.auth', JSON.stringify({
          accessToken: response.accessToken,
          expiresAt: Date.now() + (response.expiresIn * 1000),
        }));
        
        // Propagate changes cleanly to global stores here...
      }
    } catch (error: any) {
      this.errorMessage.set(error?.message || 'Authentication processing failed.');
    } finally {
      this.loading.set(false);
    }
  }
}
```

---

## 🚫 Anti-Patterns to Avoid
* ❌ **Do not** import `HttpClient` into components for feature business endpoints.
* ❌ **Do not** write manual custom type definitions for requests/responses; always pull the generated models from the api module.
* ❌ **Do not** parse raw JSON values directly without verifying truthy properties on the `response` container.