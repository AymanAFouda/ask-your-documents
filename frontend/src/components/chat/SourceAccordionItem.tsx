import { useState, useId } from "react";

import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";

import { FaChevronDown } from "react-icons/fa6";

import type { SourceReference } from "../../types/types";


// Temporary content until the backend provides the actual source content.
const placeholderSourceContent = `
### Daily Scrum

The purpose of the Daily Scrum is to inspect progress toward the Sprint Goal and adapt the Sprint Backlog as necessary, adjusting the upcoming planned work.

The Daily Scrum is a 15-minute event for the Developers of the Scrum Team. To reduce complexity, it is held at the same time and place every working day of the Sprint. If the Product Owner or Scrum Master are actively working on items in the Sprint Backlog, they participate as Developers.

The Developers can select whatever structure and techniques they want, as long as their Daily Scrum focuses on progress toward the Sprint Goal and produces an actionable plan for the next day of work. This creates focus and improves self-management.

Daily Scrums improve communications, identify impediments, promote quick decision-making, and consequently eliminate the need for other meetings.

The Daily Scrum is not the only time Developers are allowed to adjust their plan. They often meet throughout the day for more detailed discussions about adapting or re-planning the rest of the Sprint's work.
`;


interface SourceAccordionItemProps {
    source: SourceReference;
}

export default function SourceAccordionItem({ source }: SourceAccordionItemProps ) {
    const [isOpen, setIsOpen] = useState(false);

    const contentId = useId();
    const headingId = useId();

    const hasPages = source.pageNumbers && source.pageNumbers.length > 0;

    return(
        <li>
            {/* Accordion header */}
            <button
                type="button"
                aria-expanded={isOpen}
                aria-controls={contentId}
                onClick={() => setIsOpen((current) => !current)}
                className="
                    flex w-full items-start gap-3 px-4 py-3.5 text-left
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
                        rounded-lg bg-surface-muted px-2
                        text-sm font-bold text-primary
                    "
                >
                    §{source.sourceNumber}
                </span>

                {/* File information */}
                <span className="min-w-0 flex-1">
                    <span className="block break-words text-sm font-semibold text-foreground">
                        {source.fileName}
                    </span>

                    {hasPages && (
                        <span className="mt-1 block text-xs text-muted-foreground">
                            Page{source.pageNumbers.length > 1 ? "s" : ""}{" "}
                            {source.pageNumbers.join(", ")}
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
                    <h4
                        id={headingId}
                        className="
                            mb-3 text-xs font-semibold uppercase
                            tracking-wider text-muted-foreground
                        "
                    >
                        Extracted content
                    </h4>

                    <div
                        className="
                            prose prose-sm max-w-none font-primary
                            text-foreground
                            prose-headings:font-heading
                            prose-headings:text-foreground
                            prose-p:text-foreground
                            prose-strong:text-foreground
                            prose-li:text-foreground
                            prose-a:text-primary
                            prose-blockquote:border-border
                            prose-blockquote:text-muted-foreground
                        "
                    >
                        <ReactMarkdown remarkPlugins={[remarkGfm]}>
                            {placeholderSourceContent}
                        </ReactMarkdown>
                    </div>
                </div>
            </section>
        </li>
    )
}