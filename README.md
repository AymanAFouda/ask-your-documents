# Ask Your Documents

**Ask Your Documents** is a full-stack, AI-powered document question-answering application that allows users to upload documents, search their content, and ask questions using natural language.

The application uses **Retrieval-Augmented Generation (RAG)** to retrieve relevant information from uploaded documents and generate answers grounded in their content. It combines Spring Boot, Spring AI, PostgreSQL with PGVector, and locally hosted language models through Ollama.

The project is being developed as a practical exploration of document processing, semantic retrieval, and local LLM integration.

## Features

### Document Management
- Upload and manage documents through the web interface.
- View uploaded documents and their processing status.
- Delete documents, including their original uploaded files, database records, and associated vector embeddings.
- Support for multiple document formats through Docling.

### Document Processing and Ingestion
- Extract document content and structure using **Docling**.
- Process documents through Docling Serve.
- Use **Hybrid Chunking** to divide documents into meaningful, structurally aware chunks.
- Preserve relevant document metadata, including filenames, document identifiers, chunk indices, and page numbers when available.
- Generate vector embeddings for document chunks.

### Retrieval-Augmented Generation
- Store document chunks and embeddings in PostgreSQL using **PGVector**.
- Perform semantic similarity searches to retrieve relevant document content.
- Use retrieved document excerpts as context for answer generation.
- Generate responses grounded in the uploaded documents.
- Include inline source citations and associated source references, with page information when available.

### AI-Powered Chat
- Ask natural-language questions about uploaded documents.
- Display AI-generated answers with Markdown formatting.
- View the sources used to generate each response.
- Run the language model locally through Ollama.

### User Interface
- React-based chat interface.
- Document management panel with upload and deletion controls.
- Responsive layout with a slide-in document panel on smaller screens.
- Loading and error states for document operations and chat requests.

## Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java | Programming language |
| Spring Boot | Backend application framework |
| Spring AI | LLM and vector database integration |
| Spring Data JPA | Relational database access |
| PostgreSQL | Relational database |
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
| `qwen3.5:4b` | Language model for generating answers |
| `qwen3-embedding:0.6b` | Embedding generation for semantic retrieval |

Running the models locally allows the application to perform inference without relying on an externally hosted LLM API.

## How It Works

The application follows a Retrieval-Augmented Generation (RAG) workflow consisting of two main processes: document ingestion and question answering.

### 1. Document Ingestion

When a user uploads a document, the following steps take place:

1. **Document Upload:** The original document is uploaded and its metadata is stored in PostgreSQL.
2. **Content Extraction:** Docling processes the document and extracts its content and structural information.
3. **Document Chunking:** The extracted content is divided into smaller, meaningful chunks using Docling's Hybrid Chunker.
4. **Metadata Association:** Each chunk is associated with its original document identifier and relevant metadata, including page information when available.
5. **Embedding Generation:** The embedding model converts each chunk into a vector representation.
6. **Vector Storage:** The chunks, embeddings, and associated metadata are stored in PGVector.

### 2. Question Answering

When a user submits a question, the following steps take place:

1. **User Query:** The question is sent to the Spring Boot backend.
2. **Semantic Retrieval:** The query is used to search PGVector for relevant document chunks based on vector similarity.
3. **Context Preparation:** The retrieved chunks are assembled into context for the language model.
4. **Prompt Construction:** The question and retrieved context are provided to the language model with instructions to ground its response in the supplied document excerpts.
5. **Response Generation:** Ollama generates an answer using the retrieved context.
6. **Source Association:** The response's inline citations are matched to the retrieved chunks, and the corresponding source metadata is prepared.
7. **Response Delivery:** The answer and source references are returned to the frontend for display.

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

- Java 17 or later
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

Open src/services/api.ts and configure the API_BASE_URL variable to point to your backend server:

```
const API_BASE_URL = "http://localhost:8080";
```

Start the Vite development server:

```bash
npm run dev
```

The frontend will be available at the local development URL displayed by Vite.

## Current Limitations

The project is still under active development. Some capabilities are not yet implemented:

- Persistent conversation history and multi-turn conversational memory.
- Additional retrieval improvements, such as reranking and more advanced retrieval strategies.
- Further UI and user experience improvements.

## Project Goals

The primary goal of this project is to develop a practical document question-answering application while exploring and applying concepts related to:

- Large Language Models (LLMs)
- Retrieval-Augmented Generation (RAG)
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
