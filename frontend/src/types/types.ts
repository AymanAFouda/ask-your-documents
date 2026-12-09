export interface UploadedDocument {
    id: string;
    filename: string;
    contentType: string;
    status: "PROCESSING" | "READY";
    uploadedAt: string;
}