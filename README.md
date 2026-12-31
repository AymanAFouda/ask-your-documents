# Ask Your Documents

**Ask Your Documents** is a full-stack document question-answering application built with Spring Boot, Spring AI, Docling, PostgreSQL with PGVector, Ollama, and React. Users can upload documents, ask questions about their contents, and receive AI-generated answers grounded in retrieved document passages.

The application uses **Retrieval-Augmented Generation (RAG)** and supports multi-turn conversations. Follow-up questions are contextualized using conversation history, while retrieved document passages provide the factual context for answer generation.

## Features

### Document management

- Upload documents through the web interface, with a 100 MB limit per file.
- Validate uploaded filename extensions against the supported-format allowlist.
- View document processing states: `PROCESSING`, `READY`, and `FAILED`.
- Display documents in upload order, from oldest to newest, using the document ID as a secondary ordering criterion.
- Delete a document's uploaded file, database record, and associated vector records.
- Reject deletion while a document is being processed, returning HTTP `409 Conflict`.

### Document processing

- Extract document content and structure with **Docling** through Docling Serve.
- Process document ingestion asynchronously after accepting an upload.
- Use Docling's **Hybrid Chunker**, configured with a maximum of 512 tokens per chunk.
- Serialize tables as Markdown tables.
- Preserve chunk metadata, including document ID, filename, chunk index, headings, and page numbers when available.
- Retain both contextualized chunk text and raw chunk text. The custom `RawTextDoclingDocumentParser` adds raw text to Spring AI document metadata under `raw_text`.
- Generate embeddings with Qwen3 Embedding and store chunks, embeddings, and metadata in PGVector.

**OCR:** OCR is disabled in the current document conversion configuration. PDFs with extractable text are suitable for this configuration. Scanned PDFs and image-only content may not be extracted correctly. Text embedded in images may also require OCR.

### Retrieval-Augmented Generation

- Retrieve relevant chunks through semantic similarity search in PGVector.
- Use a retrieval configuration of `topK = 8` and a similarity threshold of `0.4`.
- Add a Qwen3 retrieval instruction to the standalone search query before embedding it.
- Apply the retrieval instruction to search queries, not to document chunks during ingestion.
- Use retrieved document passages as factual context for answer generation.
- Generate inline source citations, validate citation references against the retrieved chunks, and renumber valid references according to their first appearance in the answer.

### Conversational chat

- Maintain conversation history using the Spring AI Session API with PostgreSQL persistence.
- Support follow-up questions using previous conversation context.
- Convert follow-up questions into standalone retrieval queries with `CompressionQueryTransformer`.
- Include the active conversation history in the answer-generation prompt.
- Compact conversation history using `TokenCountTrigger` and `WindowCompactionStrategy`. The compaction threshold and token budget are configurable.
- Use conversation history to understand context; retrieved document passages remain the factual evidence for answers.

### Source references

- Return source metadata, including citation number, document ID, filename, chunk index, and page numbers when available.
- Return the raw chunk content with each cited source so the frontend can display the extracted passage in a source accordion.
- Render AI answers and source content with Markdown support.

### Document status updates

- Use **Server-Sent Events (SSE)** to notify connected frontend clients when document processing finishes with status `READY` or `FAILED`.
- Refresh the document list when an SSE connection opens or reconnects so the frontend can reconcile its state with the backend.
- Send periodic heartbeat comments to keep idle SSE connections active.
- Treat PostgreSQL as the source of truth; SSE notifications are transient and are not stored for later delivery.

### User interface

- React-based conversational interface.
- Document management panel with upload and deletion controls.
- Responsive layout with a slide-in document panel on smaller screens.
- Document processing indicators and status notifications.
- Loading and error states for document operations and chat requests.

## Supported document formats

The application currently accepts the following filename extensions:

| Category | Formats |
|---|---|
| Documents | PDF, DOCX |
| Plain text | TXT, MD |
| Web documents | HTML, HTM |
| Presentations | PPTX |
| OpenDocument | ODT |
| Rich text | RTF |
| E-books | EPUB |

The frontend file picker advertises these formats. The backend validates the filename extension against an allowlist; it does not verify that the file's actual contents match the extension or guarantee that every accepted file can be parsed successfully.

## Technology stack

### Backend

| Technology | Version / details | Purpose |
|---|---|---|
| Java | 25 | Programming language |
| Spring Boot | 4.2.0 | Application framework |
| Spring AI | 2.1.0 | Chat, embeddings, RAG, and session integration |
| Spring Data JPA | — | Relational database access |
| PostgreSQL | — | Relational database and conversation storage |
| PGVector | — | Vector storage and similarity search |
| Docling | — | Document parsing, extraction, and chunking |
| Docling Serve | — | Document processing service |
| Arconia | 0.34.0 | Spring Boot integration and Docling reader / Dev Services support |
| Ollama | — | Local language model and embedding model execution |
| Maven | — | Dependency and build management |

### Frontend

| Technology | Purpose |
|---|---|
| TypeScript | Programming language |
| React | User interface |
| Vite | Development server and build tool |
| Tailwind CSS v4 | Styling |
| React Router | Client-side routing |
| React Markdown | Markdown rendering |
| React Icons | Icon components |
| EventSource API | Receiving document status updates through SSE |

## AI models

The application currently runs the following models locally through Ollama:

| Model | Purpose |
|---|---|
| `qwen3.5:4b` | Query contextualization and answer generation |
| `qwen3-embedding:0.6b` | Embeddings for document chunks and retrieval queries |

Both models are configured with a 15-minute keep-alive period and are warmed up when the backend starts.

Before a retrieval query is embedded, the application prepends this task-specific instruction:

```text
Instruct: Given a user question, retrieve relevant passages from the provided documents that directly answer the question.
Query: [standalone retrieval query]
```

The instruction is applied to retrieval queries only. Document chunks are embedded without this query instruction.

## How it works

### 1. Document ingestion

1. **Upload validation:** The backend checks that the file is not empty and that its filename has a supported extension. The individual file size limit is 100 MB.
2. **Document registration:** The original file is saved to local storage, and its metadata is stored in PostgreSQL with status `PROCESSING`.
3. **Upload response:** The backend returns HTTP `202 Accepted` without waiting for document conversion and embedding generation to finish.
4. **Background ingestion:** A background task processes the uploaded document.
5. **Content extraction:** Docling Serve extracts the document's content and structure. OCR is disabled in the current conversion configuration.
6. **Chunking:** Docling's Hybrid Chunker creates chunks with a configured maximum of 512 tokens. Markdown table serialization is enabled, and the chunking request includes raw text.
7. **Metadata mapping:** `RawTextDoclingDocumentParser` delegates standard metadata mapping to Arconia's default parser and adds each chunk's raw text to Spring AI document metadata as `raw_text`.
8. **Embedding and storage:** The Qwen3 embedding model generates a vector for each chunk. The chunk text, embedding, and metadata are stored in PGVector.
9. **Status update:** The document status changes to `READY` when ingestion succeeds or `FAILED` when processing fails. The backend publishes an SSE status event after the status update.

The contextualized chunk text is used for vector storage and retrieval. The separately retained `raw_text` is returned with cited sources for display in the frontend. Raw text is extracted text, not a reproduction of the original document's exact visual layout.

### 2. Conversational question answering

1. **Conversation identification:** The request includes a conversation ID. A new session is created when the request starts a new conversation.
2. **History compaction:** The backend applies the configured token-count trigger and window-compaction strategy before loading the active conversation history.
3. **History retrieval:** The active messages are loaded from the Spring AI Session API.
4. **Query contextualization:** When history is available, `CompressionQueryTransformer` combines the current question with conversation context to produce a standalone retrieval query.
5. **Retrieval instruction:** The application prepends the Qwen3 retrieval instruction to the standalone query.
6. **Semantic search:** The formatted query is used to search PGVector for up to 8 relevant chunks, subject to a similarity threshold of `0.4`.
7. **Prompt construction:** The retrieved passages and active conversation history are added to the prompt. Retrieved passages provide factual evidence; conversation history helps interpret follow-up questions.
8. **Answer generation:** The chat model generates an answer using the retrieved context.
9. **Citation processing:** Citations are checked against the retrieved chunks. Invalid references are removed, and valid references are renumbered in order of first appearance.
10. **Persistence and response:** The user message, final assistant answer, and source metadata are saved to conversation history. The API response includes the answer, conversation ID, and cited sources with their raw content.

If no chunks meet the retrieval criteria, the backend returns a fallback response instead of generating an answer from document context that was not retrieved.

## Environment configuration

The backend and frontend use environment variables for local service addresses and database credentials. Do not commit local environment files or secrets.

### Backend

The backend's `application-dev.properties` uses the following variables:

| Variable | Purpose | Local example / default |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/your_database` |
| `DB_USERNAME` | PostgreSQL username | Your local database username |
| `DB_PASSWORD` | PostgreSQL password | Your local database password |
| `OLLAMA_BASE_URL` | Ollama server URL | `http://localhost:11434` |
| `DOCLING_BASE_URL` | Docling Serve URL | `http://localhost:5001` |
| `FRONTEND_URL` | Allowed frontend origin for CORS | `http://localhost:5173` |

Create `backend/.env` for local development. For example:

```properties
DB_URL=jdbc:postgresql://localhost:5432/your_database
DB_USERNAME=your_username
DB_PASSWORD=your_password
OLLAMA_BASE_URL=http://localhost:11434
DOCLING_BASE_URL=http://localhost:5001
FRONTEND_URL=http://localhost:5173
```

The repository's `.vscode/launch.json` can load this file when the repository root is open in Visual Studio Code. The Java launch configuration should include:

```json
"envFile": "${workspaceFolder}/backend/.env"
```

Select `AskYourDocumentsApplication` in the **Run and Debug** panel and press `F5`. This `envFile` setting applies to that VS Code launch configuration. Running Maven from a terminal does not automatically load `backend/.env`; provide the variables through the terminal environment or another environment-loading mechanism.

The conversation history compaction settings are configured in the backend properties:

| Property | Purpose |
|---|---|
| `rag.history.compaction-threshold` | Token threshold that triggers history compaction |
| `rag.history.token-budget` | Token budget used by the window compaction strategy |

### Frontend

Vite exposes frontend environment variables prefixed with `VITE_` to client-side code. The application uses:

| Variable | Purpose | Local example |
|---|---|---|
| `VITE_API_BASE_URL` | Backend base URL for API requests, including the SSE endpoint | `http://localhost:8080` |

Create `frontend/.env.local`:

```properties
VITE_API_BASE_URL=http://localhost:8080
```

Access it in TypeScript with:

```typescript
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;
```

Never put passwords, API keys, or other secrets in `VITE_` variables because they are included in the client-side bundle.

The root `.gitignore` should exclude local environment files. For example:

```gitignore
.env
.env.local
.env.*.local
```

You can commit `.env.example` files containing placeholder values, but do not commit real credentials or local environment files.

## Docling Serve

Docling Serve can be provided by Arconia Dev Services or run as a separately managed service.

### Arconia Dev Services

Use the Arconia Docling Dev Service for local development when Docker is available and the relevant development dependency is enabled. The default Docling Dev Service image is CPU-based.

### External Docling Serve

An external Docling Serve instance can be configured independently. The following example runs the CUDA 12.8 image with NVIDIA GPU access:

```bash
docker run -d --name docling-gpu --gpus all -p 5001:5001 \
  -e DOCLING_DEVICE=cuda \
  -e DOCLING_SERVE_ENG_LOC_NUM_WORKERS=1 \
  ghcr.io/docling-project/docling-serve-cu128:v1.38.2
```

This setup requires Docker GPU passthrough and the NVIDIA Container Toolkit on the host. When using the external container instead of Arconia Dev Services, disable the Docling Dev Service and configure the external service URL. For example:

```properties
arconia.dev.services.docling.enabled=false
arconia.docling.base-url=${DOCLING_BASE_URL:http://localhost:5001}
arconia.docling.async-poll-interval=2s
arconia.docling.async-timeout=15m
```

The polling interval controls how often the application checks the Docling task status. The asynchronous timeout controls how long the application waits for the task to finish; it does not make document conversion faster. The CUDA image accelerates supported pipeline stages, but not every component necessarily uses CUDA. Check the Docling Serve logs to verify which accelerator is used by each stage.

## Getting started

### Prerequisites

- Java 25
- Maven
- Node.js and npm
- PostgreSQL with the PGVector extension
- Ollama
- Docker, when using Arconia Dev Services or a separately managed Docling Serve container
- NVIDIA GPU support in Docker, when using the GPU-enabled Docling Serve image
- Visual Studio Code with the Extension Pack for Java, if using the documented VS Code launch configuration

### 1. Set up PostgreSQL

Create a PostgreSQL database for the application and enable the PGVector extension:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in `backend/.env`. Spring AI Session JDBC also uses PostgreSQL to persist conversation sessions and messages. Session schema initialization is handled by the application's configuration.

### 2. Set up Ollama

Install Ollama and download the models used by the application:

```bash
ollama pull qwen3.5:4b
ollama pull qwen3-embedding:0.6b
```

Make sure Ollama is running and that `OLLAMA_BASE_URL` points to the Ollama server.

### 3. Set up Docling Serve

Choose one of the following options:

- **Arconia Dev Services:** Enable the Docling Dev Service and use Docker for local development. Its default image is CPU-based.
- **External Docling Serve:** Run Docling Serve separately and set `DOCLING_BASE_URL` to its API URL. For the GPU-enabled setup, use the CUDA container command and external-service properties shown above.

The external-service example uses an asynchronous polling interval of `2s` and a task timeout of `15m`.

### 4. Configure environment variables

1. Create `backend/.env` using the example above and set your local database credentials and service URLs.
2. Create `frontend/.env.local` and set `VITE_API_BASE_URL` to the backend address.
3. Confirm that local environment files are excluded by `.gitignore`.
4. If using VS Code, open the repository root and confirm that `.vscode/launch.json` points to `${workspaceFolder}/backend/.env`.

Do not commit real credentials or local environment files.

### 5. Run the backend

With the repository root open in VS Code, select `AskYourDocumentsApplication` in the **Run and Debug** panel and press `F5`. The Java launch configuration loads `backend/.env` through its `envFile` setting.

To run the backend from a terminal with Maven, make sure the required variables are already available in that terminal. Maven does not automatically load the `.env` file described above.

### 6. Run the frontend

Navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the Vite development server:

```bash
npm run dev
```

Vite displays the local development URL when the server starts. Make sure `VITE_API_BASE_URL` points to the running backend.

## Known limitations

- Retrieval currently uses semantic vector similarity. The application does not provide exact lookup or calculation workflows for structured spreadsheet data; spreadsheet formats such as XLSX, XLS, ODS, and CSV are not in the supported upload list.
- OCR is disabled in the current conversion configuration. Scanned PDFs and image-only content may not be extracted correctly.
- File validation is based on the uploaded filename extension. It does not verify the actual file contents or guarantee successful parsing.
- Documents cannot be deleted while their status is `PROCESSING`. The application's deletion flow does not cancel an active Docling Serve task.
- SSE notifications are transient and are not persisted for disconnected clients. The frontend refreshes the document list after connecting or reconnecting to reconcile its state.
- SSE status events are currently broadcast to all connected clients rather than scoped to individual authenticated users.

## Project structure

```text
ask-your-documents/
├── .vscode/
│   └── launch.json
├── backend/
│   ├── .env                         # Local only; do not commit
│   ├── .env.example                 # Optional template
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           └── prompts/
│   └── pom.xml
├── frontend/
│   ├── .env.local                   # Local only; do not commit
│   ├── .env.example                 # Optional template
│   ├── src/
│   │   ├── components/
│   │   │   ├── chat/
│   │   │   ├── documents/
│   │   │   └── layout/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── types/
│   │   ├── styles/
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── package.json
│   └── vite.config.ts
├── .gitignore
└── README.md
```

## Project Goals

The primary goal of this project is to develop a practical document question-answering application while exploring and applying concepts related to:

- Large Language Models (LLMs)
- Retrieval-Augmented Generation (RAG)
- Conversational RAG and session management
- Query contextualization and query instruction design
- Vector embeddings and semantic search
- Document parsing and structural chunking
- Vector databases and similarity retrieval
- Prompt engineering and grounded answer generation
- Local AI inference
- Backend API development
- Frontend development with React and TypeScript
- Full-stack application development

---

**Status:** Under active development.
