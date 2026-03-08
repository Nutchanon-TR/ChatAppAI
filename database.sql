-- 1. สร้างตาราง users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY, -- ใช้ BIGSERIAL แทน BIGINT AUTO_INCREMENT
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. สร้างตาราง rooms
CREATE TABLE rooms (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100),
    is_group BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 3. สร้างตาราง room_members
CREATE TABLE room_members (
    room_id BIGINT REFERENCES rooms(id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    joined_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (room_id, user_id)
);

-- 4. สร้างตาราง messages
CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,
    room_id BIGINT NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    sender_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 5. สร้าง Indexes
CREATE INDEX idx_messages_room_id ON messages(room_id);
CREATE INDEX idx_messages_created_at ON messages(created_at);
CREATE INDEX idx_room_members_user_id ON room_members(user_id);

-- 6. Insert ข้อมูล (ใช้คำสั่งเดิมของคุณได้เลย แต่เปลี่ยนชื่อ Sequence นิดหน่อย)
INSERT INTO users (id, username, email, password_hash) VALUES 
(1, 'alice', 'alice@example.com', 'fake_hash_1'),
(2, 'bob', 'bob@example.com', 'fake_hash_2'),
(3, 'charlie', 'charlie@example.com', 'fake_hash_3')
ON CONFLICT (id) DO NOTHING;

INSERT INTO rooms (id, name, is_group) VALUES 
(1, 'Alice & Bob', false),
(2, 'Project Team', true)
ON CONFLICT (id) DO NOTHING;

INSERT INTO room_members (room_id, user_id) VALUES 
(1, 1), (1, 2), (2, 1), (2, 2), (2, 3)
ON CONFLICT (room_id, user_id) DO NOTHING;

INSERT INTO messages (id, room_id, sender_id, content) VALUES 
(1, 1, 1, 'Hello Bob!'),
(2, 1, 2, 'Hi Alice, how are you?'),
(3, 2, 3, 'Welcome to the team everyone!')
ON CONFLICT (id) DO NOTHING;

-- 7. อัปเดต Sequence (เพื่อให้เวลาเรา Insert ข้อมูลใหม่ผ่าน App แล้ว ID ไม่ชน)
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('rooms_id_seq', (SELECT MAX(id) FROM rooms));
SELECT setval('messages_id_seq', (SELECT MAX(id) FROM messages));