package net.testproj.auth.services;

import lombok.AllArgsConstructor;
import net.testproj.auth.DTOs.requests.EmailVerificationRequestDTO;
import net.testproj.auth.DTOs.requests.RegistrationRequestDTO;
import net.testproj.auth.DTOs.responses.RegistrationResponseDTO;
import net.testproj.auth.exceptions.AccountAlreadyExistsException;
import net.testproj.auth.model.EmailVerificationIssueResult;
import net.testproj.db.auth.AuthUser;
import net.testproj.db.auth.AuthUserDS;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class AuthRegisterService {
    private final AuthUserDS authUserDS;
    private final PasswordEncoder passwordEncoder;
    private final EmailSenderService emailSenderService;
    private final EmailVerificationCodeService emailVerificationCodeService;

    public RegistrationResponseDTO register(RegistrationRequestDTO requestDTO){
        AuthUser existingUser = authUserDS.getByEmail(requestDTO.getEmail());
        if(existingUser != null) {
            throw new AccountAlreadyExistsException(Boolean.TRUE.equals(existingUser.getEmailVerified()));
        }
        //todo: ask ai : что лучше - проверять, существует ли пользователь с таким email как в 26 строке, или сделать трай кетч при insert в БД и почему

        AuthUser authUser = AuthUser.builder()
                .email(requestDTO.getEmail())
                .passwordHash(passwordEncoder.encode(requestDTO.getPassword()))
                .emailVerified(Boolean.FALSE).build();
        authUser = authUserDS.insert(authUser);

        EmailVerificationIssueResult issued = emailVerificationCodeService.issue(authUser.getId());
        emailSenderService.sendEmailVerificationCode(authUser.getEmail(), issued.code());

        return RegistrationResponseDTO.builder().userId(issued.userId()).build();
    }

    public void verifyEmail(EmailVerificationRequestDTO dto) {
        UUID userId = emailVerificationCodeService
                .consume(dto.getEmailVerificationCode(), dto.getUserId());

        AuthUser authUser = authUserDS.getById(userId);
        authUser.setEmailVerified(Boolean.TRUE);
        authUserDS.update(authUser);
    }
}
