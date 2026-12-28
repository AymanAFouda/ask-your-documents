export default function DocumentItem() {
    return (
        <div
            id="information-popover"
            role="dialog"
            aria-modal="true"
            aria-labelledby="information-popover-title"

            className="
                relative z-10 w-[80vw] max-w-3xl h-[80vh]
                bg-surface text-foreground
                overflow-y-auto custom-scrollbar
                shadow-[0_4px_40px_rgba(0,0,0,0.3)]
            "
        >
            <div className="space-y-7 p-6 font-primary text-foreground md:p-8">

                {/* Title and Introduction */}
                <section className="space-y-3 border-b border-border pb-5">
                    <h2
                        id="information-popover-title"
                        className="font-heading text-2xl font-bold text-primary"
                    >
                        About Ask Your Documents
                    </h2>

                    <p className="text-sm leading-relaxed text-muted-foreground">
                        Upload documents, ask questions about their contents, and get
                        AI-generated answers with source references.
                    </p>
                </section>

                {/* What is RAG? */}
                <section className="space-y-2">
                    <h3 className="font-heading text-lg font-semibold">
                        What is RAG?
                    </h3>

                    <p className="text-sm leading-relaxed text-muted-foreground">
                        <strong className="font-semibold text-foreground">
                            Retrieval-Augmented Generation (RAG)
                        </strong>{" "}
                        combines document search with AI. The application first retrieves
                        relevant passages from your uploaded documents, then uses them as
                        context to generate an answer.
                    </p>
                </section>

                {/* What can you do? */}
                <section className="space-y-2">
                    <h3 className="font-heading text-lg font-semibold">
                        What can you do?
                    </h3>

                    <ul className="list-disc space-y-2 pl-5 text-sm leading-relaxed marker:text-primary">
                        <li>Upload and manage documents.</li>
                        <li>Ask questions and follow-up questions.</li>
                        <li>
                            Find relevant information without manually searching through
                            documents.
                        </li>
                        <li>
                            View source references and page numbers when available.
                        </li>
                    </ul>
                </section>

                {/* Supported Documents */}
                <section className="space-y-4">
                    <h3 className="font-heading text-lg font-semibold">
                        Supported Documents
                    </h3>

                    <p className="text-sm leading-relaxed text-muted-foreground">
                        You can upload documents in the following formats:
                    </p>

                    <dl className="divide-y divide-border text-sm">
                        <div className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
                            <dt className="font-semibold sm:w-40 sm:shrink-0">
                                Documents
                            </dt>
                            <dd className="leading-relaxed text-muted-foreground">
                                PDF, DOCX
                            </dd>
                        </div>

                        <div className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
                            <dt className="font-semibold sm:w-40 sm:shrink-0">
                                Plain Text
                            </dt>
                            <dd className="leading-relaxed text-muted-foreground">
                                TXT, MD
                            </dd>
                        </div>

                        <div className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
                            <dt className="font-semibold sm:w-40 sm:shrink-0">
                                Web Documents
                            </dt>
                            <dd className="leading-relaxed text-muted-foreground">
                                HTML, HTM
                            </dd>
                        </div>

                        <div className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
                            <dt className="font-semibold sm:w-40 sm:shrink-0">
                                Presentations
                            </dt>
                            <dd className="leading-relaxed text-muted-foreground">
                                PPTX
                            </dd>
                        </div>

                        <div className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
                            <dt className="font-semibold sm:w-40 sm:shrink-0">
                                OpenDocument
                            </dt>
                            <dd className="leading-relaxed text-muted-foreground">
                                ODT
                            </dd>
                        </div>

                        <div className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
                            <dt className="font-semibold sm:w-40 sm:shrink-0">
                                Rich Text
                            </dt>
                            <dd className="leading-relaxed text-muted-foreground">
                                RTF
                            </dd>
                        </div>

                        <div className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
                            <dt className="font-semibold sm:w-40 sm:shrink-0">
                                E-books
                            </dt>
                            <dd className="leading-relaxed text-muted-foreground">
                                EPUB
                            </dd>
                        </div>
                    </dl>

                    <p className="border-t border-border pt-4 text-sm text-muted-foreground">
                        <span className="font-semibold text-foreground">
                            Maximum file size:
                        </span>{" "}
                        100 MB per file.
                    </p>
                </section>

                {/* Limitations */}
                <section className="space-y-3">
                    <h3 className="font-heading text-lg font-semibold">
                        Limitations
                    </h3>

                    <ul className="list-disc space-y-3 pl-5 text-sm leading-relaxed marker:text-primary">
                        <li>
                            <strong className="font-semibold text-foreground">
                                Retrieval isn't perfect:
                            </strong>{" "}
                            Relevant information may be missed or irrelevant passages may
                            be retrieved.
                        </li>

                        <li>
                            <strong className="font-semibold text-foreground">
                                AI can make mistakes:
                            </strong>{" "}
                            The model may misunderstand, misinterpret, or generate
                            information not supported by the retrieved content.
                        </li>

                        <li>
                            <strong className="font-semibold text-foreground">
                                Context is limited:
                            </strong>{" "}
                            The model can only process a limited amount of information at
                            a time, so some relevant content may be left out.
                        </li>

                        <li>
                            <strong className="font-semibold text-foreground">
                                Source quality matters:
                            </strong>{" "}
                            Incomplete, outdated, or conflicting documents can lead to
                            incomplete or unreliable answers.
                        </li>

                        <li>
                            <strong className="font-semibold text-foreground">
                                Knowledge is limited to your documents:
                            </strong>{" "}
                            The application may not answer questions reliably when the
                            necessary information isn't available in your uploaded
                            documents.
                        </li>
                    </ul>
                </section>

                {/* Tip */}
                <div className="rounded-xl border border-primary-soft bg-surface-muted p-4">
                    <p className="text-sm leading-relaxed">
                        <strong className="font-semibold text-primary">Tip:</strong>{" "}
                        Ask clear questions and check the cited sources to verify
                        important information.
                    </p>
                </div>
            </div>
                
        </div>
    )
}