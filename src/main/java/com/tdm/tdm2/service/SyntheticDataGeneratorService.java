package com.tdm.tdm2.service;

import com.tdm.tdm2.entity.Account;
import com.tdm.tdm2.entity.Customer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class SyntheticDataGeneratorService {
    private static final List<String> FIRST_NAMES = List.of(
            "James", "Mary", "Robert", "Patricia", "John", "Jennifer", "Michael", "Linda", "David", "Elizabeth", "William", "Susan", "Richard", "Jessica", "Joseph", "Sarah", "Thomas", "Karen"
    );

    private static final List<String> LAST_NAMES = List.of(
            "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzales", "Wilson", "Anderson", "Thomas", "Taylor", "Moore"
    );

    private static final List<String> ACCOUNT_TYPES = List.of("CHECKING", "SAVINGS");
    private static final List<String> ACCOUNT_STATUSES = List.of("ACTIVE", "ACTIVE", "ACTIVE", "FROZEN");
    private static final List<String> STATES = List.of("OH", "NY", "CA", "TX", "FL", "IL", "PA", "GA", "NC", "MI");
    private final DataMaskingService maskingService;

    public SyntheticDataGeneratorService(DataMaskingService maskingService){
        this.maskingService = maskingService;
    }

    public Customer generateCustomer(int accountCount, boolean maskSensitiveData){
        ThreadLocalRandom random = ThreadLocalRandom.current();

        String firstName = FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size()));
        String lastName = LAST_NAMES.get(random.nextInt(LAST_NAMES.size()));
        String email = (firstName + "." + lastName + random.nextInt(100, 999) + "@jpmchase.com").toLowerCase();

        String rawSsn = generateSyntheticSsn(random);
        String finalSsn = maskSensitiveData ? maskingService.maskSsn(rawSsn) : rawSsn;

        String state = STATES.get(random.nextInt(STATES.size()));
        int creditScore = random.nextInt(550, 851);

        Customer customer = new Customer(firstName, lastName, email, finalSsn, state, creditScore);

        for(int i = 0; i < accountCount; i++){
            Account account = generateAccount(maskSensitiveData);
            customer.addAccount(account);
        }

        return customer;

    }

    private Account generateAccount(boolean maskSensitiveData){
        ThreadLocalRandom random = ThreadLocalRandom.current();

        String rawAccountNumber = String.valueOf(random.nextLong(100_000_000_000L, 999_999_999_999L));
        String finalAccountNumber = maskSensitiveData ? maskingService.maskAccountNumber(rawAccountNumber): rawAccountNumber;

        String accountType = ACCOUNT_TYPES.get(random.nextInt(ACCOUNT_TYPES.size()));
        String status = ACCOUNT_STATUSES.get(random.nextInt(ACCOUNT_STATUSES.size()));

        double rawBalance = random.nextDouble(100.00, 75_000.00);
        BigDecimal balance = BigDecimal.valueOf(rawBalance).setScale(2, RoundingMode.HALF_UP);

        return new Account(finalAccountNumber, accountType, balance, status);
    }

    private String generateSyntheticSsn(ThreadLocalRandom random){

        int area = random.nextInt(900, 999);
        int group = random.nextInt(10, 99);
        int serial = random.nextInt(1000, 9999);

        return String.format("%03d-%02d-%04d", area, group, serial);
    }





}
