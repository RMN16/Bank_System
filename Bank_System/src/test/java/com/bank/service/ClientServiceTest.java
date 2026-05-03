package com.bank.service;

import com.bank.dto.ClientRequestDTO;
import com.bank.exception.BusinessException;
import com.bank.model.Client;
import com.bank.model.CorporateClient;
import com.bank.model.IndividualClient;
import com.bank.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    private ClientRequestDTO individualRequest;
    private ClientRequestDTO corporateRequest;

    @BeforeEach
    void setUp() {
        individualRequest = new ClientRequestDTO();
        individualRequest.setClientType("INDIVIDUAL");
        individualRequest.setFirstName("John");
        individualRequest.setLastName("Doe");
        individualRequest.setEgn("1234567890");

        corporateRequest = new ClientRequestDTO();
        corporateRequest.setClientType("CORPORATE");
        corporateRequest.setCompanyName("Tech Corp");
        corporateRequest.setEik("123456789");
        corporateRequest.setRepresentativeFirstName("Jane");
        corporateRequest.setRepresentativeLastName("Smith");
    }

    @Test
    void addIndividualClient_Success() {
        when(clientRepository.findAll()).thenReturn(Collections.emptyList());
        when(clientRepository.save(any(IndividualClient.class))).thenAnswer(invocation -> {
            IndividualClient client = invocation.getArgument(0);
            client.setId(1L);
            return client;
        });

        Client result = clientService.addClient(individualRequest);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(clientRepository, times(1)).save(any(IndividualClient.class));
    }

    @Test
    void addCorporateClient_Success() {
        when(clientRepository.findAll()).thenReturn(Collections.emptyList());
        when(clientRepository.save(any(CorporateClient.class))).thenAnswer(invocation -> {
            CorporateClient client = invocation.getArgument(0);
            client.setId(1L);
            return client;
        });

        Client result = clientService.addClient(corporateRequest);

        assertNotNull(result);
        assertEquals("Tech Corp", result.getName());
        verify(clientRepository, times(1)).save(any(CorporateClient.class));
    }

    @Test
    void addIndividualClient_MissingFirstName_ThrowsException() {
        individualRequest.setFirstName(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> clientService.addClient(individualRequest));
        assertEquals("First name is required for individual client", exception.getMessage());
    }

    @Test
    void addIndividualClient_DuplicateEGN_ThrowsException() {
        IndividualClient existingClient = new IndividualClient("Jane", "Smith", "1234567890");
        when(clientRepository.findAll()).thenReturn(Collections.singletonList(existingClient));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> clientService.addClient(individualRequest));
        assertEquals("Client with this EGN already exists", exception.getMessage());
    }
}