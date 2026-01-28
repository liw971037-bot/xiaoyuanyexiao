# 校园夜宵订购平台 - 后端服务

## 项目简介
基于 Spring Boot 2.7.18 的校园夜宵订购平台后端服务

## 技术栈
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.3.1
- MySQL 8.0+
- JWT 认证
- Knife4j 接口文档

## 快速开始

### 1. 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+

### 2. 数据库初始化
```bash
# 执行 SQL 脚本
mysql -u root -p < ../sql/init.sql
```

### 3. 配置数据库
修改 `src/main/resources/application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_night_snack?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

### 4. 启动项目
```bash
# Maven 启动
mvn spring-boot:run

# 或使用 IDE 运行 YexiaoDinggouApplication.java
```

### 5. 访问接口文档
启动成功后访问：http://localhost:8080/doc.html

### 6. 健康检查
```bash
curl http://localhost:8080/api/health
```

## 项目结构
```
src/main/java/cn/cdutetc/
├── common/                 # 公共模块
│   ├── constants/         # 常量定义
│   ├── exception/         # 异常处理
│   ├── interceptor/       # 拦截器（JWT）
│   ├── result/            # 统一返回结果
│   └── util/              # 工具类
├── config/                # 配置类
├── controller/            # 控制器
├── entity/                # 实体类
├── mapper/                # Mapper 接口
├── service/               # 服务层
└── YexiaoDinggouApplication.java  # 启动类
```

## 开发规范
- 遵循 RESTful API 设计规范
- 统一返回格式：`Result<T>`
- 统一异常处理：`GlobalExceptionHandler`
- JWT 认证：`JwtInterceptor`
- 接口文档：使用 Knife4j 注解

## 端口配置
- 后端服务：8080
- 接口文档：http://localhost:8080/doc.html

