import type { ChatResponse, UploadedDocument } from "../types/types";


const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;
export const DOCUMENT_STATUS_EVENTS_URL = API_BASE_URL + "/api/documents/events"


export async function getDocuments(): Promise<UploadedDocument[]> {
    const response = await fetch(`${API_BASE_URL}/api/documents`);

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

    const response  = await fetch(`${API_BASE_URL}/api/documents`, {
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
    const response = await fetch(`${API_BASE_URL}/api/documents/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to delete document');
    }
}

export async function getChatResponse(
    conversationId: string | null,
    message: string
): Promise<ChatResponse> {

    const response = await fetch(`${API_BASE_URL}/api/chat`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({conversationId, message})
    });

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to send user message');
    }

    return response.json();
}