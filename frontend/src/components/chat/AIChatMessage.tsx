import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import remarkBreaks from "remark-breaks";

import SourceAccordionItem from "./SourceAccordionItem";

import type { ChatMessage } from "../../types/types";


interface AIChatMessageProps {
    message: ChatMessage;
}

export default function AIChatMessage({ message}: AIChatMessageProps) {

    const sources = message.sources ?? [];
    const headingId = `sources-heading-${message.id}`;

    return(
        <div className="pr-6 mb-5">
            {/* Assisstant response */}
            <div
                className="
                    prose max-w-none font-primary text-black

                    prose-p:text-black
                    prose-li:text-black
                    prose-li:marker:text-foreground
                    prose-ul:text-black
                    prose-ol:text-black
                    prose-blockquote:text-black
                    prose-td:text-black
                    prose-strong:text-black

                    prose-headings:font-heading
                    prose-headings:text-foreground

                    prose-a:text-primary

                    prose-blockquote:border-primary-soft

                    prose-th:text-foreground
                    prose-hr:border-border

                    prose-code:text-foreground
                    prose-code:bg-surface-muted
                "
            >
                <ReactMarkdown remarkPlugins={[remarkGfm, remarkBreaks]}>
                    {message.content}
                </ReactMarkdown>
            </div>

            {/* Sources */}
            {sources.length > 0 && (
                <section aria-labelledby={headingId} className="mt-5">
                    <h3
                        id={headingId}
                        className="font-heading text-md font-bold text-black"
                    >
                        Sources
                    </h3>
                    
                    <ul
                        className="
                            overflow-hidden
                            bg-surface divide-y divide-border mt-1
                        "
                    >
                        {sources.map((source) => (
                            <SourceAccordionItem
                                key={`${source.metadata.sourceNumber}-${source.metadata.fileName}`}
                                source={source}
                            />
                        ))}
                    </ul>
                </section>
            )}
            
        </div>
    )
}