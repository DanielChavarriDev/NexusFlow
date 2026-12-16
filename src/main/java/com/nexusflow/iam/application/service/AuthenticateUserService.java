
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.InactiveMembershipException;
import com.nexusflow.iam.application.exception.InvalidCredentialsException;
import com.nexusflow.iam.application.port.in.AuthenticateUserUseCase;
import com.nexusflow.iam.application.port.out.PasswordHasher;
import com.nexusflow.iam.application.port.out.TokenProvider;
import com.nexusflow.iam.domain.model.enums.CompanyStatus;
import com.nexusflow.iam.domain.model.enums.MembershipStatus;
import com.nexusflow.iam.domain.model.valueobject.Email;
import com.nexusflow.iam.domain.repository.CompanyRepository;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.domain.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticateUserService implements AuthenticateUserUseCase {

        private final UserRepository userRepository;
        private final CompanyRepository companyRepository;
        private final MembershipRepository membershipRepository;
        private final PasswordHasher passwordHasher;
        private final TokenProvider tokenProvider;

        public AuthenticateUserService(
                        UserRepository userRepository,
                        CompanyRepository companyRepository,
                        MembershipRepository membershipRepository,
                        PasswordHasher passwordHasher,
                        TokenProvider tokenProvider) {

                this.userRepository = userRepository;
                this.companyRepository = companyRepository;
                this.membershipRepository = membershipRepository;
                this.passwordHasher = passwordHasher;
                this.tokenProvider = tokenProvider;
        }

        @Override
        @Transactional(readOnly = true)
        public AuthenticationResult execute(Command command) {

                // 1. Buscar usuario por correo electrónico.
                var email = new Email(command.email());

                var user = userRepository.findByEmail(email)
                                .orElseThrow(InvalidCredentialsException::new);

                // 2. Verificar contraseña y estado del usuario.
                boolean passwordMatches = passwordHasher.matches(
                                command.password(),
                                user.getPasswordHash().value());

                if (!passwordMatches || !user.canAuthenticate()) {
                        throw new InvalidCredentialsException();
                }

                // 3. Verificar que la empresa exista y esté activa.
                var company = companyRepository.findById(command.companyId())
                                .orElseThrow(InvalidCredentialsException::new);

                if (company.getStatus() != CompanyStatus.ACTIVE) {
                        throw new InvalidCredentialsException();
                }

                // 4. Verificar membresía activa en la empresa seleccionada.
                var membership = membershipRepository.findByUserIdAndCompanyId(
                                user.getId(),
                                command.companyId());

                if (membership.isEmpty()
                                || membership.get().getStatus() != MembershipStatus.ACTIVE) {
                        throw new InactiveMembershipException();
                }

                // 5. Generar token de acceso.
                String accessToken = tokenProvider.generateAccessToken(
                                user.getId(),
                                command.companyId());

                return new AuthenticationResult(
                                user.getId(),
                                command.companyId(),
                                accessToken,
                                "Bearer",
                                tokenProvider.getExpiration().toSeconds());
        }
}