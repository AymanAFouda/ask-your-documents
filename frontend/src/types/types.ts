export interface UploadedDocument {
    id: string;
    filename: string;
    filePath: string;
    contentType: string;
    status?: "PROCESSING" | "READY";
    uploadedAt: string;
};

export type UserMessage = string;

export interface ChatResponse {
    content: string;
    sources?: SourceReference[];
}

export interface SourceReference {
    sourceNumber: number;
    documentId: string;
    fileName: string;
    chunkIndex: number;
    pageNumbers: number[];
}