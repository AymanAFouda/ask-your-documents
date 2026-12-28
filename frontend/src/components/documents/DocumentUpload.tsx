import { useRef, type ChangeEvent } from "react";
import { MdOutlineFileUpload } from "react-icons/md";


interface DocumentUploadProps {
    isUploading: boolean;
    onUpload: (file: File) => Promise<void>;
}

export default function DocumentUpload({ isUploading, onUpload }: DocumentUploadProps) {
    
    const fileInputRef = useRef<HTMLInputElement>(null);
    const handleClick = () => {
        fileInputRef.current?.click();
    };

    function handleFileChange(event: ChangeEvent<HTMLInputElement>): void {
        const file = event.currentTarget.files?.[0];

        if(file) {
            void onUpload(file);
        }

        event.currentTarget.value = "";
    };

    return(
        <div className="shrink-0 border-t-1 border-border py-2 px-3 w-full">
            <input
                ref={fileInputRef}
                type="file" 
                accept=".pdf,.docx,.txt,.md,.html,.htm,.pptx,.odt,.rtf,.epub"
                className="hidden"
                onChange={handleFileChange}
                disabled={isUploading}
            />

            <button
                type="button"
                aria-label="Upload document"
                onClick={handleClick}
                disabled={isUploading}
                className="
                    flex items-center justify-center w-full p-2
                    border-1 border-border rounded-full cursor-pointer 
                    bg-primary text-white transition-colors
                    hover:bg-primary-hover disabled:bg-primary-hover
                    disabled:cursor-wait shadow-lg
                "
            >
                {!isUploading && (<MdOutlineFileUpload size={28} />)}
                <span className="font-semibold font-heading ml-2">
                    {isUploading ? "Uploading..." : "Upload documents"}
                </span>
            </button>
        </div>
    )
}