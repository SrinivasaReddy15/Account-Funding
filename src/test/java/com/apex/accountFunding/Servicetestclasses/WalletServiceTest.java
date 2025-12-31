//package com.apex.accountFunding.Servicetestclasses;
//
//import com.apex.accountFunding.entity.*;
//import com.apex.accountFunding.enums.*;
//import com.apex.accountFunding.exception.AccountDetailsNotFoundException;
//import com.apex.accountFunding.repository.*;
//import com.apex.accountFunding.service.FundingIssueService;
//import com.apex.accountFunding.service.WalletService;
//import com.apex.accountFunding.util.ResponseStructure;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.http.ResponseEntity;
//
//import java.time.LocalDateTime;
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class WalletServiceTest {
//
//    @Mock
//    private WalletRepository walletRepository;
//
//    @Mock
//    private TransactionRepo transactionRepo;
//
//    @Mock
//    private FundingIssueRepo fundingIssueRepo;
//
//    @Mock
//    private FundingIssueService fundingIssueService;
//
//    @Mock
//    private AccountRepository accountRepository;
//
//    @InjectMocks
//    private WalletService walletService;
//
//    private Account account;
//    private Wallet wallet;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//
//        account = new Account();
//        account.setAccountId(1L);
//        account.setAccountNumber(123456789L);
//        account.setAccountHolderName("John Doe");
//        account.setBalance(1000.0);
//
//        wallet = new Wallet();
//        wallet.setWalletId(1L);
//        wallet.setAccount(account);
//        wallet.setBalance(500.0);
//        wallet.setStatus(WalletStatus.ACTIVE);
//        wallet.setCreatedAt(LocalDateTime.now());
//        wallet.setUpdatedAt(LocalDateTime.now());
//    }
//
//    // 🔹 createWallet success
//    @Test
//    void testCreateWallet_Success() {
//        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
//        when(walletRepository.save(any(Wallet.class))).thenReturn(wallet);
//
//        Wallet createdWallet = walletService.createWallet(1L);
//
//        assertNotNull(createdWallet);
//        assertEquals(account, createdWallet.getAccount());
//        assertEquals(0.0, createdWallet.getBalance());
//        verify(walletRepository, times(1)).save(any(Wallet.class));
//    }
//
//    // 🔹 createWallet account not found
//    @Test
//    void testCreateWallet_AccountNotFound() {
//        when(accountRepository.findById(2L)).thenReturn(Optional.empty());
//
//        assertThrows(AccountDetailsNotFoundException.class, () -> walletService.createWallet(2L));
//    }
//
//    // 🔹 getWalletById
//    @Test
//    void testGetWalletById() {
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//
//        Optional<Wallet> result = walletService.getWalletById(1L);
//
//        assertTrue(result.isPresent());
//        assertEquals(wallet.getId(), result.get().getId());
//    }
//
//    // 🔹 updateWallet
//    @Test
//    void testUpdateWallet() {
//        wallet.setBalance(800.0);
//        when(walletRepository.save(wallet)).thenReturn(wallet);
//
//        Wallet updated = walletService.updateWallet(wallet);
//
//        assertEquals(800.0, updated.getBalance());
//        assertNotNull(updated.getUpdatedAt());
//        verify(walletRepository, times(1)).save(wallet);
//    }
//
//    // 🔹 deleteWallet
//    @Test
//    void testDeleteWallet() {
//        doNothing().when(walletRepository).deleteById(1L);
//
//        walletService.deleteWallet(1L);
//
//        verify(walletRepository, times(1)).deleteById(1L);
//    }
//
//    // 🔹 getAllWallets
//    @Test
//    void testGetAllWallets() {
//        when(walletRepository.findAll()).thenReturn(List.of(wallet));
//
//        List<Wallet> result = walletService.getAllWallets();
//
//        assertEquals(1, result.size());
//        verify(walletRepository, times(1)).findAll();
//    }
//
//    // 🔹 getWalletsByAccountId
//    @Test
//    void testGetWalletsByAccountId() {
//        when(walletRepository.findByAccount_AccountId(1L)).thenReturn(List.of(wallet));
//
//        List<Wallet> result = walletService.getWalletsByAccountId(1L);
//
//        assertEquals(1, result.size());
//        assertEquals(wallet.getId(), result.get(0).getId());
//    }
//    @Test
//    void testGetWalletById_WalletDoesNotExist() {
//        Long walletId = 2L;
//
//        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());
//
//        Optional<Wallet> result = walletService.getWalletById(walletId);
//
//        assertFalse(result.isPresent());
//    }
//
//    // 🔹 fundWallet success
//    @Test
//    void testFundWallet_Success() {
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//        when(walletRepository.save(wallet)).thenReturn(wallet);
//        when(transactionRepo.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));
//
//        ResponseEntity<ResponseStructure<Wallet>> response =
//                walletService.fundWallet(1L, 200.0, FundingMethod.UPI);
//
//        assertEquals(200.0 + 500.0, response.getBody().getData().getBalance());
//        assertEquals("Transaction SuccessFull", response.getBody().getMessage());
//        verify(transactionRepo, times(1)).save(any(Transaction.class));
//    }
//
//    // 🔹 fundWallet insufficient balance
//    @Test
//    void testFundWallet_InsufficientBalance() {
//        account.setBalance(50.0); // insufficient
//        wallet.setAccount(account);
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//        when(fundingIssueService.createFundingIssue(null, "Insufficient Balance in account while funding wallet"))
//                .thenReturn(ResponseEntity.ok(null));
//
//        ResponseEntity<ResponseStructure<Wallet>> response =
//                walletService.fundWallet(1L, 200.0, FundingMethod.UPI);
//
//        assertEquals(400, response.getStatusCodeValue());
//        assertEquals("Funding failed: Insufficient Balance", response.getBody().getMessage());
//        verify(fundingIssueService, times(1))
//                .createFundingIssue(null, "Insufficient Balance in account while funding wallet");
//    }
//
//    // 🔹 deductFromWallet success
//    @Test
//    void testDeductFromWallet_Success() {
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//        when(walletRepository.save(wallet)).thenReturn(wallet);
//
//        Wallet result = walletService.deductFromWallet(1L, 100.0);
//
//        assertEquals(400.0, result.getBalance());
//        verify(walletRepository, times(1)).save(wallet);
//    }
//
//    // 🔹 deductFromWallet insufficient balance
//    @Test
//    void testDeductFromWallet_InsufficientBalance() {
//        wallet.setBalance(50.0);
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//
//        assertThrows(RuntimeException.class, () -> walletService.deductFromWallet(1L, 100.0));
//    }
//
//    // 🔹 freezeWallet
//    @Test
//    void testFreezeWallet() {
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//        when(walletRepository.save(wallet)).thenReturn(wallet);
//
//        Wallet result = walletService.freezeWallet(1L);
//
//        assertEquals(WalletStatus.FROZEN, result.getStatus());
//        verify(walletRepository, times(1)).save(wallet);
//    }
//
//    // 🔹 unfreezeWallet
//    @Test
//    void testUnfreezeWallet() {
//        wallet.setStatus(WalletStatus.FROZEN);
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//        when(walletRepository.save(wallet)).thenReturn(wallet);
//
//        Wallet result = walletService.unfreezeWallet(1L);
//
//        assertEquals(WalletStatus.ACTIVE, result.getStatus());
//        verify(walletRepository, times(1)).save(wallet);
//    }
//
//    // 🔹 checkBalance
//    @Test
//    void testCheckBalance() {
//        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
//
//        Double balance = walletService.checkBalance(1L);
//
//        assertEquals(500.0, balance);
//    }
//}
