
package com.nexusflow.iam.infrastructure.config;

import com.nexusflow.iam.application.port.in.ActivateMembershipUseCase;
import com.nexusflow.iam.application.port.in.CreateMembershipUseCase;
import com.nexusflow.iam.application.port.in.CreateRoleUseCase;
import com.nexusflow.iam.application.port.in.DeactivateMembershipUseCase;
import com.nexusflow.iam.application.port.in.GetCompanyMembershipsUseCase;
import com.nexusflow.iam.application.port.in.GetMembershipByIdUseCase;
import com.nexusflow.iam.application.port.in.GetUserMembershipsUseCase;
import com.nexusflow.iam.application.port.in.RegisterCompanyUseCase;
import com.nexusflow.iam.application.port.in.RegisterUserUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.application.port.out.PasswordHasher;
import com.nexusflow.iam.application.service.ActivateMembershipService;
import com.nexusflow.iam.application.service.CreateMembershipService;
import com.nexusflow.iam.application.service.CreateRoleService;
import com.nexusflow.iam.application.service.DeactivateMembershipService;
import com.nexusflow.iam.application.service.GetCompanyMembershipsService;
import com.nexusflow.iam.application.service.GetMembershipByIdService;
import com.nexusflow.iam.application.service.GetUserMembershipsService;
import com.nexusflow.iam.application.service.RegisterCompanyService;
import com.nexusflow.iam.application.service.RegisterUserService;
import com.nexusflow.iam.domain.repository.CompanyRepository;
import com.nexusflow.iam.application.port.in.AssignRoleUseCase;
import com.nexusflow.iam.application.port.in.GetAllRolesUseCase;
import com.nexusflow.iam.application.port.in.GetRoleByIdUseCase;
import com.nexusflow.iam.application.port.in.GetAllPermissionsUseCase;
import com.nexusflow.iam.application.port.in.GetPermissionByIdUseCase;
import com.nexusflow.iam.application.service.GetAllRolesService;
import com.nexusflow.iam.application.service.GetRoleByIdService;
import com.nexusflow.iam.application.service.GetAllPermissionsService;
import com.nexusflow.iam.application.service.GetPermissionByIdService;
import com.nexusflow.iam.domain.repository.RoleRepository;
import com.nexusflow.iam.domain.repository.PermissionRepository;
import com.nexusflow.iam.application.service.AssignRoleService;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.application.port.in.ActivateUserUseCase;
import com.nexusflow.iam.application.port.in.DeactivateUserUseCase;
import com.nexusflow.iam.application.port.in.BlockUserUseCase;
import com.nexusflow.iam.application.port.in.UnblockUserUseCase;
import com.nexusflow.iam.application.service.ActivateUserService;
import com.nexusflow.iam.application.service.DeactivateUserService;
import com.nexusflow.iam.application.service.BlockUserService;
import com.nexusflow.iam.application.service.UnblockUserService;
import com.nexusflow.iam.application.port.in.GetCompanyUsersUseCase;
import com.nexusflow.iam.application.port.in.UpdateUserProfileUseCase;
import com.nexusflow.iam.application.service.UpdateUserProfileService;
import com.nexusflow.iam.application.port.in.GetUserByIdUseCase;
import com.nexusflow.iam.application.service.GetCompanyUsersService;
import com.nexusflow.iam.application.service.GetUserByIdService;
import com.nexusflow.iam.domain.repository.UserRepository;
import com.nexusflow.iam.domain.service.MembershipDomainService;
import com.nexusflow.iam.infrastructure.persistence.mapper.CompanyPersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.mapper.MembershipPersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.mapper.PermissionPersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.mapper.RolePersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.nexusflow.iam.infrastructure.security.BCryptPasswordHasher;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class IamBeanConfiguration {

    @Bean
    public CompanyPersistenceMapper companyPersistenceMapper() {
        return new CompanyPersistenceMapper();
    }

    @Bean
    public UserPersistenceMapper userPersistenceMapper() {
        return new UserPersistenceMapper();
    }

    @Bean
    public MembershipPersistenceMapper membershipPersistenceMapper() {
        return new MembershipPersistenceMapper();
    }

    @Bean
    public RolePersistenceMapper rolePersistenceMapper() {
        return new RolePersistenceMapper();
    }

    @Bean
    public PermissionPersistenceMapper permissionPersistenceMapper() {
        return new PermissionPersistenceMapper();
    }

    @Bean
    public MembershipDomainService membershipDomainService() {
        return new MembershipDomainService();
    }

    @Bean
    public RegisterCompanyUseCase registerCompanyUseCase(
            CompanyRepository companyRepository) {
        return new RegisterCompanyService(companyRepository);
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public PasswordHasher passwordHasher(
            BCryptPasswordEncoder bCryptPasswordEncoder) {
        return new BCryptPasswordHasher(bCryptPasswordEncoder);
    }

    @Bean
    public RegisterUserUseCase registerUserUseCase(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            MembershipRepository membershipRepository,
            MembershipDomainService membershipDomainService,
            PasswordHasher passwordHasher,
            CurrentUserProvider currentUserProvider) {

        return new RegisterUserService(
                userRepository,
                companyRepository,
                membershipRepository,
                membershipDomainService,
                passwordHasher,
                currentUserProvider);
    }

    @Bean
    public CreateMembershipUseCase createMembershipUseCase(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            MembershipRepository membershipRepository,
            MembershipDomainService membershipDomainService,
            CurrentUserProvider currentUserProvider) {

        return new CreateMembershipService(
                userRepository,
                companyRepository,
                membershipRepository,
                membershipDomainService,
                currentUserProvider);
    }

    @Bean
    public ActivateMembershipUseCase activateMembershipUseCase(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {

        return new ActivateMembershipService(
                membershipRepository,
                currentUserProvider);
    }

    @Bean
    public DeactivateMembershipUseCase deactivateMembershipUseCase(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {

        return new DeactivateMembershipService(
                membershipRepository,
                currentUserProvider);
    }

    @Bean
    public GetMembershipByIdUseCase getMembershipByIdUseCase(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {

        return new GetMembershipByIdService(
                membershipRepository,
                currentUserProvider);
    }

    @Bean
    public GetCompanyMembershipsUseCase getCompanyMembershipsUseCase(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {

        return new GetCompanyMembershipsService(
                membershipRepository,
                currentUserProvider);
    }

    @Bean
    public GetUserMembershipsUseCase getUserMembershipsUseCase(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {

        return new GetUserMembershipsService(
                membershipRepository,
                currentUserProvider);
    }

    @Bean
    public AssignRoleUseCase assignRoleUseCase(
            MembershipRepository membershipRepository,
            RoleRepository roleRepository,
            CurrentUserProvider currentUserProvider) {

        return new AssignRoleService(
                membershipRepository,
                roleRepository,
                currentUserProvider);
    }

    @Bean
    public GetAllRolesUseCase getAllRolesUseCase(
            RoleRepository roleRepository,
            CurrentUserProvider currentUserProvider) {

        return new GetAllRolesService(
                roleRepository,
                currentUserProvider);
    }

    @Bean
    public GetRoleByIdUseCase getRoleByIdUseCase(
            RoleRepository roleRepository,
            CurrentUserProvider currentUserProvider) {

        return new GetRoleByIdService(
                roleRepository,
                currentUserProvider);
    }

    @Bean
    public GetAllPermissionsUseCase getAllPermissionsUseCase(
            PermissionRepository permissionRepository) {
        return new GetAllPermissionsService(permissionRepository);
    }

    @Bean
    public GetPermissionByIdUseCase getPermissionByIdUseCase(
            PermissionRepository permissionRepository) {
        return new GetPermissionByIdService(permissionRepository);
    }

    @Bean
    public GetCompanyUsersUseCase getCompanyUsersUseCase(
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {

        return new GetCompanyUsersService(
                userRepository,
                currentUserProvider);
    }

    @Bean
    public GetUserByIdUseCase getUserByIdUseCase(
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {

        return new GetUserByIdService(
                userRepository,
                currentUserProvider);
    }

    @Bean
    public UpdateUserProfileUseCase updateUserProfileUseCase(
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {

        return new UpdateUserProfileService(
                userRepository,
                currentUserProvider);
    }

    @Bean
    public ActivateUserUseCase activateUserUseCase(
            UserRepository userRepository) {
        return new ActivateUserService(userRepository);
    }

    @Bean
    public DeactivateUserUseCase deactivateUserUseCase(
            UserRepository userRepository) {
        return new DeactivateUserService(userRepository);
    }

    @Bean
    public BlockUserUseCase blockUserUseCase(
            UserRepository userRepository) {
        return new BlockUserService(userRepository);
    }

    @Bean
    public UnblockUserUseCase unblockUserUseCase(
            UserRepository userRepository) {
        return new UnblockUserService(userRepository);
    }

    @Bean
    public CreateRoleUseCase createRoleUseCase(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            CurrentUserProvider currentUserProvider
    ) {
        return new CreateRoleService(
                roleRepository,
                permissionRepository,
                currentUserProvider
        );
    }
}