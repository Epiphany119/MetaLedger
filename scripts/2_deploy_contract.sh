#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
CONTRACTS_DIR="$SCRIPT_DIR/../contracts"

cd "$CONTRACTS_DIR"

echo "=================================================="
echo "  MetaLedger - 编译并部署 MetaCoin (ERC-20) 合约"
echo "=================================================="

if [ ! -d "node_modules" ]; then
  echo "[1/2] 首次运行，正在安装 Truffle 依赖..."
  npm install
else
  echo "[1/2] 已检测到 node_modules，跳过安装..."
fi

echo "[2/2] 正在编译并部署合约到 Ganache (localhost:7545)..."
npm run migrate

echo ""
echo "部署完成！请复制上方打印的「合约地址 (0x...)」，填到："
echo "  1) 前端页面顶部「MetaCoin 合约地址」输入框"
echo "  2) 后端 application.yml 的 metacoin.contract-address"
