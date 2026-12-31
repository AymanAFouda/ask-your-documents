import { useState, useId } from "react";

import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import remarkBreaks from "remark-breaks";

import { FaChevronDown } from "react-icons/fa6";

import type { SourceReference, SourceReferenceMetadata } from "../../types/types";


interface SourceAccordionItemProps {
    source: SourceReference;
}

export default function SourceAccordionItem({ source }: SourceAccordionItemProps ) {
    const [isOpen, setIsOpen] = useState(false);

    const sourceMetadata: SourceReferenceMetadata = source.metadata;

    const contentId = useId();
    const headingId = useId();

    const hasPages = sourceMetadata.pageNumbers && sourceMetadata.pageNumbers.length > 0;

    return(
        <li>
            {/* Accordion header */}
            <button
                type="button"
                aria-expanded={isOpen}
                aria-controls={contentId}
                onClick={() => setIsOpen((current) => !current)}
                className="
                    flex w-full items-start gap-3 px-2 py-2.5 text-left
                    transition-colors duration-200
                    hover:bg-surface-hover/50
                    focus-visible:outline-none focus-visible:ring-2
                    focus-visible:ring-inset focus-visible:ring-primary
                "
            >
                {/* Source number */}
                <span
                    className="
                        flex h-[40px] min-w-[40px] shrink-0 items-center justify-center
                        rounded-lg bg-surface-muted px-2 tracking-wider
                        text-sm font-bold text-primary
                    "
                >
                    §{sourceMetadata.sourceNumber}
                </span>

                {/* File information */}
                <span className="min-w-0 flex-1">
                    <span className="block break-words text-sm font-semibold">
                        {sourceMetadata.fileName}
                    </span>

                    {hasPages && (
                        <span className="mt-1 block text-xs">
                            Page{sourceMetadata.pageNumbers.length > 1 ? "s" : ""}{" "}
                            {sourceMetadata.pageNumbers.join(", ")}
                        </span>
                    )}
                </span>

                {/* Chevron */}
                <FaChevronDown
                    size={14}
                    aria-hidden="true"
                    className={`
                        shrink-0 text-muted-foreground mt-[13px]
                        transition-transform duration-200
                        ${isOpen ? "rotate-180" : ""}
                    `}
                />
            </button>

            {/* Accordion content */}
            <section
                id={contentId}
                aria-labelledby={headingId}
                hidden={!isOpen}
                className="border-t border-border bg-surface-muted/40"
            >
                <div className="px-4 py-4 sm:px-5">
                    <div
                        className="
                            prose max-w-none font-primary
                            text-black
                            prose-headings:font-heading
                            prose-headings:text-foreground
                            prose-a:text-primary
                            prose-blockquote:border-border
                            prose-blockquote:text-muted-foreground
                        "
                    >
                        <ReactMarkdown remarkPlugins={[remarkGfm, remarkBreaks]}>
                            {source.content}
                        </ReactMarkdown>
                    </div>
                </div>
            </section>
        </li>
    )
}