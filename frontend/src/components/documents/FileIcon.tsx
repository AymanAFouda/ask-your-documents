import type { IconType } from "react-icons";

import {
    FaFilePdf,
    FaFileWord,
    FaFilePowerpoint,
    FaFileLines,
    FaFileCode,
    FaFile
} from "react-icons/fa6";


interface FileIconProps {
    contentType: string | null;
}

interface FileIconConfig {
    IconComponent: IconType;
    color: string;
}


// EPUB icon artwork from VSCode Icons (MIT license).
function EpubFileIcon() {
    return (
        <svg
            viewBox="0 0 32 32"
            className="size-5 shrink-0"
            aria-hidden="true"
        >
            <path
                fill="#86b918"
                d="M16 24.8L7.2 16L16 7.2l2.93 2.93L13.07 16L16 18.93l8.8-8.8l-7.67-7.66a1.6 1.6 0 0 0-2.26 0l-12.4 12.4a1.6 1.6 0 0 0 0 2.26l12.4 12.4a1.6 1.6 0 0 0 2.26 0l12.4-12.4a1.6 1.6 0 0 0 0-2.26l-1.8-1.8z"
            />
        </svg>
    );
}


// Maps supported MIME types to their corresponding icons and colors.
const fileIconMap: Record<string, FileIconConfig> = {

    // PDF
    "application/pdf": {
        IconComponent: FaFilePdf,
        color: "text-red-500"
    },

    // Microsoft Word
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document": {
        IconComponent: FaFileWord,
        color: "text-blue-600"
    },

    // Microsoft PowerPoint
    "application/vnd.openxmlformats-officedocument.presentationml.presentation": {
        IconComponent: FaFilePowerpoint,
        color: "text-orange-500"
    },

    // OpenDocument Text
    "application/vnd.oasis.opendocument.text": {
        IconComponent: FaFileWord,
        color: "text-blue-600"
    },

    // Plain text
    "text/plain": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },

    // Markdown
    "text/markdown": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },
    "text/x-markdown": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },
    "application/markdown": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },

    // HTML
    "text/html": {
        IconComponent: FaFileCode,
        color: "text-orange-500"
    },

    // Rich Text Format
    "application/rtf": {
        IconComponent: FaFileWord,
        color: "text-blue-600"
    },
    "text/rtf": {
        IconComponent: FaFileWord,
        color: "text-blue-600"
    },
    "application/x-rtf": {
        IconComponent: FaFileWord,
        color: "text-blue-600"
    }
};


const fallbackIcon: FileIconConfig = {
    IconComponent: FaFile,
    color: "text-muted-foreground"
};


export default function FileIcon({ contentType }: FileIconProps) {

    // Normalize the MIME type by removing parameters and converting it to lowercase.
    const normalizedContentType = contentType
        ?.split(";")[0]
        .trim()
        .toLowerCase() ?? "";

    // Use the dedicated EPUB icon.
    if (normalizedContentType === "application/epub+zip") {
        return <EpubFileIcon />;
    }

    const { IconComponent, color } =
        fileIconMap[normalizedContentType] ?? fallbackIcon;

    return (
        <IconComponent
            size={20}
            className={`shrink-0 ${color}`}
            aria-hidden="true"
        />
    );
}