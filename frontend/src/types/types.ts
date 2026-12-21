export type MessageRole = "user" | "aichatbot"

export type ChatMessage = {
    id: string;
    role: MessageRole;
    content: string;
    sources?: SourceReference[];
}

export interface ChatResponse {
    answer: string;
    sources?: SourceReference[];
}

export interface SourceReference {
    sourceNumber: number;
    documentId: string;
    fileName: string;
    chunkIndex: number;
    pageNumbers: number[];
}

export type DocumentStatus = "PROCESSING" | "READY" | "FAILED";

export interface UploadedDocument {
    id: string;
    fileName: string;
    filePath: string;
    contentType: string;
    status: DocumentStatus;
    uploadedAt: string;
};