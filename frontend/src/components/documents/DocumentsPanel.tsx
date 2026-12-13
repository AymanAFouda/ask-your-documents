import DocumentList from "./DocumentList";
import DocumentUpload from "./DocumentUpload";
import type { UploadedDocument } from "../../types/types";

let documents: UploadedDocument[] = [
    {
    id: "550e8400-e29b-41d4-a716-446655440000",
    filename: "Financial_Report.pdf",
    contentType: "application/pdf",
    status: "READY",
    uploadedAt: "2026-12-08T14:30:00.000Z"
  },
  {
    id: "6ba7b810-9dad-11d1-80b4-00c04fd430c8",
    filename: "employee_onboarding_list.csv",
    contentType: "text/csv",
    status: "PROCESSING",
    uploadedAt: "2026-12-09T09:15:22.000Z"
  },
  {
    id: "f47ac10b-58cc-4372-a567-0e02b2c3d479",
    filename: "system_architecture_system_architecture.ppt",
    contentType: "application/vnd.openxmlformats-officedocument.presentationml.presentation",
    status: "READY",
    uploadedAt: "2026-12-09T11:45:10.000Z"
  }
]

export default function DocumentsPanel() {
    return(
        <aside className="flex flex-col w-85 shrink-0 border-r-1 border-border">
            <DocumentList documents={documents} />
            <DocumentUpload />
        </aside>
    )
}