#!/bin/bash

echo "=== 博客系统启动脚本 ==="
echo "1. 检查Node.js和npm..."
node --version || { echo "错误: Node.js未安装"; exit 1; }
npm --version || { echo "错误: npm未安装"; exit 1; }

echo "2. 检查Java..."
java -version || { echo "错误: Java未安装"; exit 1; }

chmod +x start.sh
echo "3. 安装前端依赖..."
npm install

if [ $? -ne 0 ]; then
    echo "错误: 前端依赖安装失败"
    exit 1
fi

echo "4. 启动后端服务（新终端）..."
echo "请在另一个终端运行: cd /home/yaner/demo/Blog && mvn spring-boot:run"

read -p "后端启动后按回车继续..."

echo "5. 启动前端服务..."
npm run dev
