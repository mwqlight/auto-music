# Auto Music

一个使用 Spring Boot 和 Vue 3 实现的音乐管理系统，支持音乐上传、播放、暂停、停止、音量调整、进度调整、歌词显示等功能，还支持 AI 根据文本生成各种音频和音乐。

## 技术栈

### 后端
- Spring Boot 3.2.0
- MyBatis Plus 3.5.5
- MySQL 8.0
- Redis 6.0

### 前端
- Vue 3.4.0
- Element Plus 2.4.0
- Vite 5.0.0
- Axios 1.6.0

## 核心功能

1. **音乐上传**：用户可以上传本地音乐文件到系统中
2. **音乐播放**：用户可以在系统中播放上传的音乐文件
3. **音乐暂停**：用户可以在播放过程中暂停音乐
4. **音乐停止**：用户可以在播放过程中停止音乐
5. **音量调整**：用户可以调整播放音乐的音量
6. **进度调整**：用户可以调整播放音乐的进度
7. **歌词显示**：用户可以在播放音乐的同时查看歌词
8. **AI 音乐生成**：用户可以根据文本描述生成对应的音乐
9. **音乐收藏**：用户可以收藏自己喜欢的音乐
10. **音乐搜索**：用户可以根据音乐名称、歌手、专辑等进行搜索
11. **播放列表**：用户可以创建自己的音乐播放列表

## 音乐来源

1. **本地音乐**：用户可以上传本地音乐文件到系统中
2. **网络音乐**：用户可以从网络上搜索并播放音乐
3. **AI 生成音乐**：用户可以根据文本描述生成对应的音乐

## 环境配置

### 数据库
- MySQL 端口：3306
- 数据库名：music
- 用户名：root
- 密码：root

### Redis
- 端口：6379
- 密码：无

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd auto-music
```

### 2. 初始化数据库

执行 `init.sql` 脚本创建数据库和表：

```bash
mysql -u root -p < init.sql
```

### 3. 启动后端服务

```bash
cd auto-music-backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 4. 启动前端服务

```bash
cd auto-music-frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

### 5. 访问应用

打开浏览器访问 `http://localhost:5173`

## 项目结构

```
auto-music/
├── auto-music-backend/          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/automusic/
│   │   │   │   ├── controller/   # 控制器
│   │   │   │   ├── entity/       # 实体类
│   │   │   │   ├── mapper/       # Mapper 接口
│   │   │   │   ├── service/      # 服务层
│   │   │   │   └── AutoMusicBackendApplication.java  # 启动类
│   │   │   └── resources/
│   │   │       ├── application.yml  # 配置文件
│   │   │       └── mapper/          # MyBatis 映射文件
│   └── pom.xml
├── auto-music-frontend/         # 前端项目
│   ├── src/
│   │   ├── components/          # 组件
│   │   ├── views/               # 页面
│   │   ├── router/              # 路由
│   │   ├── App.vue              # 根组件
│   │   └── main.js              # 入口文件
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── init.sql                     # 数据库初始化脚本
├── feature-main.md              # 功能需求文档
└── README.md                    # 项目说明文档
```

## 开发说明

- 开发分支：feature-main
- 提交代码前请确保通过所有测试
- 遵循代码规范

## 许可证

MIT
