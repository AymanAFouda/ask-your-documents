export type MessageRole = "user" | "aichatbot";

export type ChatMessage = {
    id: string;
    role: MessageRole;
    content: string;
    sources?: SourceReference[];
}

export interface ChatRequest {
    conversationId: string | null;
    message: string;
}

export interface ChatResponse {
    conversationId: string;
    answer: string;
    sources?: SourceReference[];
}

export interface SourceReferenceMetadata {
    sourceNumber: number;
    documentId: string;
    fileName: string;
    chunkIndex: number;
    pageNumbers: number[];
}

export interface SourceReference {
    metadata: SourceReferenceMetadata;
    content: string;
}

export type DocumentStatus = "PROCESSING" | "READY" | "FAILED";

export interface UploadedDocument {
    id: string;
    fileName: string;
    filePath: string;
    contentType: string;
    status: DocumentStatus;
    uploadedAt: string;
}

export interface DocumentStatusEvent {
    documentId: string;
    status: DocumentStatus;
}