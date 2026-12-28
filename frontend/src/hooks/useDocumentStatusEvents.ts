import { useEffect, useRef } from "react";

import type { DocumentStatusEvent } from "../types/types";
import { DOCUMENT_STATUS_EVENTS_URL } from "../services/api";


export function useDocumentStatusEvents(
    onStatusChanged: (event: DocumentStatusEvent) => void,
    onConnectionOpened: () => void
) {

    const eventsUrl: string = DOCUMENT_STATUS_EVENTS_URL;

    // Keep the latest callbacks without repeatedly recreating the connection
    const callbacksRef = useRef({ onStatusChanged, onConnectionOpened });

    useEffect(() => {

        callbacksRef.current = {
            onStatusChanged,
            onConnectionOpened
        }
    }, [onStatusChanged, onConnectionOpened]);

    useEffect(() => {

        // Establish an SSE connection with the backend
        const eventSource = new EventSource(eventsUrl);

        // Handle incoming document status events
        const handleStatusChanged = (event: Event) => {

            try {

                const data = JSON.parse(
                    (event as MessageEvent<string>).data
                ) as DocumentStatusEvent;

                if(
                    typeof data.documentId !== "string" || 
                    !["PROCESSING", "READY", "FAILED"].includes(data.status)
                ) {
                    return;
                }

                callbacksRef.current.onStatusChanged(data);
                
            } catch(err) {
                console.error(
                    "Failed to process document status event:",
                    err
                );
            }
        }

        // Reconcile document data whenever the connection opens or reconnects
        eventSource.onopen = () => {
            callbacksRef.current.onConnectionOpened();
        };

        eventSource.addEventListener(
            "document-status",
            handleStatusChanged
        );

        return () => {
            eventSource.removeEventListener(
                "document-status",
                handleStatusChanged
            );

            eventSource.close();
        };
    }, [eventsUrl])
}