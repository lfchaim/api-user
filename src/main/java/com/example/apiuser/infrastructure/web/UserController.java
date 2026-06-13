package com.example.apiuser.infrastructure.web;

import com.example.apiuser.application.dto.CreateUserRequest;
import com.example.apiuser.application.dto.PatchUserRequest;
import com.example.apiuser.application.dto.UpdateUserRequest;
import com.example.apiuser.application.dto.UserResponse;
import com.example.apiuser.application.usecase.CreateUserUseCase;
import com.example.apiuser.application.usecase.DeleteUserUseCase;
import com.example.apiuser.application.usecase.GetUserUseCase;
import com.example.apiuser.application.usecase.UpdateUserUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Controller REST que expoe os endpoints de gerenciamento de usuarios.
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "Usuarios", description = "Operacoes de gerenciamento de usuarios")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;

    public UserController(CreateUserUseCase createUserUseCase,
                          GetUserUseCase getUserUseCase,
                          UpdateUserUseCase updateUserUseCase,
                          DeleteUserUseCase deleteUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
    }

    @Operation(summary = "Criar usuario", description = "Cria um novo usuario com login, email e senha")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada invalidos"),
            @ApiResponse(responseCode = "409", description = "Login ou email ja cadastrado")
    })
    @PostMapping
    public ResponseEntity<UserResponse> criar(@Valid @RequestBody CreateUserRequest request,
                                              UriComponentsBuilder uriBuilder) {
        UserResponse response = createUserUseCase.executar(request);
        URI location = uriBuilder.path("/api/users/{uuid}")
                .buildAndExpand(response.uuid())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Buscar usuario por ID", description = "Retorna um usuario pelo seu UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    })
    @GetMapping("/{uuid}")
    public ResponseEntity<UserResponse> buscarPorId(@PathVariable UUID uuid) {
        return ResponseEntity.ok(getUserUseCase.buscarPorId(uuid));
    }

    @Operation(summary = "Listar usuarios", description = "Retorna a lista de todos os usuarios cadastrados")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    @GetMapping
    public ResponseEntity<List<UserResponse>> listarTodos() {
        return ResponseEntity.ok(getUserUseCase.listarTodos());
    }

    @Operation(summary = "Atualizar usuario (completo)", description = "Atualiza todos os campos de um usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada invalidos"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado"),
            @ApiResponse(responseCode = "409", description = "Login ou email ja cadastrado")
    })
    @PutMapping("/{uuid}")
    public ResponseEntity<UserResponse> atualizarCompleto(@PathVariable UUID uuid,
                                                          @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(updateUserUseCase.atualizarCompleto(uuid, request));
    }

    @Operation(summary = "Atualizar usuario (parcial)", description = "Atualiza parcialmente os campos de um usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada invalidos"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado"),
            @ApiResponse(responseCode = "409", description = "Login ou email ja cadastrado")
    })
    @PatchMapping("/{uuid}")
    public ResponseEntity<UserResponse> atualizarParcial(@PathVariable UUID uuid,
                                                        @Valid @RequestBody PatchUserRequest request) {
        return ResponseEntity.ok(updateUserUseCase.atualizarParcial(uuid, request));
    }

    @Operation(summary = "Deletar usuario", description = "Remove um usuario pelo seu UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    })
    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deletar(@PathVariable UUID uuid) {
        deleteUserUseCase.executar(uuid);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
