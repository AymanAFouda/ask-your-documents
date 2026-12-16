import { useEffect, useState } from "react";
import ChatWindow from "../components/chat/ChatWindow";
import DocumentsPanel from "../components/documents/DocumentsPanel";
import type { ChatMessage, UploadedDocument } from "../types/types";
import { deleteDocument, getChatResponse, getDocuments, uploadDocument } from "../services/api";


export default function ChatPage() {
    const [documentList, setDocumentList] = useState<UploadedDocument[]>([]);
    const [conversation, setConversation] = useState<(ChatMessage)[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [isSending, setIsSending] = useState(false);
    const [isUploading, setIsUploading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [chatError, setChatError] = useState<string | null>(null);

    // Load documents from backend when page loads
    useEffect(() => {
        const fetchDocuments = async () => {
            try {
                setIsLoading(true);
                setError(null);

                const data = await getDocuments();
                setDocumentList(data);
            } catch(err) {
                setError("failed to load documents");
            } finally {
                setIsLoading(false);
            }
        };

        fetchDocuments();
    }, []);

    // Handle file uploads
    const handleUpload = async (file: File) => {
        try {
            setIsUploading(true);
            setError(null);

            const uploadedDocument: UploadedDocument = await uploadDocument(file);

            setDocumentList(current => [...current, uploadedDocument]);

        } catch(err) {
            setError("failed to upload the document");
        } finally {
            setIsUploading(false);
        }
    }

    // Handle deleting files
    const handleDelete = async (documentId: string) => {
        try {
            setError(null)

            await deleteDocument(documentId);

            setDocumentList(currect => 
                currect.filter(document => document.id !== documentId));
        } catch(err) {
            setError("Failed to delete the document");
        }
    }

    // Handle sending user message to backend
    const handleSendMessage = async (content: string) => {
        const trimmedMessage: string = content.trim();

        if (!trimmedMessage || isSending) return;

        const userMessage: ChatMessage = {
            id: crypto.randomUUID(),
            role: "user",
            content: trimmedMessage
        }

        setConversation(current => [...current, userMessage]);
        setIsSending(true);
        setChatError(null);

        try {
            const response = await getChatResponse(trimmedMessage);

            const aiChatResponse: ChatMessage = {
                id: crypto.randomUUID(),
                role: "aichatbot",
                content: response.answer,
                sources: response.sources
            }

            setConversation(current => [...current, aiChatResponse]);

        } catch(err) {
            setChatError("Failed to get an AI response");
        } finally {
            setIsSending(false);
        }
    }

    return(
        <div className="flex w-full">
            <DocumentsPanel
                documentList={documentList}
                isUploading={isUploading}
                onUpload={handleUpload}
                onDelete={handleDelete}
            />

            <ChatWindow 
                conversation={conversation}
                isSending={isSending}
                chatError={chatError}
                onSend={handleSendMessage}
            />
        </div>
    )
}