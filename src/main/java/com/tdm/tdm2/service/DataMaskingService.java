package com.tdm.tdm2.service;

import org.springframework.stereotype.Service;

@Service
public class DataMaskingService {

    //Mask an SSN
    public String maskSsn(String ssn){
        if(ssn == null || ssn.length() < 4){
            return "***-**-****";
        }
        String lastFour = ssn.substring(ssn.length() - 4);
        return "***-**-" + lastFour;
    }

    public String maskAccountNumber(String accountNum){
        if(accountNum == null || accountNum.length() <= 4){
            return "****";
        }

        int maskLength = accountNum.length() - 4;
        String lastFour = accountNum.substring(maskLength);
        return "*".repeat(maskLength) + lastFour;
    }
}
