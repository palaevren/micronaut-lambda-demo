package com.pala.micronaut_lambda_demo.service;

import com.pala.micronaut_lambda_demo.exception.PersonAlreadyExistsException;
import com.pala.micronaut_lambda_demo.exception.PersonNotFoundException;
import com.pala.micronaut_lambda_demo.model.ContactInfo;
import com.pala.micronaut_lambda_demo.model.ContactType;
import com.pala.micronaut_lambda_demo.model.Person;
import com.pala.micronaut_lambda_demo.repository.PersonRepositoryMultiTable;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@MicronautTest
class PersonServiceTest {

    @Mock
    private PersonRepositoryMultiTable personRepository;

    private PersonService personService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        personService = new PersonService(personRepository);
    }

    @Test
    void testAddPerson_Success() {
        // Given
        Person person = createTestPerson();
        Person savedPerson = createTestPerson();
        savedPerson.setId("test-id");
        savedPerson.setCreatedAt(Instant.now());
        savedPerson.setUpdatedAt(Instant.now());

        when(personRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(personRepository.save(any(Person.class))).thenReturn(savedPerson);

        // When
        Person result = personService.addPerson(person);

        // Then
        assertNotNull(result);
        assertEquals("test-id", result.getId());
        verify(personRepository).save(person);
    }

    @Test
    void testAddPerson_EmailAlreadyExists() {
        // Given
        Person person = createTestPerson();
        Person existingPerson = createTestPerson();
        existingPerson.setId("existing-id");

        when(personRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(existingPerson));

        // When & Then
        assertThrows(PersonAlreadyExistsException.class, () -> personService.addPerson(person));
        verify(personRepository, never()).save(any());
    }

    @Test
    void testAddPerson_InvalidData() {
        // Given
        Person person = new Person();
        person.setFirstName(""); // Invalid - empty first name
        person.setLastName("Doe");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> personService.addPerson(person));
        verify(personRepository, never()).save(any());
    }

    @Test
    void testGetPersonById_Success() {
        // Given
        String personId = "test-id";
        Person person = createTestPerson();
        person.setId(personId);

        when(personRepository.findById(personId)).thenReturn(Optional.of(person));

        // When
        Optional<Person> result = personService.getPersonById(personId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(personId, result.get().getId());
        verify(personRepository).findById(personId);
    }

    @Test
    void testGetPersonById_NotFound() {
        // Given
        String personId = "non-existent-id";
        when(personRepository.findById(personId)).thenReturn(Optional.empty());

        // When
        Optional<Person> result = personService.getPersonById(personId);

        // Then
        assertFalse(result.isPresent());
        verify(personRepository).findById(personId);
    }

    @Test
    void testGetPersonById_InvalidId() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> personService.getPersonById(null));
        assertThrows(IllegalArgumentException.class, () -> personService.getPersonById(""));
        assertThrows(IllegalArgumentException.class, () -> personService.getPersonById("   "));
    }

    @Test
    void testListPersons_Success() {
        // Given
        List<Person> persons = List.of(createTestPerson(), createTestPerson());
        when(personRepository.findAll()).thenReturn(persons);

        // When
        List<Person> result = personService.listPersons();

        // Then
        assertEquals(2, result.size());
        verify(personRepository).findAll();
    }

    @Test
    void testUpdatePerson_Success() {
        // Given
        String personId = "test-id";
        Person existingPerson = createTestPerson();
        existingPerson.setId(personId);
        existingPerson.setCreatedAt(Instant.now().minusSeconds(3600));

        Person updatedPerson = createTestPerson();
        updatedPerson.setFirstName("Jane");
        updatedPerson.setLastName("Smith");

        Person savedPerson = createTestPerson();
        savedPerson.setId(personId);
        savedPerson.setFirstName("Jane");
        savedPerson.setLastName("Smith");

        when(personRepository.findById(personId)).thenReturn(Optional.of(existingPerson));
        when(personRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(personRepository.save(any(Person.class))).thenReturn(savedPerson);

        // When
        Person result = personService.updatePerson(personId, updatedPerson);

        // Then
        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        verify(personRepository).save(any(Person.class));
    }

    @Test
    void testUpdatePerson_NotFound() {
        // Given
        String personId = "non-existent-id";
        Person updatedPerson = createTestPerson();

        when(personRepository.findById(personId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PersonNotFoundException.class, () -> personService.updatePerson(personId, updatedPerson));
        verify(personRepository, never()).save(any());
    }

    @Test
    void testDeletePerson_Success() {
        // Given
        String personId = "test-id";
        Person person = createTestPerson();
        person.setId(personId);

        when(personRepository.findById(personId)).thenReturn(Optional.of(person));

        // When
        personService.deletePerson(personId);

        // Then
        verify(personRepository).deleteById(personId);
    }

    @Test
    void testDeletePerson_NotFound() {
        // Given
        String personId = "non-existent-id";
        when(personRepository.findById(personId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PersonNotFoundException.class, () -> personService.deletePerson(personId));
        verify(personRepository, never()).deleteById(any());
    }

    @Test
    void testAddContactInfo_Success() {
        // Given
        String personId = "test-id";
        Person person = createTestPerson();
        person.setId(personId);
        ContactInfo contactInfo = ContactInfo.createEmail("new@example.com", "work", false);

        when(personRepository.findById(personId)).thenReturn(Optional.of(person));

        // When
        personService.addContactInfo(personId, contactInfo);

        // Then
        verify(personRepository).addContactInfo(personId, contactInfo);
    }

    @Test
    void testAddContactInfo_PersonNotFound() {
        // Given
        String personId = "non-existent-id";
        ContactInfo contactInfo = ContactInfo.createEmail("new@example.com", "work", false);

        when(personRepository.findById(personId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PersonNotFoundException.class, () -> personService.addContactInfo(personId, contactInfo));
        verify(personRepository, never()).addContactInfo(any(), any());
    }

    @Test
    void testDeleteContactInfo_Success() {
        // Given
        String personId = "test-id";
        String contactId = "contact-id";
        ContactType contactType = ContactType.EMAIL;
        Person person = createTestPerson();
        person.setId(personId);

        when(personRepository.findById(personId)).thenReturn(Optional.of(person));

        // When
        personService.deleteContactInfo(personId, contactId, contactType);

        // Then
        verify(personRepository).deleteContactInfo(personId, contactId, contactType);
    }

    @Test
    void testDeleteContactInfo_PersonNotFound() {
        // Given
        String personId = "non-existent-id";
        String contactId = "contact-id";
        ContactType contactType = ContactType.EMAIL;

        when(personRepository.findById(personId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PersonNotFoundException.class, () -> 
            personService.deleteContactInfo(personId, contactId, contactType));
        verify(personRepository, never()).deleteContactInfo(any(), any(), any());
    }

    private Person createTestPerson() {
        Person person = new Person("John", "Doe");
        person.setMiddleName("William");
        person.setAddress("123 Main St, City, State");
        
        List<ContactInfo> emails = new ArrayList<>();
        emails.add(ContactInfo.createEmail("john.doe@example.com", "personal", true));
        person.setEmails(emails);
        
        List<ContactInfo> phones = new ArrayList<>();
        phones.add(ContactInfo.createPhone("+1234567890", "mobile", true));
        person.setPhoneNumbers(phones);
        
        return person;
    }
}
