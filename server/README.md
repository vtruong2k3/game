# Bầu Cua Online Backend

Mã nguồn backend cho dự án Bầu Cua Online, sử dụng kiến trúc Server-Authoritative để đảm bảo tính công bằng và chống gian lận.

## Công nghệ sử dụng

- **Framework**: NestJS v11
- **Database**: PostgreSQL 16 + Prisma ORM
- **Cache & Realtime**: Redis 7, Socket.io
- **Auth**: JWT, Bcrypt

## Yêu cầu hệ thống

- Node.js >= 20
- Docker & Docker Compose
- pnpm >= 10

## Cài đặt và Chạy

1. Khởi động các dịch vụ phụ thuộc (PostgreSQL, Redis):

```bash
docker-compose -f docker-compose.dev.yml up -d
```

2. Cài đặt thư viện:

```bash
pnpm install
```

3. Copy file biến môi trường và cấu hình:

```bash
cp .env.example .env
```

4. Áp dụng Database Migrations và Seed data (tạo Admin và Rooms):

```bash
npx prisma migrate dev
```

5. Khởi động server (chế độ development):

```bash
pnpm start:dev
```

Server sẽ chạy tại: `http://localhost:8000`
Tài liệu API (Swagger UI): `http://localhost:8000/docs`

## Luồng Game (Game Lifecycle)

Vòng lặp game được kiểm soát hoàn toàn bởi server (1 room = 1 loop độc lập):

1. **BETTING (15s)**: Người chơi gửi request đặt cược qua Socket.io. Server trừ tiền ngay lập tức (Atomic Debit).
2. **LOCKED (2s)**: Khóa cược, chuẩn bị tung xúc xắc.
3. **ROLLING (3s)**: Sinh kết quả bằng `crypto.randomInt` (chống đoán seed).
4. **RESULT (5s)**: Trả kết quả, thanh toán (Settlement) và cộng tiền cho người thắng.

## Testing

Dự án bao gồm các Unit Test cho Core Game Engine và Wallet Service:

```bash
pnpm test
```
