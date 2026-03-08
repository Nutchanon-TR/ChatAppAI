"use client";

import React, { useState, useEffect, useRef } from "react";
import { Layout, Menu, Input, Button, List, Avatar, Typography, Spin, message as antdMessage } from "antd";
import { SendOutlined, UserOutlined, TeamOutlined } from "@ant-design/icons";
import { chatService, Room, Message } from "@/services/chatService";
import { Client } from "@stomp/stompjs";

const { Header, Sider, Content } = Layout;
const { Title } = Typography;

export default function ChatPage() {
    const [rooms, setRooms] = useState<Room[]>([]);
    const [activeRoomId, setActiveRoomId] = useState<number | null>(null);
    const [messages, setMessages] = useState<Message[]>([]);
    const [inputText, setInputText] = useState("");
    const [loading, setLoading] = useState(false);

    const stompClientRef = useRef<Client | null>(null);
    const messagesEndRef = useRef<HTMLDivElement>(null);

    // Hardcoded for development. In reality, read from auth context.
    const currentUserId = 1;

    useEffect(() => {
        const fetchRooms = async () => {
            try {
                const data = await chatService.getUserRooms(currentUserId);
                setRooms(data);
                if (data.length > 0) {
                    setActiveRoomId(data[0].id);
                }
            } catch (error) {
                console.error("Failed to load rooms", error);
                // antdMessage.error("Failed to load rooms"); // Usually handled globally or quiet fail for now
            }
        };
        fetchRooms();

        // Setup STOMP WebSocket
        stompClientRef.current = chatService.createStompClient(
            () => {
                console.log("Connected to STOMP server");
                // We will subscribe after we know the activeRoomId (handled in the other useEffect)
            },
            (err) => {
                console.error("STOMP error", err);
            }
        );
        stompClientRef.current.activate();

        return () => {
            if (stompClientRef.current && stompClientRef.current.active) {
                stompClientRef.current.deactivate();
            }
        };
    }, []);

    useEffect(() => {
        if (!activeRoomId) return;

        const fetchHistory = async () => {
            setLoading(true);
            try {
                const history = await chatService.getRoomMessages(activeRoomId);
                setMessages(history);
                scrollToBottom();
            } catch (error) {
                console.error("Failed to fetch messages", error);
            } finally {
                setLoading(false);
            }
        };
        fetchHistory();

        let subscription: any = null;

        // Subscribe to STOMP topic - handle if connected, else rely on manual refresh for this simple version
        // A robust version would retry or subscribe inside onConnect.
        const subscribeToTopic = () => {
            if (stompClientRef.current && stompClientRef.current.connected) {
                subscription = stompClientRef.current.subscribe(
                    `/topic/room/${activeRoomId}`,
                    (messageOutput) => {
                        const newMsg: Message = JSON.parse(messageOutput.body);
                        setMessages((prev) => [...prev, newMsg]);
                        scrollToBottom();
                    }
                );
            } else {
                setTimeout(subscribeToTopic, 500); // Wait until connected
            }
        };

        subscribeToTopic();

        return () => {
            if (subscription) subscription.unsubscribe();
        };
    }, [activeRoomId]);

    const scrollToBottom = () => {
        setTimeout(() => {
            messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
        }, 100);
    };

    const handleSendMessage = () => {
        if (!inputText.trim() || !activeRoomId || !stompClientRef.current?.connected) return;

        const msgPayload = {
            roomId: activeRoomId,
            senderId: currentUserId,
            content: inputText,
        };

        stompClientRef.current.publish({
            destination: `/app/chat.sendMessage/${activeRoomId}`,
            body: JSON.stringify(msgPayload),
        });

        setInputText("");
    };

    const menuItems = rooms.map((room) => ({
        key: room.id.toString(),
        icon: room.isGroup ? <TeamOutlined /> : <UserOutlined />,
        label: room.name || `Room ${room.id}`,
    }));

    const activeRoom = rooms.find(r => r.id === activeRoomId);

    return (
        <Layout style={{ height: "100vh" }}>
            <Sider width={250} theme="light" style={{ borderRight: "1px solid #f0f0f0", overflow: 'auto', height: '100vh', position: 'fixed', left: 0, top: 0, bottom: 0 }}>
                <div style={{ padding: "16px", borderBottom: "1px solid #f0f0f0" }}>
                    <Title level={4} style={{ margin: 0 }}>Messages</Title>
                </div>
                <Menu
                    mode="inline"
                    selectedKeys={activeRoomId ? [activeRoomId.toString()] : []}
                    items={menuItems}
                    onClick={(e) => setActiveRoomId(Number(e.key))}
                    style={{ borderRight: 0 }}
                />
            </Sider>

            <Layout style={{ marginLeft: 250, height: "100vh" }}>
                <Header style={{ background: "#fff", padding: "0 24px", borderBottom: "1px solid #f0f0f0" }}>
                    <Title level={4} style={{ lineHeight: "64px", margin: 0 }}>
                        {activeRoom ? (activeRoom.name || `Chat ${activeRoom.id}`) : "Select a room"}
                    </Title>
                </Header>

                <Content style={{ padding: "24px", background: "#f5f5f5", display: "flex", flexDirection: "column", height: "calc(100vh - 64px)" }}>
                    <div style={{ flex: 1, overflowY: "auto", background: "#fff", padding: "16px", borderRadius: "8px", display: "flex", flexDirection: "column" }}>
                        {loading ? (
                            <div style={{ margin: "auto" }}><Spin /></div>
                        ) : (
                            <List
                                dataSource={messages}
                                renderItem={(item) => {
                                    const isMe = item.senderId === currentUserId;
                                    return (
                                        <List.Item style={{ borderBottom: "none", padding: "8px 0", display: "flex", justifyContent: isMe ? "flex-end" : "flex-start" }}>
                                            <div style={{
                                                maxWidth: "70%",
                                                display: "flex",
                                                flexDirection: isMe ? "row-reverse" : "row",
                                                alignItems: "flex-end",
                                                gap: "8px"
                                            }}>
                                                <Avatar style={{ backgroundColor: isMe ? '#1890ff' : '#87d068' }} icon={<UserOutlined />} />
                                                <div style={{
                                                    background: isMe ? "#1890ff" : "#f0f0f0",
                                                    color: isMe ? "#fff" : "#000",
                                                    padding: "10px 14px",
                                                    borderRadius: "12px",
                                                    borderBottomRightRadius: isMe ? "0" : "12px",
                                                    borderBottomLeftRadius: !isMe ? "0" : "12px",
                                                }}>
                                                    {!isMe && <div style={{ fontSize: "12px", fontWeight: "bold", marginBottom: "4px" }}>{item.senderName || `User ${item.senderId}`}</div>}
                                                    <div style={{ wordBreak: 'break-word', whiteSpace: 'pre-wrap' }}>{item.content}</div>
                                                </div>
                                            </div>
                                        </List.Item>
                                    );
                                }}
                            />
                        )}
                        <div ref={messagesEndRef} style={{ height: 1 }} />
                    </div>

                    <div style={{ marginTop: "16px", display: "flex", gap: "8px" }}>
                        <Input
                            size="large"
                            placeholder="Type a message..."
                            value={inputText}
                            onChange={(e) => setInputText(e.target.value)}
                            onPressEnter={handleSendMessage}
                            disabled={!activeRoomId}
                        />
                        <Button
                            size="large"
                            type="primary"
                            icon={<SendOutlined />}
                            onClick={handleSendMessage}
                            disabled={!activeRoomId || !inputText.trim()}
                        >
                            Send
                        </Button>
                    </div>
                </Content>
            </Layout>
        </Layout>
    );
}
