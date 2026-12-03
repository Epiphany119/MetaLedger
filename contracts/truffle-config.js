module.exports = {
  networks: {
    // Ganache GUI 默认端口 (7545)
    development: {
      host: "127.0.0.1",
      port: 7545,
      network_id: "*",
    },
    // Ganache CLI 默认端口 (8545)
    ganache_cli: {
      host: "127.0.0.1",
      port: 8545,
      network_id: "*",
    },
  },

  compilers: {
    solc: {
      version: "0.8.20",
      settings: {
        optimizer: {
          enabled: true,
          runs: 200,
        },
        evmVersion: "paris",
      },
    },
  },
};
