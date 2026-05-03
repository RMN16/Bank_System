package com.bank.service;

import com.bank.dto.ClientRequestDTO;
import com.bank.exception.BusinessException;
import com.bank.model.Client;
import com.bank.model.CorporateClient;
import com.bank.model.IndividualClient;
import com.bank.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    @Transactional
    public Client addClient(ClientRequestDTO request) {
        Client client;

        if ("INDIVIDUAL".equalsIgnoreCase(request.getClientType())) {
            // Validate required fields for individual client
            if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
                throw new BusinessException("First name is required for individual client");
            }
            if (request.getLastName() == null || request.getLastName().trim().isEmpty()) {
                throw new BusinessException("Last name is required for individual client");
            }
            if (request.getEgn() == null || request.getEgn().trim().isEmpty()) {
                throw new BusinessException("EGN is required for individual client");
            }

            // Check for duplicate EGN
            if (clientRepository.findAll().stream()
                    .filter(c -> c instanceof IndividualClient)
                    .map(c -> (IndividualClient) c)
                    .anyMatch(ic -> ic.getEgn().equals(request.getEgn()))) {
                throw new BusinessException("Client with this EGN already exists");
            }

            client = new IndividualClient(
                    request.getFirstName(),
                    request.getLastName(),
                    request.getEgn()
            );
        } else if ("CORPORATE".equalsIgnoreCase(request.getClientType())) {
            // Validate required fields for corporate client
            if (request.getCompanyName() == null || request.getCompanyName().trim().isEmpty()) {
                throw new BusinessException("Company name is required for corporate client");
            }
            if (request.getEik() == null || request.getEik().trim().isEmpty()) {
                throw new BusinessException("EIK is required for corporate client");
            }
            if (request.getRepresentativeFirstName() == null || request.getRepresentativeFirstName().trim().isEmpty()) {
                throw new BusinessException("Representative first name is required for corporate client");
            }
            if (request.getRepresentativeLastName() == null || request.getRepresentativeLastName().trim().isEmpty()) {
                throw new BusinessException("Representative last name is required for corporate client");
            }

            // Check for duplicate EIK
            if (clientRepository.findAll().stream()
                    .filter(c -> c instanceof CorporateClient)
                    .map(c -> (CorporateClient) c)
                    .anyMatch(cc -> cc.getEik().equals(request.getEik()))) {
                throw new BusinessException("Client with this EIK already exists");
            }

            client = new CorporateClient(
                    request.getCompanyName(),
                    request.getEik(),
                    request.getRepresentativeFirstName(),
                    request.getRepresentativeLastName()
            );
        } else {
            throw new BusinessException("Invalid client type. Must be 'INDIVIDUAL' or 'CORPORATE'");
        }

        return clientRepository.save(client);
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Client not found with id: " + id));
    }
}