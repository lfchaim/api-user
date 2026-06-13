package com.example.apiuser.application.usecase;

import com.example.apiuser.application.dto.CreateUserRequest;
import com.example.apiuser.application.dto.UserResponse;
import com.example.apiuser.application.port.PasswordEncoderPort;
import com.example.apiuser.domain.exception.RecursoDuplicadoException;
import com.example.apiuser.domain.model.User;
import com.example.apiuser.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios do {@link CreateUserUseCase}.
 *
 * <p>Utiliza JUnit 5 + Mockito e segue o padrao AAA (Arrange, Act, Assert).</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateUserUseCase - Testes unitarios")
class CreateUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @InjectMocks
    private CreateUserUseCase createUserUseCase;

    @Test
    @DisplayName("Deve criar usuario com sucesso quando login e email sao unicos")
    void deveCriarUsuarioComSucesso() {
        // Arrange
        CreateUserRequest request = new CreateUserRequest("joao.silva", "joao@email.com", "senha123");
        when(userRepository.existePorLogin("joao.silva")).thenReturn(false);
        when(userRepository.existePorEmail("joao@email.com")).thenReturn(false);
        when(passwordEncoder.criptografar("senha123")).thenReturn("$2a$10$hashFake");
        when(userRepository.salvar(any(User.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        // Act
        UserResponse response = createUserUseCase.executar(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.uuid()).isNotNull();
        assertThat(response.login()).isEqualTo("joao.silva");
        assertThat(response.email()).isEqualTo("joao@email.com");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).salvar(captor.capture());
        assertThat(captor.getValue().senhaCripto()).isEqualTo("$2a$10$hashFake");
    }

    @Test
    @DisplayName("Deve criptografar a senha antes de salvar")
    void deveCriptografarSenhaAntesDeSalvar() {
        // Arrange
        CreateUserRequest request = new CreateUserRequest("maria", "maria@email.com", "minhaSenha");
        when(userRepository.existePorLogin(anyString())).thenReturn(false);
        when(userRepository.existePorEmail(anyString())).thenReturn(false);
        when(passwordEncoder.criptografar("minhaSenha")).thenReturn("hashCriptografado");
        when(userRepository.salvar(any(User.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        // Act
        createUserUseCase.executar(request);

        // Assert
        verify(passwordEncoder).criptografar("minhaSenha");
    }

    @Test
    @DisplayName("Deve lancar RecursoDuplicadoException quando login ja existe")
    void deveLancarExcecaoQuandoLoginDuplicado() {
        // Arrange
        CreateUserRequest request = new CreateUserRequest("existente", "novo@email.com", "senha123");
        when(userRepository.existePorLogin("existente")).thenReturn(true);

        // Act / Assert
        assertThatThrownBy(() -> createUserUseCase.executar(request))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessageContaining("login");

        verify(userRepository, never()).salvar(any(User.class));
        verify(passwordEncoder, never()).criptografar(anyString());
    }

    @Test
    @DisplayName("Deve lancar RecursoDuplicadoException quando email ja existe")
    void deveLancarExcecaoQuandoEmailDuplicado() {
        // Arrange
        CreateUserRequest request = new CreateUserRequest("novoLogin", "existente@email.com", "senha123");
        when(userRepository.existePorLogin("novoLogin")).thenReturn(false);
        when(userRepository.existePorEmail("existente@email.com")).thenReturn(true);

        // Act / Assert
        assertThatThrownBy(() -> createUserUseCase.executar(request))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessageContaining("email");

        verify(userRepository, never()).salvar(any(User.class));
    }
}
