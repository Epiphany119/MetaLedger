# MetaLedger（元账本）— 以太坊 MetaCoin 基础通证系统

> 广东财经大学《区块链技术》课程项目一  
> 技术栈：**Solidity (ERC-20) + Truffle + Ganache + MetaMask + Java 17 (Spring Boot 3 + Web3j) + Vue 3 + MySQL 8.0**

## 目录结构

```text
MetaLedger/
├── docs/
│   └── MetaLedger_需求分析文档.md  # 完整需求分析、系统架构、数据库设计与课程报告映射
├── contracts/                   # Truffle + Solidity 智能合约工程
│   ├── contracts/MetaCoin.sol   # 符合 ERC-20 标准的 MetaCoin (MTC) 合约
│   ├── migrations/              # 部署脚本（初始发行 1,000,000 MTC）
│   └── test/metacoin.test.js    # Truffle 单元测试
├── sql/
│   └── metacoin_init.sql        # MySQL 8.0 建库建表与示例数据脚本
├── backend/                     # Java 17 + Spring Boot 3.2 + Web3j + MySQL 后端
└── frontend/                    # Vue 3 + TypeScript + Vite + ethers.js v6 前端
```

## 快速启动步骤

### 1. 启动本地以太坊私有链（Ganache）
- 打开 **Ganache GUI**（默认 RPC `http://localhost:7545`），创建一个 Workspace；
- 或通过命令行启动 Ganache CLI：`npx ganache --port 7545`。

### 2. 编译与部署 MetaCoin 智能合约
```bash
cd contracts
npm install
npm run compile
npm run migrate
# 可选：运行合约单元测试
npm test
```
部署完成后，复制控制台输出的 **MetaCoin 合约地址**（例如 `0x...`）。

### 3. 初始化 MySQL 8.0 数据库
在 MySQL 客户端或终端执行建库建表脚本：
```bash
mysql -u root -p < sql/metacoin_init.sql
```

### 4. 启动 Java 17 Spring Boot 后端
设置你的 MySQL 密码及刚部署的合约地址（也可直接修改 `backend/src/main/resources/application-local.yml`）：
```bash
cd backend
export MYSQL_USER=root
export MYSQL_PASSWORD=你的MySQL密码
export METACOIN_CONTRACT_ADDRESS=0x你的MetaCoin合约地址
mvn spring-boot:run
```
后端默认运行在 `http://localhost:8080`。

### 5. 启动 Vue 3 前端
```bash
cd frontend
npm install
npm run dev
```
浏览器访问 `http://localhost:5173`。

### 6. MetaMask 联调演示
1. 在浏览器 MetaMask 中添加自定义本地网络（RPC：`http://localhost:7545`，链 ID：`1337` 或 Ganache 显示的 Chain ID，货币符号：`ETH`）。
2. 从 Ganache 复制第 1 个账户的私钥导入 MetaMask（该账户持有全部 `1,000,000 MTC` 初始发行量）。
3. 在网页顶部粘贴 **MetaCoin 合约地址** 并点击「应用地址」，点击「连接 MetaMask 钱包」。
4. 点击「+ 添加 MTC 到 MetaMask」将通证导入钱包资产页。
5. 在「转账与余额查询」中向 Ganache 第 2 个账户发起一笔 MTC 转账，确认后即可在 MetaMask 与「交易历史」中查看实时链上余额和 MySQL 持久化记录。
