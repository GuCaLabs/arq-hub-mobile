# Guia de Integração e Especificação ArqHub (Mobile Android)

Este documento centraliza as regras de negócio, fluxogramas de processos, especificações completas de endpoints de API e a paleta de cores do Design System do **ArqHub**. É formatado especificamente para guiar o agente de desenvolvimento no Android Studio.

---

## 1. Design System & Paleta de Cores

O ArqHub utiliza uma paleta moderna baseada em Tailwind CSS tradicional, alternando harmonicamente entre modos Claro e Escuro. Seguem os códigos hexadecimais para configuração no arquivo XML de cores ou Compose Theme no Android:

### 1.1 Cores de Marca (Brand Colors)
*   **Primary (Blue/Azul):** `#2563EB` (Tailwind `blue-600`) — Cor de destaque para ações principais e botões de envio.
*   **Primary Accent:** `#1D4ED8` (Tailwind `blue-700`) — Estado de hover/pressionado do botão azul.
*   **Light Primary Tint:** `#EFF6FF` (Tailwind `blue-50`) ou `#1E3A8A` com opacidade (no tema escuro) — Utilizado para fundos selecionados de botões, tags ou caixas de destaque primário.

### 1.2 Cores de Background (Superfícies & Telas)
*   **Modo Claro (Light Mode):**
    *   Fundo de Tela principal: `#F9FAFB` (Tailwind `gray-50`)
    *   Fundo de Cards/Superfícies: `#FFFFFF` (White)
    *   Fundos Secundários: `#F3F4F6` (Tailwind `gray-100`)
*   **Modo Escuro (Dark Mode):**
    *   Fundo de Tela principal: `#030712` (Tailwind `gray-950`)
    *   Fundo de Cards/Superfícies: `#111827` (Tailwind `gray-900`)
    *   Fundos Secundários: `#1F2937` (Tailwind `gray-800`)

### 1.3 Cores de Tipografia (Texto)
*   **Modo Claro:**
    *   Destaques/Títulos: `#111827` (Tailwind `gray-900`)
    *   Corpo de texto: `#374151` (Tailwind `gray-700`)
    *   Texto secundário/apoio: `#6B7280` (Tailwind `gray-500`)
*   **Modo Escuro:**
    *   Destaques/Títulos: `#FFFFFF` (White)
    *   Corpo de texto: `#D1D5DB` (Tailwind `gray-300`)
    *   Texto secundário/apoio: `#9CA3AF` (Tailwind `gray-400`)

### 1.4 Cores de Bordas e Divisores
*   **Modo Claro:** `#E5E7EB` (Tailwind `gray-200`) ou `#F3F4F6` (Tailwind `gray-100`)
*   **Modo Escuro:** `#1F2937` (Tailwind `gray-800`) ou `#374151` (Tailwind `gray-700`)

### 1.5 Cores de Estado (Status Badges)
*   **Success (Sucesso/Completo):** Fundo `#DCFCE7` com Texto `#15803D` (Tailwind `green-100`/`green-700`) — ex: Status `COMPLETED` ou `APPROVED`.
*   **Pending (Aguardando/Pendente):** Fundo `#FEF9C3` com Texto `#A16207` (Tailwind `yellow-100`/`yellow-700`) — ex: Status `PENDING` ou `ONBOARDING`.
*   **Failed (Erro/Inativo):** Fundo `#FEE2E2` com Texto `#B91C1C` (Tailwind `red-100`/`red-700`) — ex: Status `FAILED` ou Alertas de Erro.

---

## 2. Fluxos Lógicos de Processo (Flowcharts)

### 2.1 Autenticação e Token Rotation (Refresh)
O app utiliza o Firebase Auth SDK para fazer o login inicial (gerando um ID Token). O backend troca esse ID Token por um par de tokens JWT próprios (`accessToken` e `refreshToken`).

```mermaid
sequenceDiagram
    autonumber
    actor App as App Android (Kotlin)
    participant FA as Firebase Auth SDK
    participant API as Backend ArqHub (BFF)

    App->>FA: 1. Autenticação (Google/Apple/Senha) -> Retorna ID Token
    App->>API: 2. POST /auth/login { provider: "firebase", idToken: "..." }
    Note over API: Valida ID do Firebase + Cria/Busca registro de Usuário
    API-->>App: 3. Retorna { accessToken, refreshToken, expiresIn, user }
    Note over App: Salva tokens em armazenamento seguro (EncryptedSharedPreferences)

    opt Renovação de Sessão (Token Expirado)
        Note over App: Deteca expiração do accessToken (ou recebe HTTP 401)
        App->>API: 4. POST /auth/refresh { refreshToken: "..." }
        Note over API: Revoga o token anterior e rotaciona
        API-->>App: 5. Retorna novos { accessToken, refreshToken }
    end
```

### 2.2 Convite e Entrada de Cliente no Projeto
Clientes não podem se auto-cadastrar em projetos sem um convite prévio do arquiteto proprietário.

```mermaid
sequenceDiagram
    autonumber
    actor Arq as Arquiteto (Web)
    actor Cli as Cliente (Mobile App)
    participant API as Backend

    Arq->>API: 1. POST /workspaces/{id}/persons (Cadastra contato do cliente)
    Arq->>API: 2. POST /projects/{id}/persons (Vincula contato ao projeto)
    Arq->>API: 3. POST /projects/{id}/invites (Gera código de convite de 8 dígitos)
    API-->>Arq: Retorna código (ex: A1B2C3D4)
    Note over Arq, Cli: Arquiteto envia código por WhatsApp/Email
    Cli->>FA: 4. Cliente faz login no App (conecta via e-mail correspondente)
    Cli->>API: 5. POST /projects/join { code: "A1B2C3D4" }
    API-->>Cli: Vincula e cria ProjectMember como "PENDING"
    Arq->>API: 6. POST /projects/{id}/members/{memberId}/approve
    API-->>Arq: Retorna "APPROVED"
    Note over Cli: Cliente agora pode visualizar e baixar os documentos
```

### 2.3 Upload Físico de Arquivos (Descentralizado)
Os uploads de arquivos são feitos de forma segura e direta via URL assinada (Cloudflare R2), sem onerar a banda do próprio servidor de backend.

```mermaid
sequenceDiagram
    autonumber
    actor App as App Android
    participant API as Backend ArqHub
    participant R2 as Cloudflare R2 Bucket

    App->>API: 1. POST /projects/{id}/documents { fileName, mimeType, size, folderId }
    API->>API: Cria registro temporário de Documento no Banco (Status: PENDING)
    API-->>App: 2. Retorna URL de Upload { documentId, uploadUrl, storageKey }
    
    App->>R2: 3. HTTP PUT [uploadUrl] com corpo binário do arquivo
    Note over App, R2: Cabeçalho 'Content-Type' idêntico ao 'mimeType' informado.<br/>Não envie header 'Authorization' para o R2.
    R2-->>App: 4. Retorna 200 OK (Upload Sucedido)
    
    App->>API: 5. PATCH /documents/{id}/status { status: "COMPLETED" }
    API-->>App: 6. Retorna registro de Documento finalizado
```

---

## 3. Estrutura Padrão de API

### 3.1 Base URL
A API é versionada sob: `/api/v1`

### 3.2 Envelope de Sucesso (HTTP 200/201)
```json
{
  "success": true,
  "data": { }
}
```

### 3.3 Envelope de Erro (HTTP 4xx/5xx)
```json
{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Mensagem detalhada e amigável.",
  "details": {}
}
```

---

## 4. Referência dos Endpoints

Todos os endpoints autenticados exigem o cabeçalho:
`Authorization: Bearer <accessToken>`

### 4.1 Módulo: Saúde (Health Check)
*   `GET /health` [PÚBLICO]
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": {
            "status": "ok",
            "database": "ok",
            "timestamp": "2026-07-20T21:00:00.000Z"
          }
        }
        ```

### 4.2 Módulo: Autenticação
*   `POST /auth/login` [PÚBLICO]
    *   **Body:**
        ```json
        {
          "provider": "firebase",
          "idToken": "<firebase-id-token>"
        }
        ```
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": {
            "accessToken": "eyJ...",
            "refreshToken": "eyJ...",
            "expiresIn": 3600,
            "user": {
              "id": "uuid",
              "email": "user@email.com",
              "name": "User Name",
              "avatarUrl": "https://...",
              "status": "ACTIVE",
              "emailVerified": true
            }
          }
        }
        ```

*   `POST /auth/refresh` [PÚBLICO]
    *   **Body:**
        ```json
        {
          "refreshToken": "<refresh-token>"
        }
        ```
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": {
            "accessToken": "eyJ...",
            "refreshToken": "eyJ...",
            "expiresIn": 3600
          }
        }
        ```

*   `POST /auth/magic-link` [PÚBLICO]
    *   **Body:**
        ```json
        {
          "token": "<magic-token-enviado-no-email>"
        }
        ```
    *   **Response 200:** Retorna o mesmo envelope que o `/login`.

*   `POST /auth/magic-link/send`
    *   **Body:**
        ```json
        {
          "redirect": "https://..."
        }
        ```
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": {
            "message": "Magic link sent successfully",
            "email": "user@email.com"
          }
        }
        ```

### 4.3 Módulo: Usuários
*   `GET /users/me`
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": {
            "id": "uuid",
            "email": "user@email.com",
            "name": "User Name",
            "avatarUrl": "https://...",
            "status": "ACTIVE",
            "emailVerified": true,
            "createdAt": "2026-07-20T21:00:00.000Z"
          }
        }
        ```

### 4.4 Módulo: Escritórios (Workspaces)
*   `POST /workspaces`
    *   **Body:**
        ```json
        {
          "name": "Escritório de Arquitetura",
          "slug": "escritorio-de-arquitetura",
          "phone": "(11) 99999-9999",
          "website": "https://...",
          "cau": "A123456-7"
        }
        ```
    *   **Response 201:** `data: { workspace: { id, name, slug... }, membership: { role: "OWNER" } }`

*   `GET /workspaces`
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": [
            {
              "id": "uuid",
              "name": "Nome do Workspace",
              "slug": "nome-do-workspace",
              "status": "ACTIVE",
              "role": "OWNER"
            }
          ]
        }
        ```

*   `GET /workspaces/{id}`
    *   **Response 200:** `data: { id, name, slug, status, role, membersCount }`

*   `PATCH /workspaces/{id}`
    *   **Body:** `fields a serem atualizados (name, phone, etc)`
    *   **Response 200:** `data: workspace atualizado`

*   `POST /workspaces/{id}/complete-onboarding`
    *   **Response 200:** Altera status de `ONBOARDING` para `ACTIVE`.

*   `POST /workspaces/{id}/invites`
    *   **Body:** `{"role": "ADMIN"}` (role do futuro membro)
    *   **Response 201:** `data: { code, role, active, expiresAt }`

*   `POST /workspaces/join`
    *   **Body:** `{"code": "X1Y2Z3W4"}`
    *   **Response 201:** `data: { workspaceId, userId, role, joinedAt }`

### 4.5 Módulo: Contatos (Persons)
*   `POST /workspaces/{id}/persons`
    *   **Body:** `{"name": "Contato", "email": "contato@email.com", "phone": "..."}`
    *   **Response 201:** `data: Person criada`

*   `GET /workspaces/{id}/persons`
    *   **Response 200:** `data: List<Person>`

*   `PATCH /persons/{id}`
    *   **Body:** `Campos para atualização`

### 4.6 Módulo: Projetos
*   `POST /workspaces/{id}/projects`
    *   **Body:** `{"name": "Projeto residencial", ...}` (Workspace precisa estar ACTIVE)
    *   **Response 201:** `data: Project`

*   `GET /workspaces/{id}/projects`
    *   **Response 200:** `data: List<Project>`

*   `GET /projects/{id}`
    *   **Response 200:** `data: Project`

*   `POST /projects/{id}/persons`
    *   **Body:** `{"personId": "uuid"}`
    *   **Response 201:** Vincula uma Person ativa do workspace ao projeto.

*   `POST /projects/{id}/invites`
    *   **Response 201:** `data: { code: "A1B2C3D4", active: true }`

*   `POST /projects/join`
    *   **Body:** `{"code": "A1B2C3D4"}`
    *   **Response 201:** Conecta o cliente logado ao projeto em estado `PENDING`.

*   `POST /projects/{id}/members/{memberId}/approve`
    *   **Response 200:** Altera o status do ProjectMember de `PENDING` para `APPROVED`.

### 4.7 Módulo: Documentos e Pastas
*   `GET /projects/{id}/documents`
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": {
            "folders": [
              {
                "id": "uuid",
                "name": "Imagens Finais",
                "parentFolderId": null
              }
            ],
            "documents": [
              {
                "id": "uuid",
                "fileName": "planta.jpg",
                "mimeType": "image/jpeg",
                "size": "504812",
                "folderId": "uuid",
                "uploadStatus": "COMPLETED"
              }
            ]
          }
        }
        ```

*   `POST /projects/{id}/folders`
    *   **Body:** `{"name": "Nome da Pasta", "parentFolderId": null}`
    *   **Response 201:** `data: Folder`

*   `POST /projects/{id}/documents` (Fase 1 - Preparar Upload)
    *   **Body:** `{"fileName": "plant.dwg", "mimeType": "application/octet-stream", "size": "10000", "folderId": "uuid"}`
    *   **Response 201:**
        ```json
        {
          "success": true,
          "data": {
            "document": {
              "id": "uuid-do-documento",
              "uploadStatus": "PENDING"
            },
            "uploadUrl": "https://pub-c6773809bf7a4018b9e4e2ffb566b108.r2.dev/workspaces/... (URL assinada do R2)",
            "storageKey": "workspaces/.../uuid.dwg"
          }
        }
        ```

*   `PATCH /documents/{id}/status` (Fase 2 - Confirmar ou Falhar Upload)
    *   **Body:** `{"status": "COMPLETED"}` ou `{"status": "FAILED"}`
    *   **Response 200:** Atualiza o status do documento para indexação.

*   `GET /documents/{id}/download` (Visualizar / Baixar Arquivo)
    *   **Response 200:**
        ```json
        {
          "success": true,
          "data": {
            "url": "https://pub-c6773809bf7a4018b9e4e2ffb566b108.r2.dev/workspaces/... (URL de acesso assinada)"
          }
        }
        ```
    *   **Nota Importante:** Essa chamada retorna o JSON com o campo `url`. Para fazer o download físico ou visualizar no Android (ex: num visualizador de PDF ou biblioteca de exibição de imagens), o aplicativo deve abrir a `url` retornada usando um navegador/visualizador ou fazer a requisição de download direto **em cima da URL do campo `url`** (o que evita regras de CORS a nível de API).

*   `DELETE /documents/{id}`
    *   **Response 200:** Executa exclusão lógica (Soft Delete) marcando o campo `deletedAt`.

---

## 5. Dicionário de Códigos de Erro (API Error Codes)

| `code` | HTTP Status | Causa | Conselho de Implementação (Kotlin) |
| :--- | :--- | :--- | :--- |
| `VALIDATION_ERROR` | `400` | Campos ausentes ou incorretos no payload | Trate localmente no Android com validador de formulário para evitar bater na rede. |
| `UNAUTHORIZED` | `401` | Token JWT do backend ausente ou expirado | Encaminhe o usuário de volta para o login. |
| `TOKEN_EXPIRED` | `401` | Access Token expirou | Chame o interceptor de `POST /auth/refresh`. |
| `TOKEN_INVALID` | `401` | Assinatura ou estrutura de Token incorreta | Faça logout imediato do usuário. |
| `FORBIDDEN` | `403` | O usuário não possui permissão para este recurso | Mostre aviso de "Sem permissão" ou desabilite botões na interface. |
| `NOT_FOUND` | `404` | Recurso (projeto, workspace, arquivo) não localizado | Mostre um estado vazio (Empty State) correspondente na UI. |
| `CONFLICT` | `409` | Registro já cadastrado (ex: slug ou e-mail de contato) | Exiba erro amigável ao usuário (ex: "Este e-mail de contato já está cadastrado"). |
| `RATE_LIMIT_EXCEEDED`| `429` | Limite de requisições excedido temporariamente | Implemente um atraso e tente novamente (Exponential Backoff). |
| `INTERNAL_ERROR` | `500` | Falha desconhecida no servidor | Exiba "Tente novamente mais tarde". |
