package com.finence.config;

import com.finence.model.FinancialRecord;
import com.finence.model.RecordType;
import com.finence.model.Role;
import com.finence.model.User;
import com.finence.repository.FinancialRecordRepository;
import com.finence.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FinancialRecordRepository recordRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedRecords();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            // Admin user
            User admin = User.builder()
                    .username("admin")
                    .email("admin@finance.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .active(true)
                    .build();

            // Analyst user
            User analyst = User.builder()
                    .username("analyst")
                    .email("analyst@finance.com")
                    .password(passwordEncoder.encode("analyst123"))
                    .role(Role.ANALYST)
                    .active(true)
                    .build();

            // Viewer user
            User viewer = User.builder()
                    .username("viewer")
                    .email("viewer@finance.com")
                    .password(passwordEncoder.encode("viewer123"))
                    .role(Role.VIEWER)
                    .active(true)
                    .build();

            userRepository.save(admin);
            userRepository.save(analyst);
            userRepository.save(viewer);

            logger.info("✅ Default users seeded:");
            logger.info("   admin / admin123 (ADMIN)");
            logger.info("   analyst / analyst123 (ANALYST)");
            logger.info("   viewer / viewer123 (VIEWER)");
        }
    }

    private void seedRecords() {
        if (recordRepository.count() == 0) {
            User admin = userRepository.findByUsername("admin").orElse(null);
            if (admin == null) return;

            recordRepository.save(FinancialRecord.builder()
                    .amount(50000.0)
                    .type(RecordType.INCOME)
                    .category("Salary")
                    .date(LocalDate.of(2026, 3, 1))
                    .notes("Monthly salary - March")
                    .createdBy(admin)
                    .build());

            recordRepository.save(FinancialRecord.builder()
                    .amount(1200.0)
                    .type(RecordType.EXPENSE)
                    .category("Rent")
                    .date(LocalDate.of(2026, 3, 5))
                    .notes("Office rent")
                    .createdBy(admin)
                    .build());

            recordRepository.save(FinancialRecord.builder()
                    .amount(3500.0)
                    .type(RecordType.EXPENSE)
                    .category("Utilities")
                    .date(LocalDate.of(2026, 3, 10))
                    .notes("Electricity and internet")
                    .createdBy(admin)
                    .build());

            recordRepository.save(FinancialRecord.builder()
                    .amount(15000.0)
                    .type(RecordType.INCOME)
                    .category("Freelance")
                    .date(LocalDate.of(2026, 3, 15))
                    .notes("Freelance project payment")
                    .createdBy(admin)
                    .build());

            recordRepository.save(FinancialRecord.builder()
                    .amount(800.0)
                    .type(RecordType.EXPENSE)
                    .category("Food")
                    .date(LocalDate.of(2026, 3, 20))
                    .notes("Team lunch")
                    .createdBy(admin)
                    .build());

            logger.info("✅ Sample financial records seeded");
        }
    }
}
