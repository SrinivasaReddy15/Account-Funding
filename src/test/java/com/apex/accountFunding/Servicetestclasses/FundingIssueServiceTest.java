//package com.apex.accountFunding.Servicetestclasses;
//
//import com.apex.accountFunding.entity.FundingIssue;
//import com.apex.accountFunding.entity.Transaction;
//import com.apex.accountFunding.enums.FundingIssueStatus;
//import com.apex.accountFunding.exception.FundingIssueNotFound;
//import com.apex.accountFunding.repository.FundingIssueRepo;
//import com.apex.accountFunding.repository.TransactionRepo;
//import com.apex.accountFunding.service.FundingIssueService;
//import com.apex.accountFunding.util.ResponseStructure;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import java.time.LocalDateTime;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class FundingIssueServiceTest {
//
//    @Mock
//    private FundingIssueRepo fundingIssueRepo;
//
//    @Mock
//    private TransactionRepo transactionRepo;
//
//    @InjectMocks
//    private FundingIssueService fundingIssueService;
//
//    private Transaction transaction;
//    private FundingIssue fundingIssue;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//
//        transaction = new Transaction();
//        transaction.setTransactionId(1L);
//        transaction.setAmount(500.0);
//        transaction.setTransactionTime(LocalDateTime.now());
//
//        fundingIssue = new FundingIssue();
//        fundingIssue.setIssueId(1L);
//        fundingIssue.setTransaction(transaction);
//        fundingIssue.setIssueDescription("Test Issue");
//        fundingIssue.setIssueStatus(FundingIssueStatus.OPEN);
//        fundingIssue.setCreatedAt(LocalDateTime.now());
//    }
//
//    // 🔹 Test createFundingIssue
//    @Test
//    void testCreateFundingIssue_withValidTransaction() {
//        when(transactionRepo.findById(1L)).thenReturn(Optional.of(transaction));
//        when(fundingIssueRepo.save(any(FundingIssue.class))).thenReturn(fundingIssue);
//
//        ResponseEntity<ResponseStructure<FundingIssue>> response =
//                fundingIssueService.createFundingIssue(1L, "Test Issue");
//
//        assertEquals(HttpStatus.CREATED, response.getStatusCode());
//        assertEquals("Funding Issue created for transactionId 1", response.getBody().getMessage());
//        assertNotNull(response.getBody().getData());
//        assertEquals(FundingIssueStatus.OPEN, response.getBody().getData().getIssueStatus());
//
//        verify(transactionRepo, times(1)).findById(1L);
//        verify(fundingIssueRepo, times(1)).save(any(FundingIssue.class));
//    }
//
//    @Test
//    void testCreateFundingIssue_withNullTransaction() {
//        when(fundingIssueRepo.save(any(FundingIssue.class))).thenReturn(fundingIssue);
//
//        ResponseEntity<ResponseStructure<FundingIssue>> response =
//                fundingIssueService.createFundingIssue(null, "Test Issue");
//
//        assertEquals(HttpStatus.CREATED, response.getStatusCode());
//        assertEquals("Funding Issue created for transactionId null", response.getBody().getMessage());
//        assertNotNull(response.getBody().getData());
//        assertEquals(FundingIssueStatus.CLOSED, response.getBody().getData().getIssueStatus());
//
//        verify(fundingIssueRepo, times(1)).save(any(FundingIssue.class));
//    }
//
//    // 🔹 Test getFundingIssueById
//    @Test
//    void testGetFundingIssueById_found() {
//        when(fundingIssueRepo.findById(1L)).thenReturn(Optional.of(fundingIssue));
//
//        ResponseEntity<ResponseStructure<FundingIssue>> response =
//                fundingIssueService.getFundingIssueById(1L);
//
//        assertEquals(HttpStatus.FOUND, response.getStatusCode());
//        assertEquals("Funding Issue Found", response.getBody().getMessage());
//        assertEquals(1L, response.getBody().getData().getIssueId());
//    }
//
//    @Test
//    void testGetFundingIssueById_notFound() {
//        when(fundingIssueRepo.findById(1L)).thenReturn(Optional.empty());
//
//        assertThrows(FundingIssueNotFound.class, () -> fundingIssueService.getFundingIssueById(1L));
//    }
//
//    // 🔹 Test getFundingIssueByTransactionId
//    @Test
//    void testGetFundingIssueByTransactionId_found() {
//        when(fundingIssueRepo.findByTransactionTransactionId(1L)).thenReturn(Optional.of(fundingIssue));
//
//        ResponseEntity<ResponseStructure<FundingIssue>> response =
//                fundingIssueService.getFundingIssueByTransactionId(1L);
//
//        assertEquals(HttpStatus.FOUND, response.getStatusCode());
//        assertEquals("Funding Issue Found", response.getBody().getMessage());
//    }
//
//    @Test
//    void testGetFundingIssueByTransactionId_notFound() {
//        when(fundingIssueRepo.findByTransactionTransactionId(1L)).thenReturn(Optional.empty());
//
//        assertThrows(FundingIssueNotFound.class,
//                () -> fundingIssueService.getFundingIssueByTransactionId(1L));
//    }
//
//    // 🔹 Test getFundingIssueByAgent
//    @Test
//    void testGetFundingIssueByAgent_found() {
//        when(fundingIssueRepo.findByAgentAgentId(1L)).thenReturn(Optional.of(fundingIssue));
//
//        ResponseEntity<ResponseStructure<FundingIssue>> response =
//                fundingIssueService.getFundingIssueByAgent(1L);
//
//        assertEquals(HttpStatus.FOUND, response.getStatusCode());
//        assertEquals("Funding Issue Found", response.getBody().getMessage());
//    }
//
//    @Test
//    void testGetFundingIssueByAgent_notFound() {
//        when(fundingIssueRepo.findByAgentAgentId(1L)).thenReturn(Optional.empty());
//
//        assertThrows(FundingIssueNotFound.class,
//                () -> fundingIssueService.getFundingIssueByAgent(1L));
//    }
//
//    // 🔹 Test deleteFundingIssue
//    @Test
//    void testDeleteFundingIssue_found() {
//        when(fundingIssueRepo.findById(1L)).thenReturn(Optional.of(fundingIssue));
//
//        ResponseEntity<ResponseStructure<FundingIssue>> response =
//                fundingIssueService.deleteFundingIssue(1L);
//
//        assertEquals(HttpStatus.FOUND, response.getStatusCode());
//        assertEquals("Funding Issue Deleted", response.getBody().getMessage());
//        verify(fundingIssueRepo, times(1)).deleteById(1L);
//    }
//
//    @Test
//    void testDeleteFundingIssue_notFound() {
//        when(fundingIssueRepo.findById(1L)).thenReturn(Optional.empty());
//
//        assertThrows(FundingIssueNotFound.class, () -> fundingIssueService.deleteFundingIssue(1L));
//    }
//}
//
