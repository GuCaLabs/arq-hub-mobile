# Guia de Integração ArqHub — Mobile (Android)

Este documento descreve detalhadamente o fluxo de funcionamento, regras de negócio, dados e barramento de APIs do backend do **ArqHub** (BFF Next.js). Ele deve ser usado pelo agente do Android Studio para implementar e testar o consumo de rede no app Android.

---

## 1. Visão Geral da Arquitetura e Domínio

O ArqHub é um SaaS para escritórios de arquitetura gerenciarem projetos, clientes, documentos e equipe. O backend é um **BFF (Backend For Frontend)** que centraliza segurança, permissões e regras de negócio.

### Princípios de Domínio
1. **O Usuário pertence à plataforma (`User`):** Um usuário possui apenas uma conta global (`User`) com email único na plataforma. Ele pode pertencer a múltiplos escritórios (`Workspace`) e projetos (`Project`), cada um com papéis (`roles`) contextuais diferentes.
2. **O Workspace representa o escritório:** Tudo pertence a um workspace: projetos, pessoas cadastradas, documentos, configurações do escritório e assinatura.
3. **Pessoas (`Person`):** Representa um cadastro de contato feito pelo arquiteto (ex: cliente, fornecedor, engenheiro). Uma `Person` pode existir no sistema **sem ter uma conta criada**. Quando essa pessoa de fato se cadastrar na plataforma por conta própria, o backend faz o vínculo `Person ──▶ User` (usando o email correspondente).
4. **Associação de Projetos:**
   - **`ProjectPerson`:** Vínculo de negócio (ex: o contato X está associado ao projeto Y).
   - **`ProjectMember`:** Usuário de fato autenticado com autorização de acesso ao projeto (ex: cliente com login aprovado para visualizar pastas).
5. **Clean Architecture:** O backend segue Clean Architecture. A validação de payloads de API é feita estritamente no controlador via esquemas **Zod** antes de acionar os use-cases do domínio.

---

## 2. Fluxograma de Negócio (Flowcharts)

Aqui estão representados os fluxos lógicos fundamentais em formato textual e diagramas Mermaid.

### 2.1 Autenticação e Token Rotation
O Firebase Authentication é utilizado exclusivamente como provedor de identidade primário (Identity Provider - ID Token). O backend valida este ID Token no Firebase Admin e gera um par de JWT próprio (Access + Refresh Token).

```mermaid
sequenceDiagram
    autonumber
    actor App as App Android
    participant FA as Firebase Auth (SDK)
    participant API as Backend ArqHub (BFF)
Fa->>App: 1. Login com Google/Apple/Email -> Retorna ID Token
    App->>API: POST /auth/login { provider: "firebase", idToken: "..." }
    Note over API: Valida ID Token via Firebase Admin
    Note over API: Busca/Cria User + Identity no PostgreSQL
    API->>App: Retorna JWT (accessToken, refreshToken, expiresIn, user)
    Note over App: Salva tokens de forma segura (EncryptedSharedPreferences)

    opt Atualização de Token (Token Rotation)
        App->>API: POST /auth/refresh { refreshToken: "..." }
        Note over API: Roda ciclo de Refresh Token Rotation (revoga e destrói o antigo)
        API->>App: Retorna novos accessToken + refreshToken
    end
```

### 2.2 Onboarding do Workspace
Um usuário pode criar apenas **um** Workspace onde é dono (`OWNER`). Ele inicia em estado de `ONBOARDING` e passa a ser ativo (`ACTIVE`) somente após a chamada de conclusão de onboarding.

```mermaid
graph TD
    A[Usuário faz primeiro Login] --> B{Tem Workspace?}
    B -- Não --> C[POST /workspaces `Status: ONBOARDING`]
    C --> D[Cria WorkspaceMember como OWNER + Cria TRIAL Subscription]
    D --> E[POST /workspaces/{id}/complete-onboarding]
    E --> F[Workspace status torna-se ACTIVE]
    B -- Sim --> G[Entra diretamente na Home do Workspace]
```

### 2.3 Convite e Entrada de Cliente no Projeto
A entrada de clientes respeita a seguinte sequência estruturada:

```mermaid
sequenceDiagram
    autonumber
    actor Proprietario as Arquiteto (Web/Mobile)
    actor Cliente as Cliente (Mobile)
    participant API as Backend (BFF)

    Proprietario->>API: 1. POST /workspaces/{wsId}/persons (Cria contato Person do cliente)
    Proprietario->>API: 2. POST /projects/{projId}/persons (Associa Person ao projeto)
    Proprietario->>API: 3. POST /projects/{projId}/invites (Gera convite)
    API-->>Proprietario: Retorna código de convite (ex: A1B2C3D4)
    Note over Proprietario, Cliente: Arquiteto envia o código para o cliente por WhatsApp/Email
    
    Cliente->>FA: 4. Primeiro Login do Cliente -> Cria conta User (email coincide com a Person)
    Note over API: O sistema vincula automaticamente a Person ao User via trigger/email match
    Cliente->>API: 5. POST /projects/join { code: "A1B2C3D4" }
    API-->>Cliente: Cria ProjectMember em estado PENDING
    
    Proprietario->>API: 6. POST /projects/{projId}/members/{memberId}/approve
    API-->>Proprietario: ProjectMember torna-se APPROVED (Aprovado)
    Note over Cliente: O Cliente consegue visualizar e acessar a estrutura do projeto
```

### 2.4 Fluxo de Presigned Upload de Documentos (R2 Storage)
O upload físico de arquivos é feito de forma descentralizada. O cliente solicita uma URL de upload e sobe o arquivo diretamente para o Bucket Cloudflare R2 antes de consolidar seu status.

```mermaid
sequenceDiagram
    autonumber
    actor App as App Android
    participant API as Backend Backend (BFF)
    participant R2 as Cloudflare R2 Storage (S3 API)

    App->>API: POST /projects/{id}/documents { fileName, mimeType, size, folderId }
    API->>API: Cria registro Document "PENDING" e gera storageKey
    API->>API: Gera Presigned PUT URL via S3/R2 Client
    API-->>App: Retorna { document, storageKey, uploadUrl }
    
    App->>R2: HTTP PUT [uploadUrl] com Raw Body (Headers correspondendo ao MimeType)
    R2-->>App: Retorna 200 OK (Arquivo enviado)
    
    App->>API: PATCH /documents/{docId}/status { status: "COMPLETED" }
    API-->>App: Retorna Document atualizado
```

---

## 3. Estados Operacionais (Enums de Negócio)

Ao mapear as classes Kotlin, utilize estritamente os seguintes Enums de domínio:

*   **`WorkspaceStatus`**:
    *   `ONBOARDING`: Fluxo inicial de configuração.
    *   `ACTIVE`: Pronto para uso. Permite criar projetos.
    *   `READ_ONLY`: Apenas visualização (ex: trial expirado/inadimplência).
    *   `SUSPENDED`: Suspenso por irregularidades.
    *   `ARCHIVED`: Arquivado.
*   **`WorkspaceMemberRole`**:
    *   `OWNER`: Dono do escritório. Pode gerenciar assinaturas, alterar status e modificar o workspace.
    *   `ADMIN`: Administrador.
    *   `ARCHITECT` (ou `PROFESSIONAL` no banco de dados): Arquiteto/Profissional técnico membro da equipe.
*   **`ProjectStatus`**:
    *   `PROSPECTION`, `CONTRACT`, `SURVEY`, `PRELIMINARY`, `EXECUTIVE`, `APPROVAL`, `CONSTRUCTION`, `COMPLETED`
*   **`ProjectMemberRole`**:
    *   `CLIENT`: Cliente convidado com acesso limitado.
*   **`ProjectMemberStatus`**:
    *   `PENDING`: Aguardando aprovação do arquiteto.
    *   `APPROVED`: Acesso concedido.
*   **`DocumentUploadStatus`**:
    *   `PENDING`, `COMPLETED`, `FAILED`

---

## 4. Referência Completa do Barramento API

Todos os endpoints operam sob o prefixo `/api/v1`. Os dados são sempre respondidos no seguinte envelope padrão:

**Envelope JSON de Sucesso (HTTP 200/201):**
```json
{
  "success": true,
  "data": { ... }
}
```

**Envelope JSON de Erros (HTTP 4xx/5xx):**
```json
{
  "success": false,
  "message": "Mensagem detalhada legível por humanos.",
  "code": "CODIGO_DE_ERRO",
  "details": { ... }
}
```

### Cabecalho Comum de Requisição Autenticada
```http
Authorization: Bearer <seu-backend-jwt-token>
Content-Type: application/json
```

---

### 4.1 Módulo: Saúde (Health Check)
Public Endpoint. Não necessita de autenticação.

#### `GET /health`
*   **Retorno:** `200 OK`
*   **Response Body:**
    ```json
    {
      "success": true,
      "data": {
        "status": "ok",
        "database": "ok",
        "timestamp": "2026-07-19T20:00:00.000Z"
      }
    }
    ```
*   **Atenção:** Caso o banco falhe, retorna `503 Service Unavailable` com `"success": false`.

---

### 4.2 Módulo: Autenticação (`auth`)

#### `POST /auth/login`
Autenticação inicial no backend a partir do ID Token retornado pelo SDK Mobile do Firebase Auth.
*   **Request Body:**
    ```json
    {
      "provider": "firebase",
      "idToken": "String (Token JWT fornecido pelo Firebase Auth SDK)"
    }
    ```
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "accessToken": "ey...",
        "refreshToken": "ey...",
        "expiresIn": 3600,
        "user": {
          "id": "UUID-string",
          "email": "user@email.com",
          "name": "Nome Completo",
          "avatarUrl": "https://...",
          "status": "ACTIVE",
          "emailVerified": true
        }
      }
    }
    ```
*   **Erros Possíveis:** `VALIDATION_ERROR` (400), `TOKEN_INVALID` (401), `TOKEN_EXPIRED` (401), `RATE_LIMIT_EXCEEDED` (429 - limite de 10 logins/min por IP).

#### `POST /auth/refresh`
Renovação do token expirado com ciclo de rotação automática.
*   **Request Body:**
    ```json
    {
      "refreshToken": "String (Refresh token atual da memória segura)"
    }
    ```
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "accessToken": "ey...",
        "refreshToken": "ey... (Token rotacionado, salve este novo e descarte o anterior)",
        "expiresIn": 3600
      }
    }
    ```
*   **Erros Possíveis:** `TOKEN_INVALID` (401 - caso o Token já tenha sido expirado ou revogado/reutilizado).

#### `POST /auth/magic-link`
Autentica o usuário por código mágico obtido via e-mail.
*   **Request Body:**
    ```json
    {
      "token": "String (Token temporário enviado no e-mail)"
    }
    ```
*   **Response Body (200 OK):** Retorna o mesmo envelope do `/login` contendo `accessToken`, `refreshToken` e dados do `user`.

#### `POST /auth/magic-link/send`
Solicita o envio de link mágico para autenticação por e-mail para o usuário autenticado atual.
*   *Requer cabeçalho `Authorization: Bearer <accessToken>`*
*   **Request Body:**
    ```json
    {
      "redirect": "String (URL de redirecionamento opcional)"
    }
    ```
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "message": "Magic link sent successfully",
        "email": "email_do_usuario@email.com",
        "link": "https://..."
      }
    }
    ```

---

### 4.3 Módulo: Usuários (`users`)

#### `GET /users/me`
Retorna dados pessoais do usuário autenticado no momento.
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID",
        "email": "user@email.com",
        "name": "Nome Completo",
        "avatarUrl": "https://...",
        "status": "ACTIVE",
        "emailVerified": true,
        "lastLoginAt": "2026-07-19T00:00:00.000Z",
        "createdAt": "2026-07-19T00:00:00.000Z"
      }
    }
    ```

---

### 4.4 Módulo: Escritórios (`workspaces`)

#### `POST /workspaces`
Cria um workspace associado ao usuário.
*   **Request Body:**
    ```json
    {
      "name": "Nome do Escritório",
      "slug": "slug-url-amigavel",
      "phone": "(11) 99999-9999",
      "website": "https://...",
      "instagram": "@nome",
      "cau": "Registro Conselho",
      "cnpj": "12.345.678/0001-90"
    }
    ```
*   **Response Body (201 Created):**
    ```json
    {
      "success": true,
      "data": {
        "workspace": {
          "id": "UUID",
          "name": "Nome do Escritório",
          "slug": "slug-url-amigavel",
          "status": "ONBOARDING",
          "phone": "...",
          "website": "...",
          "instagram": "...",
          "cau": "...",
          "cnpj": "..."
        },
        "membership": {
          "id": "UUID",
          "role": "OWNER"
        }
      }
    }
    ```

#### `GET /workspaces`
Lista todos os escritórios nos quais o usuário autenticado é membro (`OWNER`, `ADMIN` ou `ARCHITECT`).
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": [
        {
          "id": "UUID-1",
          "name": "Escritório A",
          "slug": "escritorio-a",
          "status": "ACTIVE",
          "role": "OWNER"
        }
      ]
    }
    ```

#### `GET /workspaces/{id}`
Busca detalhes de um workspace específico. Requer ser membro do workspace.
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID",
        "name": "Escritório A",
        "slug": "escritorio-a",
        "logoUrl": "...",
        "phone": "...",
        "website": "...",
        "instagram": "...",
        "cau": "...",
        "cnpj": "...",
        "status": "ACTIVE",
        "role": "OWNER",
        "membersCount": 3
      }
    }
    ```

#### `PATCH /workspaces/{id}`
Atualiza dados do workspace. Requer papel de `OWNER` ou `ADMIN`. Apenas o `OWNER` do workspace pode modificar o campo `status` operacional.
*   **Request Body:**
    ```json
    {
      "name": "Nome Novo",
      "phone": "(11) 88888-8888"
    }
    ```
*   **Response Body (200 OK):** Retorna o objeto completo do `workspace` atualizado.

#### `POST /workspaces/{id}/complete-onboarding`
Conclui o fluxo inicial de onboarding, alterando o status do workspace de `ONBOARDING` para `ACTIVE`. Libera o início do Trial financeiro. Requer `OWNER`.
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID",
        "status": "ACTIVE"
      }
    }
    ```

#### `POST /workspaces/{id}/invites`
Gera código de convite para adicionar novos profissionais diretamente ao escritório. Requer `OWNER` ou `ADMIN`.
*   **Request Body:**
    ```json
    {
      "role": "ADMIN", // ou "ARCHITECT"
      "expiresAt": "2026-12-31T23:59:59.000Z" // Opcional
    }
    ```
*   **Response Body (201 Created):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID",
        "workspaceId": "UUID",
        "role": "ADMIN",
        "code": "X1Y2Z3W4",
        "active": true,
        "expiresAt": "2026-12-31T23:59:59.000Z",
        "createdBy": "UUID-Usuario-Criador",
        "createdAt": "..."
      }
    }
    ```

#### `POST /workspaces/join`
Insere diretamente o usuário atual logado no workspace correspondente ao código gerado.
*   **Request Body:**
    ```json
    {
      "code": "X1Y2Z3W4"
    }
    ```
*   **Response Body (201 Created):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID-Membership",
        "workspaceId": "UUID-Workspace",
        "userId": "UUID-User-Logado",
        "role": "ADMIN",
        "joinedAt": "2026-07-19T20:53:00.000Z"
      }
    }
    ```

---

### 4.5 Módulo: Contatos do Workspace (`persons`)

#### `POST /workspaces/{workspaceId}/persons`
Cria um cadastro de contato (`Person`) no escritório. Qualquer arquiteto/membro pode cadastrar.
*   **Request Body:**
    ```json
    {
      "name": "Nome do Cliente",
      "email": "cliente@email.com",
      "phone": "(11) 99999-8888",
      "notes": "Observações livres sobre contato"
    }
    ```
*   **Response Body (201 Created):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID",
        "workspaceId": "UUID",
        "userId": null, // Fica nulo até o cliente criar login com este mesmo e-mail
        "name": "Nome do Cliente",
        "email": "cliente@email.com",
        "phone": "...",
        "notes": "...",
        "createdAt": "...",
        "updatedAt": "..."
      }
    }
    ```
*   **Atenção:** Emite erro `CONFLICT` (409) caso o email já esteja cadastrado nesta mesma empresa.

#### `GET /workspaces/{workspaceId}/persons`
Lista as persons ativas no contexto da empresa.
*   **Response Body (200 OK):** Retorna `data: List<Person>`.

#### `PATCH /persons/{id}`
Atualiza dados cadastrais de uma person. Qualquer membro pode modificar.
*   **Request Body:**
    ```json
    {
      "name": "Nome Alterado",
      "phone": "(11) 98765-4321"
    }
    ```
*   **Response Body (200 OK):** Retorna o objeto `Person` modificado.

---

### 4.6 Módulo: Projetos (`projects`)

#### `POST /workspaces/{id}/projects`
Inicializa um novo projeto. O workspace deve ter status operacional `ACTIVE`.
*   **Request Body:**
    ```json
    {
      "name": "Residência de Praia",
      "description": "...",
      "address": "Av. Beira Mar, 100",
      "city": "Santos",
      "state": "SP",
      "status": "PROSPECTION", // Veja enums aceitos
      "startDate": "2026-08-01T00:00:00.000Z", // Opcional
      "expectedEndDate": "2027-08-01T00:00:00.000Z" // Opcional
    }
    ```
*   **Response Body (201 Created):** Retorna o objeto do `Project` recém-criado.

#### `GET /workspaces/{workspaceId}/projects`
Lista todos os projetos criados de forma geral dentro do escritório.
*   **Response Body (200 OK):** Retorna `data: List<Project>`.

#### `GET /projects/{id}`
Busca detalhes de um projeto específico. Requer ser membro de acesso devidamente ativo.
*   **Response Body (200 OK):** Retorna `Project` completo.

#### `PATCH /projects/{id}`
Atualiza parâmetros do projeto (pode ser usado para atualizar status de fase do projeto).
*   **Request Body:**
    ```json
    {
      "name": "Nome Interno Novo",
      "status": "EXECUTIVE"
    }
    ```
*   **Response Body (200 OK):** Retorna o objeto do projeto de forma atualizada.

#### `POST /projects/{id}/persons`
Vincula um cadastro de contato (`Person`) ao projeto para fins de controle de equipe (ProjectPerson). O ID de contato deve pertencer estritamente ao mesmo workspace do projeto.
*   **Request Body:**
    ```json
    {
      "personId": "UUID-da-Person"
    }
    ```
*   **Response Body (201 Created):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID-Vínculo",
        "projectId": "UUID-Projeto",
        "personId": "UUID-Person",
        "createdAt": "..."
      }
    }
    ```

#### `POST /projects/{id}/invites`
Gera código de vinculação para novos clientes finais acessarem o projeto via Mobile.
*   **Request Body:**
    ```json
    {
      "expiresAt": "2026-12-31T23:59:59.000Z" // Opcional
    }
    ```
*   **Response Body (201 Created):** Retorna o metadata do convite contendo o `"code": "A1B2C3D4"`.

#### `POST /projects/join`
Fluxo móvel de entrada. O cliente entra com o código de 8 dígitos para iniciar sua solicitação ao projeto.
*   **Request Body:**
    ```json
    {
      "code": "A1B2C3D4"
    }
    ```
*   **Response Body (201 Created):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID-ProjectMemberId",
        "projectId": "UUID",
        "userId": "UUID",
        "role": "CLIENT",
        "status": "PENDING", // Fica pendente até aprovação do profissional
        "approvedBy": null,
        "approvedAt": null,
        "joinedAt": "..."
      }
    }
    ```

#### `POST /projects/{id}/members/{memberId}/approve`
Aprova a solicitação de acesso pendente de um cliente (ProjectMember). Realizado pelo Arquiteto.
*   **Response Body (200):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID-ProjectMemberId",
        "status": "APPROVED",
        "approvedBy": "UUID-Arquiteto",
        "approvedAt": "2026-07-19T20:53:00.000Z"
      }
    }
    ```

---

### 4.7 Módulo: Documentos e Pastas (`documents`)

As pastas virtuais e os arquivos são listados juntos e hierarquicamente no projeto.

#### `GET /projects/{id}/documents`
Consolida todos os diretórios e arquivos ativos para aquele escopo de projeto.
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "folders": [
          {
            "id": "UUID-Pasta",
            "projectId": "UUID-Projeto",
            "parentFolderId": null, // Se nulo, raiz do projeto
            "name": "Imagens Finais",
            "createdAt": "..."
          }
        ],
        "documents": [
          {
            "id": "UUID-Doc",
            "projectId": "UUID-Projeto",
            "folderId": "UUID-Pasta",
            "uploadedBy": "UUID-User",
            "fileName": "planta_humanizada.png",
            "mimeType": "image/png",
            "size": "1048576", // tamanho em bytes em formato string
            "storageKey": "workspaces/{wsId}/projects/{projId}/uuid.png",
            "uploadStatus": "COMPLETED", // Apenas COMPLETED são retornados ao cliente
            "version": "1",
            "deletedAt": null,
            "createdAt": "..."
          }
        ]
      }
    }
    ```

#### `POST /projects/{id}/folders`
Cria uma nova pasta virtual dentro do projeto.
*   **Request Body:**
    ```json
    {
      "name": "Imagens Finais",
      "parentFolderId": "UUID-Opcional (Para estruturas de pastas aninhadas)"
    }
    ```
*   **Response Body (201 Created):** Retorna o objeto da `Folder` criada.

#### `POST /projects/{id}/documents`
**Fase 1 do Upload de arquivos:** Coleta o ticket do banco e solicita a URL segura HTTPS Presigned PUT do Cloudflare R2.
*   **Request Body:**
    ```json
    {
      "fileName": "fachada.jpg",
      "mimeType": "image/jpeg",
      "size": "504812", // em bytes como string
      "folderId": "UUID-Opcional (Pasta ID onde o arquivo será colocado)"
    }
    ```
*   **Response Body (201 Created):**
    ```json
    {
      "success": true,
      "data": {
        "document": {
          "id": "UUID-Gerado",
          "fileName": "fachada.jpg",
          "uploadStatus": "PENDING",
          "...": "..."
        },
        "storageKey": "workspaces/workspace-uuid/projects/project-uuid/uuid.jpg",
        "uploadUrl": "https://seu-bucket-r2-presigned-url..."
      }
    }
    ```

> [!IMPORTANT]
> **Ação no Aplicativo Android após o sucesso do POST:**
> 1. Faça uma nova requisição usando seu Client HTTP (ex: Ktor ou Retrofit/OkHttp) do tipo **`PUT`** direcionada à URL exata retornada em `uploadUrl`.
> 2. O body dessa requisição PUT deve consistir nos dados binários raw do arquivo.
> 3. Passe o header `Content-Type` idêntico ao `mimeType` cadastrado (ex: `image/jpeg`).
> 4. **Não envie o cabeçalho `Authorization` no envio direto ao R2 (isso anula a presigned URL).**

#### `PATCH /documents/{id}/status`
**Fase 2 do Upload de arquivos:** Avisa ao Backend de que a transferência do arquivo para o storage foi finalizada com sucesso (ou que falhou) para torná-lo ativo aos outros membros.
*   **Request Body:**
    ```json
    {
      "status": "COMPLETED" // ou "FAILED"
    }
    ```
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID-Doc",
        "uploadStatus": "COMPLETED"
      }
    }
    ```

#### `GET /documents/{id}/download`
Obtém uma URL temporária presign-tempo do Cloudflare R2 para visualização do arquivo com cabeçalho de no-store.
*   **Response Body (200 OK):**
    ```json
    {
      "success": true,
      "data": {
        "downloadUrl": "https://link-temporario-r2..."
      }
    }
    ```

#### `DELETE /documents/{id}`
Realiza a remoção do documento utilizando exclusão lógica (**Soft Delete**).
*   **Response Body (200 OK):** Returns confirmation.
    ```json
    {
      "success": true,
      "data": {
        "id": "UUID-Doc",
        "deletedAt": "2026-07-19T20:53:00.000Z"
      }
    }
    ```

---

## 5. Tratamento de Erros e Pipelining (Estratégia Android)

### Otimizações e Boas Práticas recomendadas para o Kotlin Ktor / Retrofit Client:

1.  **Manipulação de HTTP 401 (Auto-Refresh Interceptor):**
    *   Implemente um `Authenticator` ou interceptor no cliente de rede do Android.
    *   Se qualquer chamada de rede responder com HTTP `401 Unauthorized` com o código de erro `TOKEN_EXPIRED`, bloqueie temporariamente a fila de chamadas pendentes.
    *   Dispare uma chamada paralela assíncrona síncrona `POST /auth/refresh` enviando o `refreshToken`.
    *   Ao obter sucesso, atualize o `accessToken` e o `refreshToken` locados no armazenamento local seguro, recomponha o Header de autorização da requisição original e refaça a chamada original falhada.
    *   Se o refresh responder outro HTTP `401`, force o deslogamento imediato do usuário para que ele re-valide a identidade no Firebase.
2.  **Validação de Negócio x Interface:**
    *   Certifique-se de validar se o workspace está em `ACTIVE` antes de possibilitar o usuário a preencher e submeter o formulário de cadastro de novos projetos na interface móvel, diminuindo o número de requisições que iriam falhar de antemão nas regras de validação do Zod (RN004/RN008).
3.  **Tratamento de Payload Customizado de Erro:**
    *   Intercepte a resposta do corpo do payload com `success = false` para ler o campo `code` retornado. Em vez de simplesmente exibir o status code bruto ao usuário final, mapeie o `code` para recursos de String localizados no Android.
