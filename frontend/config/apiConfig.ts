import { ApiDetail } from "@/interface/common/ApiDetail";

const contextPath = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";

export const API_CHAT: Record<string, ApiDetail> = {
    GET_USER_ROOMS: {
        path: `${contextPath}/chat/users/{userId}/rooms`,
        method: 'GET',
    },
    GET_ROOM_MESSAGES: {
        path: `${contextPath}/chat/rooms/{roomId}/messages`,
        method: 'GET',
    }
}
