package com.apex.accountFunding.repository;

import com.apex.accountFunding.entity.ClientServiceAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientServiceAgentRepo extends JpaRepository<ClientServiceAgent, Long> {
}
