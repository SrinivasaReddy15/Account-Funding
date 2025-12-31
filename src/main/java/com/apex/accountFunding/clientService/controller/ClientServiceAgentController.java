package com.apex.accountFunding.clientService.controller;

import com.apex.accountFunding.clientService.entity.ClientServiceAgent;
import com.apex.accountFunding.clientService.service.ClientServiceAgentService;
import com.apex.accountFunding.util.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/agent")
public class ClientServiceAgentController {

    @Autowired
    private ClientServiceAgentService clientServiceAgentService;


    @PostMapping("/createAgent")
    public ResponseEntity<ResponseStructure<ClientServiceAgent>> createAgent(@RequestBody ClientServiceAgent clientServiceAgent) {
        return clientServiceAgentService.createClientServiceAgent(clientServiceAgent);
    }

    @GetMapping("/getAgentById")
    public ResponseEntity<ResponseStructure<ClientServiceAgent>> getAgentById(Long agentId) {
        return clientServiceAgentService.getAgentById(agentId);
    }

}
