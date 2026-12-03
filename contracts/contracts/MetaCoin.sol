// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

/**
 * @title MetaCoin (MTC)
 * @notice 符合 ERC-20 标准的以太坊基础通证合约（课程项目一：MetaCoin）
 * @dev 基于 Solidity ^0.8.20 内置算术溢出检查，遵循 Checks-Effects-Interactions 安全范式
 */
contract MetaCoin {
    // ======================== 代币基础元数据 ========================
    string public constant name = "MetaCoin";
    string public constant symbol = "MTC";
    uint8 public constant decimals = 18;

    uint256 private _totalSupply;
    address public owner;

    // 账户余额映射：地址 => 代币余额（最小单位 Wei）
    mapping(address => uint256) private _balances;
    // 授权额度映射：所有者 => (被授权者 => 剩余可划转额度)
    mapping(address => mapping(address => uint256)) private _allowances;

    // ======================== ERC-20 标准事件 ========================
    event Transfer(address indexed from, address indexed to, uint256 value);
    event Approval(address indexed owner, address indexed spender, uint256 value);
    event OwnershipTransferred(address indexed previousOwner, address indexed newOwner);

    // ======================== 权限修饰符 ========================
    modifier onlyOwner() {
        require(msg.sender == owner, "MetaCoin: caller is not the owner");
        _;
    }

    /**
     * @notice 构造函数：初始化发行总量并全部分配给部署者账户
     * @param initialSupplyTokens 初始发行量（整币数量，例如 1000000 表示 100 万 MTC）
     */
    constructor(uint256 initialSupplyTokens) {
        owner = msg.sender;
        uint256 amount = initialSupplyTokens * (10 ** uint256(decimals));
        _mint(msg.sender, amount);
    }

    // ======================== ERC-20 标准只读接口 ========================

    function totalSupply() external view returns (uint256) {
        return _totalSupply;
    }

    function balanceOf(address account) external view returns (uint256) {
        return _balances[account];
    }

    function allowance(address tokenOwner, address spender) external view returns (uint256) {
        return _allowances[tokenOwner][spender];
    }

    // ======================== ERC-20 标准写入接口 ========================

    /**
     * @notice 从调用者账户向目标地址转账
     */
    function transfer(address to, uint256 amount) external returns (bool) {
        _transfer(msg.sender, to, amount);
        return true;
    }

    /**
     * @notice 授权 spender 最多可从调用者账户划转 amount 数量的代币
     */
    function approve(address spender, uint256 amount) external returns (bool) {
        _approve(msg.sender, spender, amount);
        return true;
    }

    /**
     * @notice 在已获得授权的前提下，从 from 向 to 划转代币
     */
    function transferFrom(address from, address to, uint256 amount) external returns (bool) {
        uint256 currentAllowance = _allowances[from][msg.sender];
        require(currentAllowance >= amount, "MetaCoin: insufficient allowance");

        // Checks-Effects-Interactions: 先扣减授权额度，再执行转账
        unchecked {
            _approve(from, msg.sender, currentAllowance - amount);
        }
        _transfer(from, to, amount);
        return true;
    }

    // ======================== 扩展管理接口 ========================

    /**
     * @notice 发行方增发代币（仅合约所有者可调用）
     */
    function mint(address to, uint256 amount) external onlyOwner returns (bool) {
        _mint(to, amount);
        return true;
    }

    /**
     * @notice 持有者销毁自身部分代币
     */
    function burn(uint256 amount) external returns (bool) {
        _burn(msg.sender, amount);
        return true;
    }

    /**
     * @notice 转移合约所有权
     */
    function transferOwnership(address newOwner) external onlyOwner {
        require(newOwner != address(0), "MetaCoin: new owner is the zero address");
        address oldOwner = owner;
        owner = newOwner;
        emit OwnershipTransferred(oldOwner, newOwner);
    }

    // ======================== 内部核心实现 ========================

    function _transfer(address from, address to, uint256 amount) internal {
        // 1. Checks（检查前置条件）
        require(from != address(0), "MetaCoin: transfer from the zero address");
        require(to != address(0), "MetaCoin: transfer to the zero address");
        require(amount > 0, "MetaCoin: transfer amount must be greater than zero");

        uint256 fromBalance = _balances[from];
        require(fromBalance >= amount, "MetaCoin: transfer amount exceeds balance");

        // 2. Effects（更新状态变量）
        unchecked {
            _balances[from] = fromBalance - amount;
            _balances[to] += amount;
        }

        // 3. Interactions / Events（触发链上日志事件）
        emit Transfer(from, to, amount);
    }

    function _mint(address account, uint256 amount) internal {
        require(account != address(0), "MetaCoin: mint to the zero address");
        require(amount > 0, "MetaCoin: mint amount must be greater than zero");

        _totalSupply += amount;
        unchecked {
            _balances[account] += amount;
        }
        emit Transfer(address(0), account, amount);
    }

    function _burn(address account, uint256 amount) internal {
        require(account != address(0), "MetaCoin: burn from the zero address");
        uint256 accountBalance = _balances[account];
        require(accountBalance >= amount, "MetaCoin: burn amount exceeds balance");

        unchecked {
            _balances[account] = accountBalance - amount;
            _totalSupply -= amount;
        }
        emit Transfer(account, address(0), amount);
    }

    function _approve(address tokenOwner, address spender, uint256 amount) internal {
        require(tokenOwner != address(0), "MetaCoin: approve from the zero address");
        require(spender != address(0), "MetaCoin: approve to the zero address");

        _allowances[tokenOwner][spender] = amount;
        emit Approval(tokenOwner, spender, amount);
    }
}
