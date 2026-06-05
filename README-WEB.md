# MindLift Web (React + Spring Boot)

不含瑜伽姿态识别的 Web 版重写。原 Android 项目保留在 `app/` 目录。

## 项目结构

```
backend/     Spring Boot 3 + H2 + JWT
frontend/    React 18 + Vite + TypeScript
```

## 功能

- 用户注册 / 登录（JWT）
- 首页导航
- 日记：语音或文字输入，情绪分析（OpenAI 可选，无 Key 时用简单规则）
- 音乐：曲风列表、歌曲播放
- 地图：附近健身房（Google Places 可选，无 Key 时用演示数据）、评论
- 情绪趋势：历史记录、统计、明日情绪预测
- AI 陪伴对话：支持性聊天（OpenAI，无 Key 时用简单回复）
- **RabbitMQ**：日记/聊天写入情绪后异步投递消息，消费者同步更新用户当前情绪

## 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+

## 启动 RabbitMQ（开发环境）

后端默认启用 RabbitMQ。先用 Docker 启动 broker：

```bash
cd backend
docker compose up -d
```

管理界面：http://localhost:15672（`guest` / `guest`）

若暂时不用 RabbitMQ，可在 `application-dev.yml` 中设置 `mindlift.rabbitmq.enabled: false`，将改为进程内同步处理情绪。

## 启动后端

```bash
cd backend
mvn spring-boot:run
```

API 地址：`http://localhost:8080`

可选环境变量：

```bash
set OPENAI_API_KEY=sk-...
set GOOGLE_MAPS_API_KEY=AIza...
```

H2 控制台：`http://localhost:8080/h2-console`（JDBC URL: `jdbc:h2:file:./data/mindlift`）

## 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开：`http://localhost:5173`

开发模式下 Vite 会把 `/api` 代理到 `8080`。

## 演示账号

首次启动会自动创建：

- 用户名：`demo`
- 密码：`demo123`

并预置 4 个曲风与示例歌曲（SoundHelix 免费 MP3）。

## API 概览

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/signup` | 注册 |
| POST | `/api/auth/login` | 登录 |
| GET | `/api/auth/me` | 当前用户（需 Bearer Token） |
| POST | `/api/diary` | 追加日记 `{ "text": "..." }` |
| GET | `/api/diary?date=2026-05-17` | 按日期查日记 |
| GET | `/api/music/genres` | 曲风列表 |
| GET | `/api/music/genres/{id}/songs` | 歌曲列表 |
| GET | `/api/places/nearby?lat=&lng=` | 附近健身房 |
| POST | `/api/places/reviews` | 提交评论 |
| GET | `/api/mood/trend?days=30` | 情绪历史与统计 |
| GET | `/api/mood/predict` | 预测明日情绪 |
| GET | `/api/chat/history` | 聊天记录 |
| POST | `/api/chat` | 发送消息 `{ "message": "..." }` |

## Spring Boot 扩展（面试向）

后端在基础分层之外补充了常见考点，便于对照学习：

| 能力 | 位置 / 用法 |
|------|-------------|
| 多环境 Profile | `application-dev.yml`（默认）、`application-prod.yml`；启动 prod：`mvn spring-boot:run -Dspring-boot.run.profiles=prod` |
| `@ConfigurationProperties` | `MindliftProperties` 绑定 `mindlift.*` |
| `@ConditionalOnProperty` | `DemoFeaturesConfig`、`MoodMaintenanceScheduler` |
| AOP 日志 | `LoggingAspect` 环绕 Controller/Service |
| 缓存 `@Cacheable` | `MusicService.listGenres()` / `getSong()`，Caffeine |
| `@Scheduled` | 每日清理过期情绪记录、每小时刷新音乐缓存 |
| `ApplicationReadyEvent` | `ApplicationStartupListener` |
| Actuator | `GET /actuator/health`、`/actuator/info`（无需登录） |
| Flyway | `prod` 环境启用，`db/migration/V1__init_schema.sql` |
| WebClient | `OpenAiClient`、`PlacesService` 外部 HTTP |
| RabbitMQ | Topic 交换机 `mindlift.events`，队列 `mindlift.mood.recorded`，见 `messaging/*` |
| 测试 | `mvn test`：`@SpringBootTest`、`@WebMvcTest`、`JwtServiceTest`（测试关闭 Rabbit 自动配置） |

密钥请用环境变量，勿提交到仓库：

```bash
set OPENAI_API_KEY=sk-...
set GOOGLE_MAPS_API_KEY=AIza...
set MINDLIFT_JWT_SECRET=your-production-secret-at-least-32-chars
```

## 学习建议

1. 从 `backend/.../controller` 看 REST 接口
2. 从 `frontend/src/api/client.ts` 看前端如何调 API
3. 从 `frontend/src/pages` 对照原 Android 各 Screen
4. 从 `backend/.../config`、`aspect`、`scheduler` 看 Spring Boot 进阶特性
