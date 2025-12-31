//package com.apex.accountFunding.Controllertestclasses;
//
//import com.apex.accountFunding.controller.ClientServiceAgentController;
//import com.apex.accountFunding.entity.ClientServiceAgent;
//import com.apex.accountFunding.service.ClientServiceAgentService;
//import com.apex.accountFunding.util.ResponseStructure;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.MockitoAnnotations;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class ClientServiceAgentControllerTest {
//
//    @Mock
//    private ClientServiceAgentService clientServiceAgentService;
//
//    @InjectMocks
//    private ClientServiceAgentController clientServiceAgentController;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//    }
//
//    @Test
//    void testCreateAgent() {
//        ClientServiceAgent agent = new ClientServiceAgent();
//        agent.setAgentId(1L);
//        agent.setName("John Doe");
//        agent.setEmail("john@example.com");
//        agent.setPhoneNumber(1234567890L);
//
//        ResponseStructure<ClientServiceAgent> response = new ResponseStructure<>();
//        response.setStatusCode(HttpStatus.CREATED.value());
//        response.setMessage("ClientService Agent Created");
//        response.setData(agent);
//
//        Mockito.when(clientServiceAgentService.createClientServiceAgent(Mockito.any(ClientServiceAgent.class)))
//                .thenReturn(new ResponseEntity<>(response, HttpStatus.CREATED));
//
//        // Call controller method directly
//        ResponseEntity<ResponseStructure<ClientServiceAgent>> result =
//                clientServiceAgentController.createAgent(agent);
//
//        assertNotNull(result);
//        assertEquals(HttpStatus.CREATED, result.getStatusCode());
//        assertEquals("ClientService Agent Created", result.getBody().getMessage());
//        assertEquals("John Doe", result.getBody().getData().getName());
//        assertEquals("john@example.com", result.getBody().getData().getEmail());
//        assertEquals(1234567890L, result.getBody().getData().getPhoneNumber());
//    }
//
//    @Test
//    void testGetAgentByIdFound() {
//        ClientServiceAgent agent = new ClientServiceAgent();
//        agent.setAgentId(1L);
//        agent.setName("Jane Doe");
//        agent.setEmail("jane@example.com");
//        agent.setPhoneNumber(9876543210L);
//
//        ResponseStructure<ClientServiceAgent> response = new ResponseStructure<>();
//        response.setStatusCode(HttpStatus.FOUND.value());
//        response.setMessage("Agent Found");
//        response.setData(agent);
//
//        Mockito.when(clientServiceAgentService.getAgentById(1L))
//                .thenReturn(new ResponseEntity<>(response, HttpStatus.FOUND));
//
//        ResponseEntity<ResponseStructure<ClientServiceAgent>> result =
//                clientServiceAgentController.getAgentById(1L);
//
//        assertNotNull(result);
//        assertEquals(HttpStatus.FOUND, result.getStatusCode());
//        assertEquals("Agent Found", result.getBody().getMessage());
//        assertEquals("Jane Doe", result.getBody().getData().getName());
//        assertEquals("jane@example.com", result.getBody().getData().getEmail());
//        assertEquals(9876543210L, result.getBody().getData().getPhoneNumber());
//    }
//
//    @Test
//    void testGetAgentByIdNotFound() {
//        Mockito.when(clientServiceAgentService.getAgentById(99L))
//                .thenThrow(new RuntimeException("Agent Not Found"));
//
//        RuntimeException exception = assertThrows(RuntimeException.class, () ->
//                clientServiceAgentController.getAgentById(99L));
//
//        assertEquals("Agent Not Found", exception.getMessage());
//    }
//}
