# Ask Your Documents

**Ask Your Documents** is a full-stack, AI-powered document question-answering application that allows users to upload documents, search their content, and ask questions using natural language.

The application uses **Retrieval-Augmented Generation (RAG)** to retrieve relevant information from uploaded documents and generate answers grounded in their content. It also supports conversational interactions, allowing users to ask follow-up questions while maintaining context from previous messages.

It combines Spring Boot, Spring AI, PostgreSQL with PGVector, and locally hosted language models through Ollama.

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
- Perform document ingestion asynchronously in the background, allowing upload requests to return without waiting for processing to finish.
- Use **Hybrid Chunking** to divide documents into meaningful, structurally aware chunks.
- Preserve relevant document metadata, including filenames, document identifiers, chunk indices, and page numbers when available.
- Generate vector embeddings for document chunks.
- Track document processing status through `PROCESSING`, `READY`, and `FAILED` states.

### Retrieval-Augmented Generation
- Store document chunks and embeddings in PostgreSQL using **PGVector**.
- Perform semantic similarity searches to retrieve relevant document content.
- Use retrieved document excerpts as context for answer generation.
- Generate responses grounded exclusively in the uploaded documents.
- Include inline source citations and associated source references, with page information when available.
- Filter and validate generated citations to ensure they correspond to retrieved sources.

### Conversational RAG
- Maintain persistent conversation history using the Spring AI Session API and PostgreSQL.
- Support follow-up questions using previous conversation context.
- Contextualize ambiguous questions into standalone retrieval queries using `CompressionQueryTransformer`.
- Include relevant conversation history when generating responses.
- Keep retrieved document excerpts as the authoritative evidence for factual answers.
- Associate source metadata with AI responses for displaying citations.

### AI-Powered Chat
- Ask natural-language questions about uploaded documents.
- Display AI-generated answers with Markdown formatting.
- View the sources used to generate each response.
- Run language models locally through Ollama.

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
| Java | Programming language |
| Spring Boot | Backend application framework |
| Spring AI | LLM, RAG, and session integration |
| Spring AI RAG | Query contextualization and retrieval components |
| Spring AI Session API | Conversation history and session management |
| Spring Data JPA | Relational database access |
| PostgreSQL | Relational database and session storage |
| PGVector | Vector storage and similarity search |
| Docling | Document parsing and content extraction |
| Docling Serve | Document processing service |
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
| `qwen3-embedding:0.6b` | Embedding generation for semantic retrieval |

Running the models locally allows the application to perform inference without relying on an externally hosted LLM API.

## How It Works

The application follows a Retrieval-Augmented Generation (RAG) workflow consisting of two main processes: document ingestion and conversational question answering.

### 1. Document Ingestion

When a user uploads a document, the following steps take place:

1. **Document Upload:** The original document is uploaded and its metadata is stored in PostgreSQL.
2. **Immediate Response:** The backend returns an HTTP `202 Accepted` response after saving the document, without waiting for ingestion to finish.
3. **Background Processing:** A dedicated background task handles the document ingestion independently of the upload request.
4. **Content Extraction:** Docling processes the document and extracts its content and structural information.
5. **Document Chunking:** The extracted content is divided into smaller, meaningful chunks using Docling's Hybrid Chunker.
6. **Metadata Association:** Each chunk is associated with its original document identifier and relevant metadata, including page information when available.
7. **Embedding Generation:** The embedding model converts each chunk into a vector representation.
8. **Vector Storage:** The chunks, embeddings, and associated metadata are stored in PGVector.
9. **Status Update:** The document status is updated to `READY` when ingestion succeeds or `FAILED` when processing encounters an error.

### 2. Conversational Question Answering

When a user submits a question, the following steps take place:

1. **Conversation Identification:** The request includes a conversation identifier. A new conversation session is created when the user starts a new conversation.
2. **Conversation History Retrieval:** Previous messages are retrieved from the persistent conversation history.
3. **Query Contextualization:** The current question and conversation history are passed to `CompressionQueryTransformer` to generate a standalone retrieval query when contextualization is needed.
4. **Semantic Retrieval:** The contextualized query is used to search PGVector for relevant document chunks based on vector similarity.
5. **Context Preparation:** The retrieved document excerpts and relevant conversation history are assembled into a prompt for the language model.
6. **Response Generation:** Ollama generates an answer using the retrieved document excerpts as its factual evidence. Conversation history provides context for understanding follow-up questions.
7. **Citation Processing:** Generated citations are validated, invalid references are removed, and valid source numbers are renumbered.
8. **Conversation Persistence:** The original user message, final AI response, and associated source metadata are saved to the conversation history.
9. **Response Delivery:** The answer, conversation identifier, and source references are returned to the frontend.

The application uses conversation history to understand the context of questions, but previous AI responses are not treated as authoritative evidence. Factual answers must remain grounded in the currently retrieved document excerpts.

## Document Deletion

When a user deletes a document, the application removes its associated data:

1. Delete all vector records associated with the document identifier from PGVector.
2. Delete the original uploaded file from local storage.
3. Delete the document metadata record from PostgreSQL.

Using the document identifier as vector metadata allows the application to remove all chunks belonging to a document without retrieving them individually.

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
- Docker, when using Arconia Dev Services to manage Docling Serve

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

The backend uses Docling Serve for document processing.

Docling Serve can be managed through Arconia Dev Services in development when Docker is available and the relevant development dependency is enabled.

Alternatively, run Docling Serve separately and configure its API URL in the backend application.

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

- Advanced retrieval improvements, such as hybrid search, reranking, and query expansion.
- Conversation listing and restoration through the user interface.
- More advanced conversation context management for long conversations.
- Persistent recovery and retry mechanisms for interrupted background ingestion jobs.
- Further UI and user experience improvements.

## Project Goals

The primary goal of this project is to develop a practical document question-answering application while exploring and applying concepts related to:

- Large Language Models (LLMs)
- Retrieval-Augmented Generation (RAG)
- Conversational RAG and session management
- Query contextualization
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
