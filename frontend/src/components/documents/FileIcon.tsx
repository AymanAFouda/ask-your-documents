import type { IconType } from "react-icons"

import {
    FaFilePdf,
    FaFileWord,
    FaFilePowerpoint,
    FaFileExcel,
    FaBookOpen,
    FaFileLines,
    FaFileCode,
    FaEnvelope,
    FaFile
} from "react-icons/fa6";


interface FileIconProps {
    contentType: string | null;
};

interface FileIconConfig {
    IconComponent: IconType;
    color: string;
};

// Maps MIME types to their corresponding Font Awesome icons and colors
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
    "application/vnd.openxmlformats-officedocument.presentationml.template": {
        IconComponent: FaFilePowerpoint,
        color: "text-orange-500"
    },
    "application/vnd.openxmlformats-officedocument.presentationml.slideshow": {
        IconComponent: FaFilePowerpoint,
        color: "text-orange-500"
    },

    // Microsoft Excel
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": {
        IconComponent: FaFileExcel,
        color: "text-green-600"
    },

    // OpenDocument Text
    "application/vnd.oasis.opendocument.text": {
        IconComponent: FaFileWord,
        color: "text-blue-600"
    },
    "application/vnd.oasis.opendocument.text-template": {
        IconComponent: FaFileWord,
        color: "text-blue-600"
    },

    // OpenDocument Spreadsheet
    "application/vnd.oasis.opendocument.spreadsheet": {
        IconComponent: FaFileExcel,
        color: "text-green-600"
    },
    "application/vnd.oasis.opendocument.spreadsheet-template": {
        IconComponent: FaFileExcel,
        color: "text-green-600"
    },

    // OpenDocument Presentation
    "application/vnd.oasis.opendocument.presentation": {
        IconComponent: FaFilePowerpoint,
        color: "text-orange-500"
    },
    "application/vnd.oasis.opendocument.presentation-template": {
        IconComponent: FaFilePowerpoint,
        color: "text-orange-500"
    },

    // EPUB
    "application/epub+zip": {
        IconComponent: FaBookOpen,
        color: "text-purple-600"
    },

    // Plain text and Markdown
    "text/plain": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },
    "text/markdown": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },
    "text/x-markdown": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },

    // HTML, XHTML and MHTML
    "text/html": {
        IconComponent: FaFileCode,
        color: "text-orange-500"
    },
    "application/xhtml+xml": {
        IconComponent: FaFileCode,
        color: "text-orange-500"
    },
    "application/x-mimearchive": {
        IconComponent: FaFileCode,
        color: "text-orange-500"
    },
    "multipart/related": {
        IconComponent: FaFileCode,
        color: "text-orange-500"
    },

    // CSV
    "text/csv": {
        IconComponent: FaFileExcel,
        color: "text-green-600"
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
    },

    // AsciiDoc
    "text/asciidoc": {
        IconComponent: FaFileCode,
        color: "text-gray-600"
    },

    // LaTeX
    "text/x-tex": {
        IconComponent: FaFileCode,
        color: "text-teal-600"
    },
    "application/x-tex": {
        IconComponent: FaFileCode,
        color: "text-teal-600"
    },
    "text/x-latex": {
        IconComponent: FaFileCode,
        color: "text-teal-600"
    },

    // Wiki and XML-based documents
    "application/xml": {
        IconComponent: FaFileCode,
        color: "text-gray-600"
    },

    // Emails
    "message/rfc822": {
        IconComponent: FaEnvelope,
        color: "text-blue-500"
    },
    "application/vnd.ms-outlook": {
        IconComponent: FaEnvelope,
        color: "text-blue-500"
    },

    // Box Notes
    "application/vnd.box.boxnote": {
        IconComponent: FaFileLines,
        color: "text-blue-500"
    },

    // WebVTT subtitles and transcripts
    "text/vtt": {
        IconComponent: FaFileLines,
        color: "text-gray-500"
    },

    "fallback": {
        IconComponent: FaFile,
        color: "text-muted-foreground"
    }
};

export default function FileIcon({ contentType }: FileIconProps ) {

    // Normalize the MIME type by removing parameters and converting it to lowercase.
    const normalizedContentType = contentType
        ?.split(";")[0]
        .trim()
        .toLowerCase() ?? "";

    const { IconComponent, color } =
        fileIconMap[normalizedContentType] ?? fileIconMap["fallback"];
    
    return(
        <IconComponent size={20} className={`shrink-0 ${color}`} aria-hidden="true" />
    )
}