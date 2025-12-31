package com.apex.accountFunding.clientService.repository;

import com.apex.accountFunding.clientService.entity.ClientServiceAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientServiceAgentRepo extends JpaRepository<ClientServiceAgent, Long> {
}
