package com.pala.micronaut_lambda_demo.service;

import com.pala.micronaut_lambda_demo.exception.ClientAlreadyExistsException;
import com.pala.micronaut_lambda_demo.exception.ClientNotFoundException;
import com.pala.micronaut_lambda_demo.exception.PersonNotFoundException;
import com.pala.micronaut_lambda_demo.model.CaregiverRelationship;
import com.pala.micronaut_lambda_demo.model.Client;
import com.pala.micronaut_lambda_demo.repository.ClientRepositoryMultiTable;
import io.micronaut.core.annotation.NonNull;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Singleton
public class ClientService {

    private static final Logger LOG = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepositoryMultiTable clientRepository;
    private final PersonService personService;

    public ClientService(ClientRepositoryMultiTable clientRepository, PersonService personService) {
        this.clientRepository = clientRepository;
        this.personService = personService;
    }

    /**
     * Add a new client
     * @param client The client to add
     * @return The saved client with generated ID and timestamps
     * @throws IllegalArgumentException if client data is invalid
     * @throws PersonNotFoundException if self person or caregiver person not found
     */
    public Client addClient(@NonNull Client client) {
        // Validate required fields first (before accessing any properties)
        validateClientData(client);

        LOG.info("Adding new client with self person: {}", client.getSelfPersonId());

        // Validate that self person exists
        if (personService.getPersonById(client.getSelfPersonId()).isEmpty()) {
            throw PersonNotFoundException.withId(client.getSelfPersonId());
        }

        // Validate caregiver relationship if present
        if (client.getCaregiverRelationship() != null) {
            validateCaregiverRelationship(client.getCaregiverRelationship());
        }

        // Check if client already exists for this person
        if (clientExistsForPerson(client.getSelfPersonId())) {
            throw ClientAlreadyExistsException.withPersonId(client.getSelfPersonId());
        }

        try {
            Client savedClient = clientRepository.save(client);
            LOG.info("Successfully added client with id: {}", savedClient.getId());
            return savedClient;
        } catch (Exception e) {
            LOG.error("Failed to add client with self person: {}", client.getSelfPersonId(), e);
            throw new RuntimeException("Failed to add client", e);
        }
    }

    /**
     * Get all clients
     * @return List of all clients
     */
    public List<Client> listClients() {
        LOG.info("Retrieving all clients");

        try {
            List<Client> clients = clientRepository.findAll();
            LOG.info("Successfully retrieved {} clients", clients.size());
            return clients;
        } catch (Exception e) {
            LOG.error("Failed to retrieve clients", e);
            throw new RuntimeException("Failed to retrieve clients", e);
        }
    }

    /**
     * Get a client by ID
     * @param id The client ID
     * @return Optional containing the client if found
     * @throws IllegalArgumentException if ID is null or empty
     */
    public Optional<Client> getClientById(@NonNull String id) {
        LOG.info("Retrieving client by id: {}", id);

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Client ID cannot be null or empty");
        }

        try {
            Optional<Client> client = clientRepository.findById(id);
            if (client.isPresent()) {
                LOG.info("Successfully found client with id: {}", id);
            } else {
                LOG.info("Client not found with id: {}", id);
            }
            return client;
        } catch (Exception e) {
            LOG.error("Failed to retrieve client by id: {}", id, e);
            throw new RuntimeException("Failed to retrieve client", e);
        }
    }

    /**
     * Get a client by person ID
     * @param personId The person ID
     * @return Optional containing the client if found
     */
    public Optional<Client> getClientByPersonId(@NonNull String personId) {
        LOG.info("Retrieving client by person id: {}", personId);

        try {
            Optional<Client> client = clientRepository.findByPersonId(personId);
            if (client.isPresent()) {
                LOG.info("Successfully found client for person: {}", personId);
            } else {
                LOG.info("Client not found for person: {}", personId);
            }
            return client;
        } catch (Exception e) {
            LOG.error("Failed to retrieve client by person id: {}", personId, e);
            throw new RuntimeException("Failed to retrieve client by person", e);
        }
    }

    /**
     * Update an existing client
     * @param id The client ID
     * @param updatedClient The updated client data
     * @return The updated client
     * @throws IllegalArgumentException if client not found or data is invalid
     */
    public Client updateClient(@NonNull String id, @NonNull Client updatedClient) {
        LOG.info("Updating client with id: {}", id);

        // Check if client exists
        Optional<Client> existingClient = getClientById(id);
        if (existingClient.isEmpty()) {
            throw ClientNotFoundException.withId(id);
        }

        // Validate updated data
        validateClientData(updatedClient);

        // Validate caregiver relationship if present
        if (updatedClient.getCaregiverRelationship() != null) {
            validateCaregiverRelationship(updatedClient.getCaregiverRelationship());
        }

        // Preserve original ID and creation timestamp
        updatedClient.setId(id);
        updatedClient.setCreatedAt(existingClient.get().getCreatedAt());
        updatedClient.updateTimestamp();

        try {
            Client savedClient = clientRepository.save(updatedClient);
            LOG.info("Successfully updated client with id: {}", id);
            return savedClient;
        } catch (Exception e) {
            LOG.error("Failed to update client with id: {}", id, e);
            throw new RuntimeException("Failed to update client", e);
        }
    }

    /**
     * Update the caregiver relationship for a client
     * @param clientId The client ID
     * @param caregiverRelationship The new caregiver relationship (null to remove)
     * @return The updated client
     * @throws ClientNotFoundException if client not found
     */
    public Client updateClientCaregiver(@NonNull String clientId, CaregiverRelationship caregiverRelationship) {
        LOG.info("Updating caregiver for client: {}", clientId);

        // Check if client exists
        Optional<Client> existingClient = getClientById(clientId);
        if (existingClient.isEmpty()) {
            throw ClientNotFoundException.withId(clientId);
        }

        // Validate caregiver relationship if present
        if (caregiverRelationship != null) {
            validateCaregiverRelationship(caregiverRelationship);
        }

        try {
            Client client = existingClient.get();
            client.setCaregiverRelationship(caregiverRelationship);
            client.updateTimestamp();

            Client savedClient = clientRepository.save(client);
            LOG.info("Successfully updated caregiver for client: {}", clientId);
            return savedClient;
        } catch (Exception e) {
            LOG.error("Failed to update caregiver for client: {}", clientId, e);
            throw new RuntimeException("Failed to update client caregiver", e);
        }
    }

    /**
     * Delete a client by ID
     * @param id The client ID
     * @throws IllegalArgumentException if client not found
     */
    public void deleteClient(@NonNull String id) {
        LOG.info("Deleting client with id: {}", id);

        // Check if client exists
        if (getClientById(id).isEmpty()) {
            throw ClientNotFoundException.withId(id);
        }

        try {
            clientRepository.deleteById(id);
            LOG.info("Successfully deleted client with id: {}", id);
        } catch (Exception e) {
            LOG.error("Failed to delete client with id: {}", id, e);
            throw new RuntimeException("Failed to delete client", e);
        }
    }

    /**
     * Get clients by caregiver person ID
     * @param caregiverPersonId The caregiver person ID
     * @return List of clients with this caregiver
     */
    public List<Client> getClientsByCaregiver(@NonNull String caregiverPersonId) {
        LOG.info("Retrieving clients by caregiver: {}", caregiverPersonId);

        try {
            List<Client> clients = clientRepository.findByCaregiver(caregiverPersonId);
            LOG.info("Successfully retrieved {} clients for caregiver: {}", clients.size(), caregiverPersonId);
            return clients;
        } catch (Exception e) {
            LOG.error("Failed to retrieve clients by caregiver: {}", caregiverPersonId, e);
            throw new RuntimeException("Failed to retrieve clients by caregiver", e);
        }
    }

    /**
     * Validate client data
     * @param client The client to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateClientData(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }

        if (client.getSelfPersonId() == null || client.getSelfPersonId().trim().isEmpty()) {
            throw new IllegalArgumentException("Self person ID is required");
        }
    }

    /**
     * Validate caregiver relationship
     * @param caregiverRelationship The caregiver relationship to validate
     * @throws IllegalArgumentException if validation fails
     * @throws PersonNotFoundException if caregiver person not found
     */
    private void validateCaregiverRelationship(CaregiverRelationship caregiverRelationship) {
        if (caregiverRelationship == null) {
            return;
        }

        if (caregiverRelationship.getCaregiverPersonId() == null ||
            caregiverRelationship.getCaregiverPersonId().trim().isEmpty()) {
            throw new IllegalArgumentException("Caregiver person ID is required");
        }

        if (caregiverRelationship.getRelationshipType() == null) {
            throw new IllegalArgumentException("Relationship type is required");
        }

        // Validate that caregiver person exists
        if (personService.getPersonById(caregiverRelationship.getCaregiverPersonId()).isEmpty()) {
            throw PersonNotFoundException.withId(caregiverRelationship.getCaregiverPersonId());
        }
    }

    /**
     * Check if a client already exists for a person
     * @param personId The person ID to check
     * @return true if client exists, false otherwise
     */
    private boolean clientExistsForPerson(String personId) {
        try {
            return clientRepository.findByPersonId(personId).isPresent();
        } catch (Exception e) {
            LOG.warn("Error checking if client exists for person: {}", personId, e);
            return false;
        }
    }
}
