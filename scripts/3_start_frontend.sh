#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
FRONTEND_DIR="$SCRIPT_DIR/../frontend"

cd "$FRONTEND_DIR"

echo "=================================================="
echo "  MetaLedger - 启动 Vue 3 前端工作台"
echo "  访问地址 : http://localhost:5173"
echo "=================================================="

if [ ! -d "node_modules" ]; then
  echo "[1/2] 首次运行，正在安装前端依赖..."
  npm install
else
  echo "[1/2] 已检测到 node_modules，跳过安装..."
fi

echo "[2/2] 正在启动 Vite 开发服务器..."
npm run dev
