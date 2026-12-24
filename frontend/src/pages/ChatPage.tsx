import { useEffect, useState } from "react";
import ChatWindow from "../components/chat/ChatWindow";
import DocumentsPanel from "../components/documents/DocumentsPanel";
import type { ChatMessage, UploadedDocument } from "../types/types";
import { deleteDocument, getChatResponse, getDocuments, uploadDocument } from "../services/api";
import { RiMenu5Line } from "react-icons/ri";
import { toast } from "sonner";


export default function ChatPage() {
    const [conversationId, setConversationId] = useState<string | null>(null);
    const [documentList, setDocumentList] = useState<UploadedDocument[]>([]);
    const [conversation, setConversation] = useState<(ChatMessage)[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [isSending, setIsSending] = useState(false);
    const [isUploading, setIsUploading] = useState(false);
    const [chatError, setChatError] = useState<string | null>(null);

    // Open DocumentPanel for mobile
    const [isDocPanelOpen, setIsDocPanelOpen] = useState(false);

    // Load documents from backend when page loads
    useEffect(() => {
        const fetchDocuments = async () => {
            try {
                setIsLoading(true);

                const data = await getDocuments();
                setDocumentList(data);
            } catch(err) {
                toast.error("Failed to load documents", {
                    description: err instanceof Error
                        ? err.message
                        : "An unexpected error occurred."
                });
            } finally {
                setIsLoading(false);
            }
        };

        fetchDocuments();
    }, []);

    // Check whether any documents are still being processed.
    const hasProcessingDocuments: boolean = documentList.some(
        document => document.status === "PROCESSING"
    );

    useEffect(() => {
        // Only poll the backend when at least one document is processing
        if(!hasProcessingDocuments) return;

        let timeoutId: number;
        let isActive = true;

        // Fetch the latest document list to update processing statuses
        const pollDocumentStatus = async () => {
            try {
                const documents = await getDocuments();

                // Update the document list only if the effect is still active
                if (isActive) {
                    setDocumentList(documents);
                }
            } catch(err) {
                console.error("Failed to refresh document statuses:", err);
            } finally {
                // Schedule the next poll if the effect is still active
                if (isActive) {
                    timeoutId = window.setTimeout(
                        pollDocumentStatus,
                        3000
                    )
                }
            }
        };

        // Start polling after three seconds
        timeoutId = window.setTimeout(pollDocumentStatus, 3000);

        // Clean up the timeout when the effect runs again or the component unmounts.
        return () => {
            isActive = false;
            window.clearTimeout(timeoutId);
        };

    }, [hasProcessingDocuments]);

    // Handle file uploads
    const handleUpload = async (file: File) => {
        try {
            setIsUploading(true);

            const uploadedDocument: UploadedDocument = await uploadDocument(file);

            setDocumentList(current => [...current, uploadedDocument]);

            toast.success("Document uploaded", {
                description: `${uploadedDocument.fileName} is being processed.`
            });

        } catch(err) {
            toast.error("Upload failed", {
                description: err instanceof Error
                    ? err.message
                    : "Failed to upload document."
            });
        } finally {
            setIsUploading(false);
        }
    };

    // Handle deleting files
    const handleDelete = async (documentId: string) => {
        try {
            await deleteDocument(documentId);

            setDocumentList(currect => 
                currect.filter(document => document.id !== documentId));

            toast.success("Document deleted");

        } catch(err) {
            toast.error("Failed to delete document", {
                description: err instanceof Error
                    ? err.message
                    : "An unexpected error occurred."
            });
        }
    };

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
            const response = await getChatResponse(
                conversationId,
                trimmedMessage
            );

            setConversationId(response.conversationId);

            const aiChatResponse: ChatMessage = {
                id: crypto.randomUUID(),
                role: "aichatbot",
                content: response.answer,
                sources: response.sources
            }

            setConversation(current => [...current, aiChatResponse]);

        } catch(err) {
            toast.error("Failed to get AI response", {
                description: err instanceof Error
                    ? err.message
                    : "An unexpected error occurred."
            });

            setChatError("Failed to get AI response");
        } finally {
            setIsSending(false);
        }
    };

    return(
        <div className="flex w-full">

            {/* Menu button */}
            <button 
                type="button"
                aria-label={isDocPanelOpen ? "Close documents panel" : "Open documents panel"}
                aria-expanded={isDocPanelOpen}
                aria-controls="documents-panel"
                className="
                    absolute top-3 left-2 p-1.5 z-[60] text-primary
                    flex justify-center items-center rounded-full
                    border-1 border-border bg-surface
                    shadow-lg md:hidden
                "
                onClick={() => setIsDocPanelOpen((prev) => !prev)}
            >
                <RiMenu5Line
                    size={24}
                    className={`transition-transform duration-300 ease-in-out
                        ${isDocPanelOpen ? "rotate-90" : "rotate-0"}`}
                />
            </button>

            {/* Backdrop */}
            {isDocPanelOpen && (
                <button
                    type="button"
                    aria-label="Close documents panel"
                    className="fixed inset-0 z-40 bg-black/40 md:hidden"
                    onClick={() => setIsDocPanelOpen(false)}
                />
            )}

            <DocumentsPanel
                documentList={documentList}
                isUploading={isUploading}
                onUpload={handleUpload}
                onDelete={handleDelete}
                isDocPanelOpen={isDocPanelOpen}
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