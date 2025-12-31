package com.apex.accountFunding.Servicetestclasses;

import com.apex.accountFunding.entity.ClientServiceAgent;
import com.apex.accountFunding.exception.AgentNotFoundException;
import com.apex.accountFunding.repository.ClientServiceAgentRepo;
import com.apex.accountFunding.service.ClientServiceAgentService;
import com.apex.accountFunding.util.ResponseStructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientServiceAgentServiceTest {

    @Mock
    private ClientServiceAgentRepo clientServiceAgentRepo;

    @InjectMocks
    private ClientServiceAgentService clientServiceAgentService;

    private ClientServiceAgent agent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        agent = new ClientServiceAgent();
        agent.setAgentId(1L);
        agent.setName("John Doe");
        agent.setEmail("john@example.com");
        agent.setPhoneNumber(9876543210L);
    }

    @Test
    void testCreateClientServiceAgent_Success() {
        // Arrange
        when(clientServiceAgentRepo.save(agent)).thenReturn(agent);

        // Act
        ResponseEntity<ResponseStructure<ClientServiceAgent>> response =
                clientServiceAgentService.createClientServiceAgent(agent);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("ClientService Agent Created", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());
        assertEquals(agent.getAgentId(), response.getBody().getData().getAgentId());

        verify(clientServiceAgentRepo, times(1)).save(agent);
    }

    @Test
    void testGetAgentById_WhenFound() {
        // Arrange
        when(clientServiceAgentRepo.findById(1L)).thenReturn(Optional.of(agent));

        // Act
        ResponseEntity<ResponseStructure<ClientServiceAgent>> response =
                clientServiceAgentService.getAgentById(1L);

        // Assert
        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertEquals("Agent Found", response.getBody().getMessage());
        assertEquals(agent.getAgentId(), response.getBody().getData().getAgentId());

        verify(clientServiceAgentRepo, times(1)).findById(1L);
    }

    @Test
    void testGetAgentById_WhenNotFound() {
        // Arrange
        when(clientServiceAgentRepo.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        AgentNotFoundException exception =
                assertThrows(AgentNotFoundException.class, () -> clientServiceAgentService.getAgentById(1L));

        assertEquals("Agent Not Found", exception.getMessage());
        verify(clientServiceAgentRepo, times(1)).findById(1L);
    }
}
