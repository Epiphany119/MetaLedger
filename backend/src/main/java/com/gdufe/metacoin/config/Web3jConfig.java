package com.gdufe.metacoin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

@Data
@Configuration
@ConfigurationProperties(prefix = "metacoin")
public class Web3jConfig {

    private String rpcUrl = "http://localhost:7545";
    private String contractAddress = "";
    private String coinName = "MetaCoin";
    private String coinSymbol = "MTC";
    private int decimals = 18;

    @Bean
    public Web3j web3j() {
        return Web3j.build(new HttpService(rpcUrl));
    }
}
