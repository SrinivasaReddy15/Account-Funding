package com.apex.accountFunding.Controllertestclasses;

import com.apex.accountFunding.controller.FundingIssueController;
import com.apex.accountFunding.entity.FundingIssue;
import com.apex.accountFunding.enums.FundingIssueStatus;
import com.apex.accountFunding.service.FundingIssueService;
import com.apex.accountFunding.util.ResponseStructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FundingIssueControllerTest {

    @Mock
    private FundingIssueService fundingIssueService;

    @InjectMocks
    private FundingIssueController fundingIssueController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateFundingIssue() {
        FundingIssue issue = new FundingIssue();
        issue.setIssueId(1L);
        issue.setIssueDescription("Test Issue");
        issue.setIssueStatus(FundingIssueStatus.OPEN);
        issue.setCreatedAt(LocalDateTime.now());

        ResponseStructure<FundingIssue> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("Funding Issue created for transactionId 10");
        response.setData(issue);

        Mockito.when(fundingIssueService.createFundingIssue(10L, "Test Issue"))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.CREATED));

        ResponseEntity<ResponseStructure<FundingIssue>> result =
                fundingIssueController.createFundingIssue(10L, "Test Issue");

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals("Funding Issue created for transactionId 10", result.getBody().getMessage());
        assertEquals("Test Issue", result.getBody().getData().getIssueDescription());
        assertEquals(FundingIssueStatus.OPEN, result.getBody().getData().getIssueStatus());
    }

    @Test
    void testGetFundingIssueById() {
        FundingIssue issue = new FundingIssue();
        issue.setIssueId(1L);
        issue.setIssueDescription("Test Issue");
        issue.setIssueStatus(FundingIssueStatus.OPEN);

        ResponseStructure<FundingIssue> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.FOUND.value());
        response.setMessage("Funding Issue Found");
        response.setData(issue);

        Mockito.when(fundingIssueService.getFundingIssueById(1L))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.FOUND));

        ResponseEntity<ResponseStructure<FundingIssue>> result =
                fundingIssueController.getFundingIssueById(1L);

        assertNotNull(result);
        assertEquals(HttpStatus.FOUND, result.getStatusCode());
        assertEquals("Funding Issue Found", result.getBody().getMessage());
        assertEquals("Test Issue", result.getBody().getData().getIssueDescription());
    }
    @Test
    void testGetFundingIssueById_NotFound() {
        // Simulate service returning empty response
        Mockito.when(fundingIssueService.getFundingIssueById(999L))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.NOT_FOUND));

        ResponseEntity<ResponseStructure<FundingIssue>> result =
                fundingIssueController.getFundingIssueById(999L);

        assertNotNull(result);
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
    }

    @Test
    void testGetFundingIssueByTransactionId() {
        FundingIssue issue = new FundingIssue();
        issue.setIssueId(1L);
        issue.setIssueDescription("Test Issue");

        ResponseStructure<FundingIssue> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.FOUND.value());
        response.setMessage("Funding Issue Found");
        response.setData(issue);

        Mockito.when(fundingIssueService.getFundingIssueByTransactionId(100L))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.FOUND));

        ResponseEntity<ResponseStructure<FundingIssue>> result =
                fundingIssueController.getFundingIssueByTransactionId(100L);

        assertNotNull(result);
        assertEquals(HttpStatus.FOUND, result.getStatusCode());
        assertEquals("Funding Issue Found", result.getBody().getMessage());
        assertEquals("Test Issue", result.getBody().getData().getIssueDescription());
    }
    @Test
    void testGetFundingIssueByTransactionId_NotFound() {
        Mockito.when(fundingIssueService.getFundingIssueByTransactionId(999L))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.NOT_FOUND));

        ResponseEntity<ResponseStructure<FundingIssue>> result =
                fundingIssueController.getFundingIssueByTransactionId(999L);

        assertNotNull(result);
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
    }

    @Test
    void testGetFundingIssueByAgentId() {
        FundingIssue issue = new FundingIssue();
        issue.setIssueId(1L);
        issue.setIssueDescription("Agent Issue");

        ResponseStructure<FundingIssue> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.FOUND.value());
        response.setMessage("Funding Issue Found");
        response.setData(issue);

        Mockito.when(fundingIssueService.getFundingIssueByAgent(5L))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.FOUND));

        ResponseEntity<ResponseStructure<FundingIssue>> result =
                fundingIssueController.getFundingIssueByAgentId(5L);

        assertNotNull(result);
        assertEquals(HttpStatus.FOUND, result.getStatusCode());
        assertEquals("Funding Issue Found", result.getBody().getMessage());
        assertEquals("Agent Issue", result.getBody().getData().getIssueDescription());
    }
    @Test
    void testGetFundingIssueByAgentId_NotFound() {
        Mockito.when(fundingIssueService.getFundingIssueByAgent(999L))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.NOT_FOUND));

        ResponseEntity<ResponseStructure<FundingIssue>> result =
                fundingIssueController.getFundingIssueByAgentId(999L);

        assertNotNull(result);
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
    }
}
