package com.pala.micronaut_lambda_demo.service;

import com.pala.micronaut_lambda_demo.exception.ClientNotFoundException;
import com.pala.micronaut_lambda_demo.exception.PersonNotFoundException;
import com.pala.micronaut_lambda_demo.model.*;
import com.pala.micronaut_lambda_demo.repository.ClientRepositoryMultiTable;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@MicronautTest
class ClientServiceTest {

    @Mock
    private ClientRepositoryMultiTable clientRepository;

    @Mock
    private PersonService personService;

    private ClientService clientService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        clientService = new ClientService(clientRepository, personService);
    }

    @Test
    void testAddClient_Success() {
        // Given
        String personId = "person-123";
        Client client = createTestClient(personId);
        Client savedClient = createTestClient(personId);
        savedClient.setId("client-123");
        savedClient.setCreatedAt(Instant.now());
        savedClient.setUpdatedAt(Instant.now());

        Person person = createTestPerson();
        person.setId(personId);

        when(personService.getPersonById(personId)).thenReturn(Optional.of(person));
        when(clientRepository.findByPersonId(personId)).thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenReturn(savedClient);

        // When
        Client result = clientService.addClient(client);

        // Then
        assertNotNull(result);
        assertEquals("client-123", result.getId());
        verify(clientRepository).save(client);
    }

    @Test
    void testAddClient_PersonNotFound() {
        // Given
        String personId = "non-existent-person";
        Client client = createTestClient(personId);

        when(personService.getPersonById(personId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PersonNotFoundException.class, () -> clientService.addClient(client));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void testGetClientById_Success() {
        // Given
        String clientId = "client-123";
        Client client = createTestClient("person-123");
        client.setId(clientId);

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));

        // When
        Optional<Client> result = clientService.getClientById(clientId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(clientId, result.get().getId());
        verify(clientRepository).findById(clientId);
    }

    @Test
    void testListClients_Success() {
        // Given
        List<Client> clients = List.of(
            createTestClient("person-123"),
            createTestClient("person-456")
        );

        when(clientRepository.findAll()).thenReturn(clients);

        // When
        List<Client> result = clientService.listClients();

        // Then
        assertEquals(2, result.size());
        verify(clientRepository).findAll();
    }

    @Test
    void testDeleteClient_Success() {
        // Given
        String clientId = "client-123";
        Client client = createTestClient("person-123");
        client.setId(clientId);

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));

        // When
        clientService.deleteClient(clientId);

        // Then
        verify(clientRepository).deleteById(clientId);
    }

    @Test
    void testDeleteClient_NotFound() {
        // Given
        String clientId = "non-existent-client";
        when(clientRepository.findById(clientId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ClientNotFoundException.class, () -> clientService.deleteClient(clientId));
        verify(clientRepository, never()).deleteById(any());
    }

    private Client createTestClient(String personId) {
        Client client = new Client(personId);
        client.setNotes("Test client notes");
        client.setStatus(ClientStatus.ACTIVE);
        return client;
    }

    private Person createTestPerson() {
        Person person = new Person("John", "Doe");
        person.setMiddleName("William");
        person.setAddress("123 Main St, City, State");
        return person;
    }
}
