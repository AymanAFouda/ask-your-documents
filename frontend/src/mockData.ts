import type { UserMessage, ChatResponse } from "./types/types";

export const mockMessages: (UserMessage | ChatResponse)[] = [
    // User message
    "What is the role of a Scrum Master?",

    // AI response
    {
        content: `The **Scrum Master** is accountable for establishing Scrum as defined in the Scrum Guide. They help the Scrum Team understand Scrum theory and practice.

Their main responsibility is to help the team become more effective while ensuring that Scrum is understood and properly implemented. [§1]`,
        sources: [
            {
                sourceNumber: 1,
                documentId: "doc-001",
                fileName: "Scrum Guide 2020.pdf",
                chunkIndex: 4,
                pageNumbers: [7]
            }
        ]
    },

    // User message
    "What are some of their day-to-day responsibilities?",

    // AI response
    {
        content: `The Scrum Master serves the Scrum Team in several ways:

- **Coaching:** Helps team members become more effective and self-managing.
- **Removing impediments:** Helps the team overcome obstacles that prevent progress.
- **Facilitating events:** Ensures Scrum events take place effectively and remain productive.
- **Supporting the Product Owner:** Helps with effective Product Backlog management.

These responsibilities help the Scrum Team maintain its focus and improve its effectiveness. [§1, §2]`,
        sources: [
            {
                sourceNumber: 1,
                documentId: "doc-001",
                fileName: "Scrum Guide 2020.pdf",
                chunkIndex: 8,
                pageNumbers: [8]
            },
            {
                sourceNumber: 2,
                documentId: "doc-002",
                fileName: "Agile Team Handbook.pdf",
                chunkIndex: 15,
                pageNumbers: [23, 24]
            }
        ]
    },

    // User message
    "How does the Scrum Team continuously improve its performance?",

    // AI response
    {
        content: `The team uses the **Sprint Retrospective** to inspect its work and identify improvements for the next Sprint.

During this event, the team examines:

1. Individuals and interactions.
2. Processes and tools.
3. The Definition of Done.
4. Assumptions that caused the team to move away from its goals.

The purpose is to identify the most useful changes that will improve the team's quality and effectiveness. [§1]`,
        sources: [
            {
                sourceNumber: 1,
                documentId: "doc-001",
                fileName: "Scrum Guide 2020.pdf",
                chunkIndex: 21,
                pageNumbers: [11]
            }
        ]
    },

    // User message
    "Does the team have to implement all the improvements in the next Sprint?",

    // AI response
    {
        content: `Not necessarily. The Scrum Team identifies the most impactful improvements and addresses them as soon as possible.

The most important improvements may even be added to the next Sprint Backlog. [§1, §2]`,
        sources: [
            {
                sourceNumber: 1,
                documentId: "doc-001",
                fileName: "Scrum Guide 2020.pdf",
                chunkIndex: 22,
                pageNumbers: [11]
            },
            {
                sourceNumber: 2,
                documentId: "doc-002",
                fileName: "Agile Team Handbook.pdf",
                chunkIndex: 27,
                pageNumbers: [38]
            }
        ]
    },

    // User message
    "Can you summarize the most important points?",

    // AI response
    {
        content: `Here are the key takeaways:

- The Scrum Master helps establish and maintain Scrum.
- They support the Scrum Team in becoming more effective.
- They help remove impediments and facilitate Scrum events.
- Continuous improvement is encouraged through Sprint Retrospectives.

Ultimately, the Scrum Master helps the team create an environment where Scrum can be practiced effectively. [§1, §2]`,
        sources: [
            {
                sourceNumber: 1,
                documentId: "doc-001",
                fileName: "Scrum Guide 2020.pdf",
                chunkIndex: 8,
                pageNumbers: [8]
            },
            {
                sourceNumber: 2,
                documentId: "doc-002",
                fileName: "Agile Team Handbook.pdf",
                chunkIndex: 27,
                pageNumbers: [38]
            }
        ]
    },

    // User message
    "Can you summarize the most important points?",

    // AI response
    {
        content: `Here are the key takeaways:

- The Scrum Master helps establish and maintain Scrum.
- They support the Scrum Team in becoming more effective.
- They help remove impediments and facilitate Scrum events.
- Continuous improvement is encouraged through Sprint Retrospectives.

Ultimately, the Scrum Master helps the team create an environment where Scrum can be practiced effectively. [§1, §2]`,
        sources: [
            {
                sourceNumber: 1,
                documentId: "doc-001",
                fileName: "Scrum Guide 2020.pdf",
                chunkIndex: 8,
                pageNumbers: [8]
            },
            {
                sourceNumber: 2,
                documentId: "doc-002",
                fileName: "Agile Team Handbook.pdf",
                chunkIndex: 27,
                pageNumbers: [38]
            }
        ]
    }
]