# Ask Your Documents

**Ask Your Documents** is a full-stack, AI-powered document question-answering application. Users can upload documents, ask questions about their contents, and receive AI-generated answers grounded in retrieved document passages.

The application uses **Retrieval-Augmented Generation (RAG)** and supports conversational interactions, including follow-up questions that use previous conversation context. It combines Spring Boot, Spring AI, PostgreSQL with PGVector, Docling, Ollama, and a React frontend.

The project is being developed as a practical exploration of document processing, semantic retrieval, conversational RAG, and local LLM integration.

## Features

### Document Management

- Upload and manage documents through the web interface.
- Validate supported document extensions in the backend before saving uploaded files.
- Limit individual uploads to 100 MB.
- View uploaded documents and their processing status: `PROCESSING`, `READY`, or `FAILED`.
- Display documents in upload order, from oldest to newest, with document ID as a secondary ordering criterion.
- Delete documents, including their original uploaded files, database records, and associated vector embeddings.
- Reject deletion requests while a document is being processed, returning HTTP `409 Conflict`.

### Supported Document Formats

The application currently accepts the following file extensions:

| Category | Formats |
|---|---|
| Documents | PDF, DOCX |
| Plain text | TXT, MD |
| Web documents | HTML, HTM |
| Presentations | PPTX |
| OpenDocument | ODT |
| Rich text | RTF |
| E-books | EPUB |

The frontend file picker advertises these formats, and the backend checks the uploaded filename extension against its supported-format allowlist. The extension check does not verify that the file's actual contents match the extension.

### Document Processing and Ingestion

- Extract document content and structure using **Docling** through Docling Serve.
- Use asynchronous Docling processing and polling for long-running document conversions.
- Perform document ingestion asynchronously in the background so upload requests do not wait for conversion and embedding generation to finish.
- Use Docling's **Hybrid Chunker** to divide extracted content into meaningful, structurally aware chunks, with a configured maximum of 512 tokens.
- Disable OCR in the current PDF conversion configuration to reduce processing time for PDFs that already contain selectable text.
- Preserve relevant metadata, including document identifiers, filenames, chunk indices, and page numbers when available.
- Generate vector embeddings for document chunks using Qwen3 Embedding.
- Store document chunks and embeddings in PGVector.

> **OCR note:** OCR is currently disabled in the PDF conversion configuration. Digitally generated PDFs with an extractable text layer are suitable for this configuration. Scanned PDFs and image-only pages may not be extracted correctly unless OCR is enabled. Text embedded in presentation images or other images may also require OCR; ordinary selectable text in PPTX slides does not inherently require it.

### Retrieval-Augmented Generation

- Store document chunks and embeddings in PostgreSQL using **PGVector**.
- Perform semantic similarity searches to retrieve relevant document content.
- Use a top-K value of `8` and a similarity threshold of `0.4` in the current retrieval configuration.
- Add a Qwen3 retrieval-specific instruction to the standalone query before embedding it for similarity search.
- Apply the retrieval instruction to query embeddings only; document chunks are embedded without that query instruction.
- Use retrieved document excerpts as context for answer generation.
- Generate responses grounded in uploaded documents.
- Include inline source citations and associated source references, with page information when available.
- Validate generated citation references against retrieved sources and renumber valid references based on their first appearance in the answer.

### Conversational RAG

- Maintain persistent conversation history using the Spring AI Session API and PostgreSQL.
- Support follow-up questions using previous conversation context.
- Contextualize follow-up questions into standalone retrieval queries using `CompressionQueryTransformer`.
- Apply the Qwen3 retrieval instruction after query contextualization and before vector search.
- Include conversation history when generating responses.
- Use retrieved document excerpts as factual evidence; conversation history provides context rather than authoritative document evidence.
- Associate source metadata with AI responses for displaying citations.

### AI-Powered Chat

- Ask natural-language questions about uploaded documents.
- Display AI-generated answers with Markdown formatting.
- View the sources used to generate each response.
- Run language models locally through Ollama.
- Warm up the chat and embedding models when the backend starts to reduce delays on initial model requests.

### Real-Time Document Status Updates

- Use **Server-Sent Events (SSE)** to notify connected frontend clients when document processing changes to `READY` or `FAILED`.
- Refresh the document list when an SSE connection is established or re-established, so the frontend can reconcile its state with the backend.
- Send periodic heartbeat comments to keep idle SSE connections active.
- Treat the database as the source of truth; SSE notifications are not a persistent event queue.

### User Interface

- React-based conversational interface.
- Document management panel with upload and deletion controls.
- Responsive layout with a slide-in document panel on smaller screens.
- Document processing status indicators and real-time status notifications.
- Loading and error states for document operations and chat requests.
- Information popover describing RAG, supported formats, file size limits, capabilities, and limitations.

## Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Spring Boot 4.2.0 | Backend application framework |
| Spring AI 2.1.0 | LLM, RAG, embedding, and session integration |
| Spring AI RAG | Query contextualization and retrieval components |
| Spring AI Session API | Conversation history and session management |
| Spring Data JPA | Relational database access |
| PostgreSQL | Relational database and session storage |
| PGVector | Vector storage and similarity search |
| Docling | Document parsing, content extraction, and chunking |
| Docling Serve | Document processing service |
| Arconia 0.34.0 | Spring Boot integration and Docling Dev Services support |
| Ollama | Local LLM and embedding model execution |
| Maven | Dependency and build management |

### Frontend

| Technology | Purpose |
|---|---|
| TypeScript | Programming language |
| React | User interface |
| Vite | Development server, environment variables, and build tool |
| Tailwind CSS v4 | Styling |
| React Router | Client-side routing |
| React Markdown | Markdown rendering |
| React Icons | Icon components |
| EventSource API | Receiving document status updates through SSE |

## AI Models

The application currently uses locally hosted models through Ollama:

| Model | Purpose |
|---|---|
| `qwen3.5:4b` | Language model for query contextualization and answer generation |
| `qwen3-embedding:0.6b` | Embedding generation for document chunks and retrieval queries |

The chat and embedding models are configured with a 15-minute keep-alive period. The backend also warms up both models during application startup.

The retrieval query is formatted with a task-specific instruction before it is embedded:

```text
Instruct: Given a user question, retrieve relevant passages from the provided documents that directly answer the question.
Query: [standalone retrieval query]
```

The instruction guides the embedding model toward the document-retrieval task. It is added to search queries, not to document chunks during ingestion. Running the models locally allows the application to perform inference without relying on an externally hosted LLM API.

## How It Works

The application follows a RAG workflow consisting of two main processes: document ingestion and conversational question answering.

### 1. Document Ingestion

1. **Upload validation:** The backend checks that the file is not empty and that its filename has a supported extension.
2. **Document registration:** The original file is saved to local storage and its metadata is stored in PostgreSQL with status `PROCESSING`.
3. **Immediate response:** The backend returns HTTP `202 Accepted` after accepting the upload, without waiting for ingestion to finish.
4. **Background processing:** A background task performs document ingestion independently of the upload request.
5. **Content extraction:** Docling Serve extracts document content and structural information. OCR is disabled in the current PDF conversion configuration.
6. **Document chunking:** Docling's Hybrid Chunker divides the extracted content into meaningful chunks, with a configured maximum of 512 tokens.
7. **Metadata association:** Each chunk is associated with its document identifier and relevant metadata, including page information when available.
8. **Embedding generation:** The Qwen3 embedding model converts each chunk into a vector representation.
9. **Vector storage:** The chunks, embeddings, and associated metadata are stored in PGVector.
10. **Status update:** The document status is updated to `READY` when ingestion succeeds or `FAILED` when processing encounters an error. The backend publishes an SSE status event after the status update.

### 2. Conversational Question Answering

1. **Conversation identification:** The request includes a conversation identifier. A new conversation session is created when the user starts a new conversation.
2. **Conversation history retrieval:** Previous messages are retrieved from persistent conversation history.
3. **Query contextualization:** When conversation history is available, the current question and previous messages are passed to `CompressionQueryTransformer` to produce a standalone retrieval query.
4. **Query instruction:** A task-specific Qwen3 retrieval instruction is prepended to the standalone query before it is embedded.
5. **Semantic retrieval:** The formatted query searches PGVector for relevant document chunks. The current configuration retrieves up to 8 chunks with a similarity threshold of `0.4`.
6. **Context preparation:** Retrieved document excerpts and conversation history are assembled into a prompt for the language model.
7. **Response generation:** Ollama generates an answer using retrieved document excerpts as factual evidence. Conversation history provides context for understanding follow-up questions.
8. **Citation processing:** Generated citations are checked against retrieved sources, invalid references are removed, and valid source numbers are renumbered.
9. **Conversation persistence:** The original user message, final AI response, and associated source metadata are saved to conversation history.
10. **Response delivery:** The answer, conversation identifier, and source references are returned to the frontend.

The application uses conversation history to understand questions, but previous AI responses are not treated as authoritative evidence. Factual answers should remain grounded in document excerpts retrieved for the current question.

## Document Ordering and Deletion

### Ordering

Documents are returned from the backend ordered by `uploadedAt` from oldest to newest. Document ID is used as a secondary ordering criterion so that documents with identical upload timestamps have a deterministic order. The frontend preserves the ordering returned by the backend.

### Deletion

When a user deletes a document, the application removes its associated data:

1. Check whether the document exists and whether its status allows deletion.
2. Reject the request with HTTP `409 Conflict` if the document is currently `PROCESSING`.
3. Delete vector records associated with the document identifier from PGVector.
4. Delete the original uploaded file from local storage.
5. Delete the document metadata record from PostgreSQL.

Using the document identifier as vector metadata allows the application to remove all chunks belonging to a document without retrieving them individually.

Documents cannot currently be deleted while they are being processed. Interrupting the Spring Boot ingestion task would not necessarily stop the separate Docling Serve process, so deletion is rejected rather than risking ingestion and deletion operations interfering with each other.

## Upload Limits and Validation

The application accepts individual files up to 100 MB. The multipart request limit is set slightly higher to allow for multipart overhead:

```properties
spring.servlet.multipart.max-file-size=100MB
spring.servlet.multipart.max-request-size=105MB
```

The backend validates the filename extension against its supported-format allowlist and rejects unsupported extensions with HTTP `415 Unsupported Media Type`. This is extension-based validation; it does not independently verify the uploaded file's actual content or guarantee that every accepted file can be parsed successfully.

## SSE Document Status Notifications

The backend exposes an SSE endpoint for document status notifications. Connected clients receive named `document-status` events containing the document ID and its new status.

- A status event is published after a document becomes `READY` or `FAILED`.
- The frontend updates the corresponding document in its list and displays a notification.
- The frontend refreshes the document list when the SSE connection opens or reconnects, because events are not persisted for disconnected clients.
- Periodic heartbeat comments help keep idle connections active. They do not make SSE an event queue or guarantee delivery while a client is disconnected.

The current implementation broadcasts status events to all connected clients. This is suitable for the application's current single-user/local setup; a multi-user deployment should scope events to the authenticated user or another authorization boundary.

## Environment Configuration

The application uses environment variables for settings that differ between environments or contain credentials. Local environment files should not be committed to Git.

### Backend

The backend's `application-dev.properties` references environment variables for the database and local services. The current configuration uses:

| Variable | Purpose | Example / default |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/your_database` |
| `DB_USERNAME` | PostgreSQL username | Set your local database username |
| `DB_PASSWORD` | PostgreSQL password | Set your local database password |
| `OLLAMA_BASE_URL` | Ollama server URL | Defaults to `http://localhost:11434` |
| `DOCLING_BASE_URL` | Docling Serve URL | Defaults to `http://localhost:5001` |
| `FRONTEND_URL` | Allowed frontend origin for CORS | Defaults to `http://localhost:5173` |

Example backend `.env` file:

```properties
DB_URL=jdbc:postgresql://localhost:5432/your_database
DB_USERNAME=your_username
DB_PASSWORD=your_password
OLLAMA_BASE_URL=http://localhost:11434
DOCLING_BASE_URL=http://localhost:5001
FRONTEND_URL=http://localhost:5173
```

Create `backend/.env` for local use. Do not commit it. You can keep a `backend/.env.example` with placeholder values in the repository to document the required variables.

The repository's `.vscode/launch.json` can load the backend environment file when the project is opened at the repository root. The Java launch configuration should include:

```json
"envFile": "${workspaceFolder}/backend/.env"
```

Select the `AskYourDocumentsApplication` launch configuration in VS Code's **Run and Debug** panel and start it with `F5`. The `envFile` setting applies to that VS Code launch configuration; running Maven directly from a terminal does not automatically load `backend/.env`. In that case, provide the variables through the terminal environment or another environment-loading mechanism.

### Frontend

Vite reads frontend environment files and exposes variables prefixed with `VITE_` to client-side code. The frontend uses:

| Variable | Purpose | Local example |
|---|---|---|
| `VITE_API_BASE_URL` | Base URL for backend API requests, including the SSE endpoint | `http://localhost:8080` |

Create `frontend/.env.local`:

```properties
VITE_API_BASE_URL=http://localhost:8080
```

Access it in TypeScript using:

```typescript
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;
```

You can keep a `frontend/.env.example` with the example value in Git. Never put passwords, API keys, or other secrets in `VITE_` variables because Vite includes these values in the client-side bundle.

The root `.gitignore` should ignore local environment files, for example:

```gitignore
# Environment Variables
.env
.env.local
.env.*.local
```

## Docling Serve Configuration

Docling Serve can be run through Arconia Dev Services or as a separately managed service.

- **Arconia Dev Services:** Convenient for local development when Docker is available. The default Docling Dev Service image is CPU-based.
- **External Docling Serve:** Useful when configuring Docling Serve independently, including when testing GPU acceleration.

For the current GPU-based local setup, Docling Serve can be run as a separate Docker container. Docker must support NVIDIA GPU passthrough, and the NVIDIA Container Toolkit must be configured on the host.

Example command using the pinned CUDA 12.8 image:

```bash
docker run -d --name docling-gpu --gpus all -p 5001:5001 \
  -e DOCLING_DEVICE=cuda \
  -e DOCLING_SERVE_ENG_LOC_NUM_WORKERS=1 \
  ghcr.io/docling-project/docling-serve-cu128:v1.38.2
```

When using this external container instead of the Arconia-managed service, disable the Docling Dev Service and point the application to the external server. For example:

```properties
arconia.dev.services.docling.enabled=false
arconia.docling.base-url=${DOCLING_BASE_URL:http://localhost:5001}
arconia.docling.async-poll-interval=2s
arconia.docling.async-timeout=15m
```

The asynchronous polling interval controls how often the application checks the Docling task status. The asynchronous timeout controls how long it waits for the task to finish; it does not make document conversion itself faster.

The CUDA image accelerates supported Docling pipeline stages. Not every component necessarily uses CUDA; OCR has its own runtime and provider requirements. Check the Docling Serve logs to verify which accelerator each stage actually uses.

## Local Ingestion Performance

In a local test using the same PDF and GPU-enabled Docling Serve setup, disabling OCR reduced the measured Docling processing time from approximately 415 seconds to 23 seconds. Embedding generation and vector storage took approximately 8 seconds in both runs.

These timings are specific to the tested document and hardware. OCR should be enabled for scanned PDFs or image-only pages when text extraction requires it.

## Project Structure

```text
ask-your-documents/
├── .vscode/
│   └── launch.json
├── backend/
│   ├── .env                         # Local only; do not commit
│   ├── .env.example                 # Optional template; commit
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           └── prompts/
│   └── pom.xml
├── frontend/
│   ├── .env.local                   # Local only; do not commit
│   ├── .env.example                 # Optional template; commit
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

## Getting Started

### Prerequisites

Make sure the following software and services are available:

- Java 25
- Maven
- Node.js and npm
- PostgreSQL with the PGVector extension
- Ollama
- Docker, when using Arconia Dev Services or a separately managed Docling Serve container
- NVIDIA GPU support in Docker, when using the GPU-enabled Docling Serve image
- Visual Studio Code with the Extension Pack for Java, if using the documented VS Code launch configuration

### 1. Set Up PostgreSQL

Create a PostgreSQL database for the application and enable the PGVector extension:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in `backend/.env`. Spring AI Session JDBC also uses PostgreSQL to persist conversation sessions and their associated messages. Session schema initialization is handled through the application's configuration.

### 2. Set Up Ollama

Install Ollama and download the models used by the application:

```bash
ollama pull qwen3.5:4b
ollama pull qwen3-embedding:0.6b
```

Make sure Ollama is running and that `OLLAMA_BASE_URL` points to the Ollama server.

### 3. Set Up Docling Serve

Choose one of the following approaches:

**Option A: Arconia Dev Services**

Use the Arconia Docling Dev Service for local development when Docker is available and the relevant development dependency is enabled. Its default image is CPU-based.

**Option B: External Docling Serve**

Run Docling Serve separately and set `DOCLING_BASE_URL` to its API URL. For the GPU-enabled setup described above, start the CUDA container with Docker's `--gpus all` option, disable Arconia's Docling Dev Service, and configure the external base URL.

The backend uses asynchronous Docling task processing with a polling interval of `2s` and a task timeout of `15m` in the documented external-service configuration.

### 4. Configure Environment Variables

1. Create `backend/.env` using the backend example above and fill in your local database credentials and service URLs.
2. Create `frontend/.env.local` and set `VITE_API_BASE_URL` to the backend address.
3. Confirm that `.env`, `.env.local`, and `.env.*.local` are ignored by Git.
4. If using VS Code, open the repository root and launch `AskYourDocumentsApplication` from **Run and Debug**. Confirm that `.vscode/launch.json` points to `${workspaceFolder}/backend/.env`.

Do not commit real credentials or local environment files.

### 5. Run the Backend

With the repository root open in VS Code, select **AskYourDocumentsApplication** in the Run and Debug panel and press `F5`. The Java launch configuration loads `backend/.env` through its `envFile` setting.

If you prefer to run from a terminal using Maven, make sure the required variables are already available in that terminal's environment; Maven does not automatically read the `.env` file described above.

### 6. Run the Frontend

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

The frontend will be available at the local development URL displayed by Vite. Ensure `VITE_API_BASE_URL` points to the running backend.

## Current Limitations

The project is still under active development. Current limitations include:

- Retrieval is based on semantic vector similarity; exact lookups and calculations over structured spreadsheet data are not supported. Spreadsheet formats such as XLSX, XLS, ODS, and CSV are intentionally not in the supported upload list.
- OCR is disabled in the current PDF conversion configuration, so scanned PDFs and image-only content may not be extracted correctly.
- Backend file-type validation checks filename extensions; it does not verify file contents or guarantee that a file is valid and parseable.
- Documents cannot be deleted while their status is `PROCESSING`. Docling Serve processing cannot currently be cancelled through the application's deletion flow.
- SSE status notifications are transient. The frontend reconciles by refreshing the document list after connecting or reconnecting, but events are not persisted for later delivery.
- SSE events are currently broadcast to all connected clients rather than scoped to individual authenticated users.
- Advanced retrieval improvements, such as hybrid search, multi-query expansion, and reranking, have not been implemented.
- More advanced conversation context management for long conversations is still needed.
- Persistent recovery and retry mechanisms for interrupted background ingestion jobs have not been implemented.
- Conversation listing and restoration through the user interface have not been implemented.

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
