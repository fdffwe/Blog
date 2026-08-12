#!/bin/bash

# 项目根目录（脚本所在目录）
PROJECT_DIR=$(cd "$(dirname "$0")" && pwd)

# 检测并切换 JDK 17：本项目基于 Spring Boot 3.2 / Java 17，
# 系统默认可能是 JDK 21+，直接 mvn 会报 "release version 17 not supported"
detect_jdk17() {
    # 优先复用已设置的 JAVA_HOME（若本身就是 17）
    if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
        if "$JAVA_HOME/bin/java" -version 2>&1 | grep -q '"17\.'; then
            export JDK17_HOME="$JAVA_HOME"
            return 0
        fi
    fi
    # 从常见安装目录查找 17
    for dir in /usr/lib/jvm/*17* /usr/lib/jvm/java-17-openjdk-*; do
        if [ -x "$dir/bin/java" ] && "$dir/bin/java" -version 2>&1 | grep -q '"17\.'; then
            export JAVA_HOME="$dir"
            export JDK17_HOME="$dir"
            return 0
        fi
    done
    return 1
}

echo "=== 博客系统启动脚本 ==="
echo "1. 检查Node.js和npm..."
node --version || { echo "错误: Node.js未安装"; exit 1; }
npm --version || { echo "错误: npm未安装"; exit 1; }

echo "2. 检查Java（本项目要求 JDK 17）..."
if detect_jdk17; then
    echo "检测到 JDK 17: $JDK17_HOME"
    export JAVA_HOME="$JDK17_HOME"
else
    echo "警告: 未找到 JDK 17，将使用系统默认 Java。"
    echo "      若后端编译报 'release version 17 not supported'，请安装 JDK 17 后重试。"
    java -version || { echo "错误: Java未安装"; exit 1; }
fi

chmod +x start.sh
echo "3. 安装前端依赖..."
npm install

if [ $? -ne 0 ]; then
    echo "错误: 前端依赖安装失败"
    exit 1
fi

# 组装后端启动命令（自动携带正确的 JAVA_HOME，供另一个终端直接执行）
MVN_CMD="cd \"$PROJECT_DIR\" && mvn spring-boot:run"
if [ -n "$JDK17_HOME" ]; then
    MVN_CMD="export JAVA_HOME=\"$JDK17_HOME\" && $MVN_CMD"
fi

echo "4. 启动后端服务（新终端）..."
echo "请在另一个终端运行: $MVN_CMD"

read -p "后端启动后按回车继续..."

echo "5. 启动前端服务..."
npm run dev
