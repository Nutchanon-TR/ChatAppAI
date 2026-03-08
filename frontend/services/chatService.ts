import api from '@/utils/axiosInstance';
import { API_CHAT } from '@/config/apiConfig';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export interface Room {
    id: number;
    name: string;
    isGroup: boolean;
    createdAt: string;
}

export interface Message {
    id: number;
    roomId: number;
    senderId: number;
    senderName: string;
    content: string;
    createdAt: string;
}

export const chatService = {
    getUserRooms: async (userId: number): Promise<Room[]> => {
        const apiDetail = API_CHAT.GET_USER_ROOMS;
        const url = apiDetail.path.replace('{userId}', userId.toString());
        const response = await api.request({
            url,
            method: apiDetail.method,
        });
        return response.data;
    },

    getRoomMessages: async (roomId: number): Promise<Message[]> => {
        const apiDetail = API_CHAT.GET_ROOM_MESSAGES;
        const url = apiDetail.path.replace('{roomId}', roomId.toString());
        const response = await api.request({
            url,
            method: apiDetail.method,
        });
        return response.data;
    },

    createStompClient: (onConnect: () => void, onError: (err: any) => void) => {
        const wsUrl = process.env.NEXT_PUBLIC_API_URL?.replace('/api/v1', '/ws-chat') || 'http://localhost:8080/ws-chat';

        const client = new Client({
            // We use SockJS via factory
            webSocketFactory: () => new SockJS(wsUrl),
            onConnect: onConnect,
            onStompError: onError,
            debug: (str) => {
                // console.log(str); // Uncomment for debugging WebSocket
            },
        });

        return client;
    }
};
