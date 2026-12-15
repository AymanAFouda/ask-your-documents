import type { ChatResponse, UploadedDocument, UserMessage } from "../types/types";

const API_BASE_URL = "http://localhost:8080/api"

export async function getDocuments(): Promise<UploadedDocument[]> {
    const response = await fetch(`${API_BASE_URL}/documents`);

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to fetch documents');
    }

    const data: UploadedDocument[] = await response.json();
    return data;
}

export async function uploadDocument(file: File): Promise<UploadedDocument> {
    const formData = new FormData();
    formData.append("file", file);

    const response  = await fetch(`${API_BASE_URL}/documents`, {
        method: "POST",
        body: formData
    });

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || "Failed to upload document");
    }

    const data: UploadedDocument = await response.json();
    return data;
}

export async function deleteDocument(id: string): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/documents/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to delete document');
    }
}

export async function getChatResponse(message: UserMessage): Promise<ChatResponse> {
    const params = new URLSearchParams({ message });
    const response = await fetch(`${API_BASE_URL}/chat?${params.toString()}`);

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to send user message');
    }

    const data: ChatResponse = await response.json();
    return data;
}