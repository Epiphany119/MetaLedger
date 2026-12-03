#!/usr/bin/env bash
set -e

echo "=================================================="
echo "  MetaLedger - 启动本地以太坊测试链 (Ganache)"
echo "  RPC 地址 : http://localhost:7545"
echo "  Chain ID : 1337"
echo "  模式     : Deterministic（重启后账户与私钥保持不变）"
echo "=================================================="
echo ""
echo "提示：请保持此终端窗口运行不要关闭，然后另开终端运行 2_deploy_contract.sh"
echo ""

npx -y ganache --port 7545 --chain.chainId 1337 --wallet.deterministic
