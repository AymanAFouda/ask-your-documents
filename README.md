# Ask Your Documents

**Ask Your Documents** is an AI-powered document question-answering application that allows users to upload documents and retrieve information from their content through natural language queries.

The application uses **Retrieval-Augmented Generation (RAG)** to retrieve relevant information from uploaded documents and provide context-aware responses using a locally hosted Large Language Model (LLM).

The project is being developed with Spring Boot, Spring AI, and React, with a focus on building a practical document retrieval and AI-powered question-answering system.

## Key Features

- **Document Management:** Upload and manage documents through the application.
- **Document Processing:** Extract and process document content for retrieval.
- **Intelligent Chunking:** Divide documents into meaningful chunks to preserve context and improve retrieval quality.
- **Semantic Search:** Retrieve relevant document content using vector similarity search.
- **AI-Powered Question Answering:** Generate responses grounded in the retrieved document content.
- **Local LLM Integration:** Run language models locally through Ollama.

*Features are being implemented incrementally.*

## Technology Stack

### Backend
- Java
- Spring Boot
- Spring AI
- Spring Data JPA
- PostgreSQL
- PGVector
- Ollama

### Frontend
- TypeScript
- React
- Vite
- Tailwind CSS

## How It Works

The application is designed around a Retrieval-Augmented Generation (RAG) workflow:

1. **Document Upload:** Users upload documents to the application.
2. **Content Extraction:** Text is extracted from the uploaded documents.
3. **Document Chunking:** Extracted text is divided into smaller, meaningful chunks.
4. **Embedding Generation:** Document chunks are converted into vector embeddings.
5. **Vector Storage:** Embeddings and their associated content are stored for retrieval.
6. **Similarity Search:** When a user submits a question, relevant document chunks are retrieved using vector similarity search.
7. **Response Generation:** The retrieved content is provided to the language model to generate a relevant response.

## Project Structure

```text
ask-your-documents/
├── backend/          # Spring Boot application
├── frontend/         # React application
├── .gitignore
└── README.md
```

## Project Goals

The primary goal is to develop a document question-answering application while exploring and applying concepts related to:

- Large Language Model integration
- Retrieval-Augmented Generation (RAG)
- Vector embeddings and similarity search
- Document processing and retrieval
- Backend API development
- Full-stack application development

---

**Status:** Under active development.