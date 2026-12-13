interface UserChatMessage {
    message: string;
    key: number;
}

export default function UserChatMessage({ message, key }: UserChatMessage) {
    return(
        <div 
            key={key} 
            className="
                mb-6 w-fit max-w-xl bg-user-message 
                rounded-2xl py-2 px-4 ml-auto
            "
        >
            <span>{message}</span>
        </div>
    )
}