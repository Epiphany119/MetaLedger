const MetaCoin = artifacts.require("MetaCoin");

module.exports = async function (deployer) {
  // 初始发行 1,000,000 MTC 给部署者账户
  const INITIAL_SUPPLY_TOKENS = 1000000;
  await deployer.deploy(MetaCoin, INITIAL_SUPPLY_TOKENS);
  const instance = await MetaCoin.deployed();
  console.log("========================================");
  console.log("MetaCoin (MTC) 部署成功！");
  console.log("合约地址:", instance.address);
  console.log("初始发行量:", INITIAL_SUPPLY_TOKENS, "MTC");
  console.log("========================================");
};
