//package com.apex.accountFunding.Controllertestclasses;
//
//import com.apex.accountFunding.controller.WalletController;
//import com.apex.accountFunding.entity.Account;
//import com.apex.accountFunding.entity.Wallet;
//import com.apex.accountFunding.enums.FundingMethod;
//import com.apex.accountFunding.service.WalletService;
//import com.apex.accountFunding.util.ResponseStructure;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.Optional;
//
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//class WalletControllerTest {
//
//    private MockMvc mockMvc;
//
//    @Mock
//    private WalletService walletService;
//
//    @InjectMocks
//    private WalletController walletController;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        mockMvc = MockMvcBuilders.standaloneSetup(walletController).build();
//    }
//
//    @Test
//    void testCreateWallet() throws Exception {
//        Account account = new Account();
//        account.setAccountId(1L);
//
//        Wallet wallet = new Wallet();
//        wallet.setWalletId(1L);
//        wallet.setAccount(account);
//        wallet.setBalance(0.0);
//
//        when(walletService.createWallet(1L)).thenReturn(wallet);
//
//        mockMvc.perform(post("/wallets")
//                        .param("accountId", "1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.balance").value(0.0))
//                .andExpect(jsonPath("$.account.accountId").value(1));
//    }
//
//    @Test
//    void testGetWalletById() throws Exception {
//        Wallet wallet = new Wallet();
//        wallet.setWalletId(1L);
//
//        // Make sure walletService is mocked correctly
//        when(walletService.getWalletById(1L)).thenReturn(Optional.of(wallet));
//
//        mockMvc.perform(get("/wallets/1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.walletId").value(1));
//    }
//
//
//    @Test
//    void testGetWalletByIdNotFound() throws Exception {
//        when(walletService.getWalletById(1L)).thenReturn(Optional.empty());
//
//        mockMvc.perform(get("/wallets/1"))
//                .andExpect(status().isNotFound());
//    }
//
//    @Test
//    void testUpdateWallet() throws Exception {
//        Wallet existingWallet = new Wallet();
//        existingWallet.setWalletId(1L);
//
//        Wallet updatedWallet = new Wallet();
//        updatedWallet.setWalletId(1L);
//        updatedWallet.setBalance(100.0);
//
//        when(walletService.getWalletById(1L)).thenReturn(Optional.of(existingWallet));
//        when(walletService.updateWallet(any(Wallet.class))).thenReturn(updatedWallet);
//
//        String walletJson = "{\"balance\":100.0}";
//
//        mockMvc.perform(put("/wallets/1")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(walletJson))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.balance").value(100.0));
//    }
//
//    @Test
//    void testDeleteWallet() throws Exception {
//        Wallet wallet = new Wallet();
//        wallet.setWalletId(1L);
//
//        when(walletService.getWalletById(1L)).thenReturn(Optional.of(wallet));
//
//        mockMvc.perform(delete("/wallets/1"))
//                .andExpect(status().isNoContent());
//    }
//
//    @Test
//    void testGetAllWallets() throws Exception {
//        Wallet w1 = new Wallet();
//        w1.setWalletId(1L);
//        Wallet w2 = new Wallet();
//        w2.setWalletId(2L);
//        List<Wallet> wallets = Arrays.asList(w1, w2);
//
//        when(walletService.getAllWallets()).thenReturn(wallets);
//
//        mockMvc.perform(get("/wallets"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.size()").value(2));
//    }
//
//    @Test
//    void testGetWalletsByAccountId() throws Exception {
//        Wallet wallet = new Wallet();
//        wallet.setWalletId(1L);
//        List<Wallet> wallets = Arrays.asList(wallet);
//
//        when(walletService.getWalletsByAccountId(1L)).thenReturn(wallets);
//
//        mockMvc.perform(get("/wallets/account/1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.size()").value(1))
//                .andExpect(jsonPath("$[0].walletId").value(1));
//    }
//
//    @Test
//    void testFundWallet() throws Exception {
//        Wallet wallet = new Wallet();
//        wallet.setWalletId(1L);
//        wallet.setBalance(200.0);
//
//        ResponseStructure<Wallet> responseStructure = new ResponseStructure<>();
//        responseStructure.setData(wallet);
//        responseStructure.setMessage("Transaction SuccessFull");
//        responseStructure.setStatusCode(200);
//
//        when(walletService.fundWallet(1L, 100.0, FundingMethod.UPI))
//                .thenReturn(ResponseEntity.ok(responseStructure));
//
//        mockMvc.perform(post("/wallets/1/fund")
//                        .param("amount", "100")
//                        .param("method", "UPI"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.message").value("Transaction SuccessFull"))
//                .andExpect(jsonPath("$.data.balance").value(200.0));
//    }
//}
