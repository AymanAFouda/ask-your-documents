import { useRef } from "react";
import { MdOutlineFileUpload } from "react-icons/md";


export default function DocumentUpload() {
    
    const fileInputRef = useRef<HTMLInputElement>(null);

    const handleClick = () => {
        fileInputRef.current?.click();
    }

    return(
        <div className="shrink-0 border-t-1 border-border py-2 px-3 w-full">
            <input
                ref={fileInputRef}
                type="file" 
                accept="
                    .pdf,
                    .docx,.pptx,.xlsx,
                    .odt,.ods,.odp,
                    .epub,
                    .txt,.md,
                    .html,.htm,.xhtml,
                    .mhtml,.mht,
                    .csv,
                    .rtf,
                    .adoc,.asciidoc,.asc,
                    .tex,.latex,
                    .wiki,.wikitext,
                    .eml,.msg,
                    .boxnote,
                    .vtt
                "
                className="hidden"
            />

            <button
                type="button"
                aria-label="Upload document"
                onClick={handleClick}
                className="
                    flex items-center justify-center w-full p-2
                    border-1 border-border rounded-full cursor-pointer shadow-lg
                    bg-primary text-white
                    transition-colors hover:bg-primary-hover
                "
            >
                <MdOutlineFileUpload size={28} />
                <span className="font-semibold font-heading ml-2">Upload document</span>
            </button>
        </div>
    )
}