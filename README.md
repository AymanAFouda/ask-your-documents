# Ask Your Documents

**Ask Your Documents** is a full-stack, AI-powered document question-answering application that allows users to upload documents, search their content, and ask questions using natural language.

The application uses **Retrieval-Augmented Generation (RAG)** to retrieve relevant information from uploaded documents and generate answers grounded in their content. It also supports conversational interactions, allowing users to ask follow-up questions while maintaining context from previous messages.

It combines Spring Boot, Spring AI, PostgreSQL with PGVector, Docling, and locally hosted language models through Ollama.

The project is being developed as a practical exploration of document processing, semantic retrieval, conversational RAG, and local LLM integration.

## Features

### Document Management

- Upload and manage documents through the web interface.
- View uploaded documents and their processing status.
- Delete documents, including their original uploaded files, database records, and associated vector embeddings.
- Support for multiple document formats through Docling.

### Document Processing and Ingestion

- Extract document content and structure using **Docling**.
- Process documents through Docling Serve.
- Use asynchronous Docling processing and polling so long-running document conversions do not depend on a single synchronous request.
- Perform document ingestion asynchronously in the background, allowing upload requests to return without waiting for processing to finish.
- Use **Hybrid Chunking** to divide documents into meaningful, structurally aware chunks, with a configured maximum of 512 tokens.
- Disable OCR in the current PDF conversion configuration to reduce processing time for PDFs that already contain selectable text.
- Preserve relevant document metadata, including filenames, document identifiers, chunk indices, and page numbers when available.
- Generate vector embeddings for document chunks using Qwen3 Embedding.
- Track document processing status through `PROCESSING`, `READY`, and `FAILED` states.

> **OCR note:** OCR is currently disabled for PDF conversion. This is suitable for digitally generated PDFs that contain an extractable text layer. Scanned PDFs or image-only pages may require OCR to be enabled; otherwise, their text may not be extracted correctly.

### Retrieval-Augmented Generation

- Store document chunks and embeddings in PostgreSQL using **PGVector**.
- Perform semantic similarity searches to retrieve relevant document content.
- Use a top-K value of `8` and a similarity threshold of `0.4` in the current retrieval configuration.
- Add a Qwen3 retrieval-specific instruction to the standalone query before embedding it for similarity search.
- Apply the retrieval instruction to the query side only; document chunks are embedded without that query instruction.
- Use retrieved document excerpts as context for answer generation.
- Generate responses grounded in the uploaded documents.
- Include inline source citations and associated source references, with page information when available.
- Filter generated citations to keep references corresponding to retrieved sources, and renumber them based on their first appearance in the answer.

### Conversational RAG

- Maintain persistent conversation history using the Spring AI Session API and PostgreSQL.
- Support follow-up questions using previous conversation context.
- Contextualize follow-up questions into standalone retrieval queries using `CompressionQueryTransformer`.
- Apply the Qwen3 retrieval instruction after query contextualization and before vector search.
- Include relevant conversation history when generating responses.
- Keep retrieved document excerpts as the evidence for factual answers; conversation history provides context rather than authoritative document evidence.
- Associate source metadata with AI responses for displaying citations.

### AI-Powered Chat

- Ask natural-language questions about uploaded documents.
- Display AI-generated answers with Markdown formatting.
- View the sources used to generate each response.
- Run language models locally through Ollama.
- Preload the chat and embedding models when the backend starts, reducing the delay on the first model request.

### User Interface

- React-based chat interface.
- Document management panel with upload and deletion controls.
- Responsive layout with a slide-in document panel on smaller screens.
- Document processing status indicators.
- Loading and error states for document operations and chat requests.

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
| Vite | Development server and build tool |
| Tailwind CSS v4 | Styling |
| React Router | Client-side routing |
| React Markdown | Markdown rendering |
| React Icons | Icon components |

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

The instruction guides the embedding model toward the document-retrieval task. It is added to search queries, not to the document chunks during ingestion. Running the models locally allows the application to perform inference without relying on an externally hosted LLM API.

## How It Works

The application follows a Retrieval-Augmented Generation (RAG) workflow consisting of two main processes: document ingestion and conversational question answering.

### 1. Document Ingestion

When a user uploads a document, the following steps take place:

1. **Document Upload:** The original document is uploaded and its metadata is stored in PostgreSQL.
2. **Immediate Response:** The backend returns an HTTP `202 Accepted` response after saving the document, without waiting for ingestion to finish.
3. **Background Processing:** A dedicated background task handles document ingestion independently of the upload request.
4. **Content Extraction:** Docling Serve processes the document and extracts its content and structural information. OCR is currently disabled in the PDF conversion configuration.
5. **Document Chunking:** The extracted content is divided into smaller, meaningful chunks using Docling's Hybrid Chunker, configured with a maximum of 512 tokens.
6. **Metadata Association:** Each chunk is associated with its original document identifier and relevant metadata, including page information when available.
7. **Embedding Generation:** The Qwen3 embedding model converts each chunk into a vector representation.
8. **Vector Storage:** The chunks, embeddings, and associated metadata are stored in PGVector.
9. **Status Update:** The document status is updated to `READY` when ingestion succeeds or `FAILED` when processing encounters an error.

### 2. Conversational Question Answering

When a user submits a question, the following steps take place:

1. **Conversation Identification:** The request includes a conversation identifier. A new conversation session is created when the user starts a new conversation.
2. **Conversation History Retrieval:** Previous messages are retrieved from the persistent conversation history.
3. **Query Contextualization:** When conversation history is available, the current question and previous messages are passed to `CompressionQueryTransformer` to produce a standalone retrieval query.
4. **Query Instruction:** A task-specific Qwen3 retrieval instruction is prepended to the standalone query before it is embedded.
5. **Semantic Retrieval:** The formatted query is used to search PGVector for relevant document chunks based on vector similarity. The current configuration retrieves up to 8 chunks with a similarity threshold of `0.4`.
6. **Context Preparation:** The retrieved document excerpts and conversation history are assembled into a prompt for the language model.
7. **Response Generation:** Ollama generates an answer using the retrieved document excerpts as its factual evidence. Conversation history provides context for understanding follow-up questions.
8. **Citation Processing:** Generated citations are checked against the retrieved sources, invalid references are removed, and valid source numbers are renumbered.
9. **Conversation Persistence:** The original user message, final AI response, and associated source metadata are saved to the conversation history.
10. **Response Delivery:** The answer, conversation identifier, and source references are returned to the frontend.

The application uses conversation history to understand the context of questions, but previous AI responses are not treated as authoritative evidence. Factual answers should remain grounded in the document excerpts retrieved for the current question.

## Docling Serve Configuration

Docling Serve can be run through Arconia Dev Services or as a separately managed service.

- **Arconia Dev Services:** Convenient for local development. The default Docling Dev Service image is CPU-based.
- **External Docling Serve:** Useful when configuring Docling Serve independently, including when testing GPU acceleration.

For the current GPU-based local setup, Docling Serve is run as a separate Docker container. Docker must support NVIDIA GPU passthrough, and the NVIDIA Container Toolkit must be configured on the host.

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
arconia.docling.base-url=http://localhost:5001
arconia.docling.async-poll-interval=2s
arconia.docling.async-timeout=15m
```

The asynchronous polling interval controls how often the application checks the Docling task status. The asynchronous timeout controls how long it waits for the task to finish; it does not make document conversion itself faster.

The CUDA image accelerates supported Docling pipeline stages. Not every component necessarily uses CUDA; OCR has its own runtime/provider requirements. Check the Docling Serve logs to verify which accelerator each stage actually uses.

## Document Deletion

When a user deletes a document, the application removes its associated data:

1. Delete all vector records associated with the document identifier from PGVector.
2. Delete the original uploaded file from local storage.
3. Delete the document metadata record from PostgreSQL.

Using the document identifier as vector metadata allows the application to remove all chunks belonging to a document without retrieving them individually.

## Local Ingestion Performance

In a local test using the same PDF and GPU-enabled Docling Serve setup, disabling OCR reduced the measured Docling processing time from approximately 415 seconds to 23 seconds. Embedding generation and vector storage took approximately 8 seconds in both runs.

These timings are specific to the tested document and hardware. OCR should be enabled for scanned PDFs or image-only pages when text extraction requires it.

## Project Structure

```text
ask-your-documents/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           └── prompts/
│   └── pom.xml
│
├── frontend/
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
│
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

### 1. Set Up PostgreSQL

Create a PostgreSQL database for the application and enable the PGVector extension:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Configure the database connection and credentials in the backend configuration.

Spring AI Session JDBC also uses PostgreSQL to persist conversation sessions and their associated messages. The session schema can be initialized through the application's configuration.

### 2. Set Up Ollama

Install Ollama and download the models used by the application:

```bash
ollama pull qwen3.5:4b
ollama pull qwen3-embedding:0.6b
```

Make sure Ollama is running and that the backend is configured to use the corresponding model names.

### 3. Set Up Docling Serve

Choose one of the following approaches:

**Option A: Arconia Dev Services**

Use the Arconia Docling Dev Service for local development when Docker is available and the relevant development dependency is enabled. Its default image is CPU-based.

**Option B: External Docling Serve**

Run Docling Serve separately and configure its API URL in the backend application. For the GPU-enabled setup described above, start the CUDA container with Docker's `--gpus all` option, then disable Arconia's Docling Dev Service and configure the external base URL.

The backend is configured to use asynchronous Docling task processing with a polling interval of `2s` and a task timeout of `15m`.

### 4. Run the Backend

Navigate to the backend directory:

```bash
cd backend
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

Make sure the database, Ollama, and Docling Serve configurations are correct before starting the application.

### 5. Run the Frontend

Navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Open `src/services/api.ts` and configure the `API_BASE_URL` variable to point to your backend server:

```typescript
const API_BASE_URL = "http://localhost:8080";
```

Start the Vite development server:

```bash
npm run dev
```

The frontend will be available at the local development URL displayed by Vite.

## Current Limitations

The project is still under active development. Some capabilities are not yet implemented:

- Advanced retrieval improvements, such as hybrid search, multi-query expansion, and reranking.
- Conversation listing and restoration through the user interface.
- More advanced conversation context management for long conversations.
- Persistent recovery and retry mechanisms for interrupted background ingestion jobs.
- Automatic detection of scanned PDFs and conditional OCR configuration.
- Further UI and user experience improvements.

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
