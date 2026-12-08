package com.example.moneytransfer.adapter.in.web;

import com.example.moneytransfer.adapter.in.web.controller.UserController;
import com.example.moneytransfer.adapter.in.web.exception.GlobalExceptionHandler;
import com.example.moneytransfer.application.dto.UserResult;
import com.example.moneytransfer.application.port.in.CreateUserUseCase;
import com.example.moneytransfer.application.port.in.GetUserUseCase;
import com.example.moneytransfer.common.TraceContext;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {

    @Test
    void createReturnsCreatedResponse() throws Exception {
        UUID id = UUID.randomUUID();
        CreateUserUseCase createUser = mock(CreateUserUseCase.class);
        GetUserUseCase getUser = mock(GetUserUseCase.class);
        when(createUser.create(any())).thenReturn(
                new UserResult(id, "Ada Lovelace", "ada@example.com"));

        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new UserController(createUser, getUser))
                .setControllerAdvice(new GlobalExceptionHandler(new TraceContext()))
                .build();

        mvc.perform(post("/api/v1/users")
                        .header(TraceContext.TRACE_ID_HEADER, "trace-test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "email": "ada@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    void invalidUserRequestReturnsBadRequestWithFieldDetails() throws Exception {
        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new UserController(
                        mock(CreateUserUseCase.class),
                        mock(GetUserUseCase.class)))
                .setControllerAdvice(new GlobalExceptionHandler(new TraceContext()))
                .build();

        mvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }
}
