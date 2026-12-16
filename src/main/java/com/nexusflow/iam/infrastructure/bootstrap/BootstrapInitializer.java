
package com.nexusflow.iam.infrastructure.bootstrap;

import com.nexusflow.iam.application.port.out.PasswordHasher;
import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.model.Role;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.valueobject.Email;
import com.nexusflow.iam.domain.model.valueobject.FullName;
import com.nexusflow.iam.domain.model.valueobject.PasswordHash;
import com.nexusflow.iam.domain.model.valueobject.TaxIdentifier;
import com.nexusflow.iam.domain.repository.CompanyRepository;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.domain.repository.RoleRepository;
import com.nexusflow.iam.domain.repository.UserRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(prefix = "nexusflow.bootstrap", name = "enabled", havingValue = "true")
public class BootstrapInitializer implements ApplicationRunner {

    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    private static final System.Logger LOGGER = System.getLogger(BootstrapInitializer.class.getName());

    private final BootstrapProperties properties;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final RoleRepository roleRepository;
    private final PasswordHasher passwordHasher;

    public BootstrapInitializer(
            BootstrapProperties properties,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            MembershipRepository membershipRepository,
            RoleRepository roleRepository,
            PasswordHasher passwordHasher) {

        this.properties = properties;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.roleRepository = roleRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        validateConfiguration();

        TaxIdentifier taxIdentifier = new TaxIdentifier(properties.getCompanyTaxId());

        Email email = new Email(properties.getAdminEmail());

        boolean companyExists = companyRepository.existsByTaxIdentifier(taxIdentifier);

        boolean userExists = userRepository.existsByEmail(email);

        if (companyExists && userExists) {
            LOGGER.log(
                    System.Logger.Level.INFO,
                    "Bootstrap skipped: initial company and administrator already exist.");
            return;
        }

        if (companyExists || userExists) {
            throw new IllegalStateException(
                    "Bootstrap cannot continue because only one initial record already exists. "
                            + "Review the existing company and administrator before proceeding.");
        }

        Role superAdminRole = roleRepository.findByName(SUPER_ADMIN_ROLE)
                .orElseThrow(() -> new IllegalStateException(
                        "SUPER_ADMIN role is not configured. "
                                + "Verify that the IAM seed migration has been executed."));

        Company company = Company.create(
                properties.getCompanyName(),
                taxIdentifier);

        company = companyRepository.save(company);

        PasswordHash passwordHash = new PasswordHash(
                passwordHasher.hash(properties.getAdminPassword()));

        User user = User.create(
                new FullName(properties.getAdminName()),
                email,
                passwordHash);

        user = userRepository.save(user);

        Membership membership = Membership.create(
                user.getId(),
                company.getId());

        membership.activate();
        membership.assignRole(superAdminRole.getId());

        membershipRepository.save(membership);

        LOGGER.log(
                System.Logger.Level.INFO,
                "Bootstrap completed successfully. Initial platform administrator created.");
    }

    private void validateConfiguration() {

        requireValue(properties.getCompanyName(), "companyName");
        requireValue(properties.getCompanyTaxId(), "companyTaxId");
        requireValue(properties.getAdminName(), "adminName");
        requireValue(properties.getAdminEmail(), "adminEmail");
        requireValue(properties.getAdminPassword(), "adminPassword");

        if (properties.getAdminPassword().length() < 12) {
            throw new IllegalArgumentException(
                    "Bootstrap administrator password must contain at least 12 characters");
        }
    }

    private void requireValue(String value, String propertyName) {

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing required bootstrap property: " + propertyName);
        }
    }
}